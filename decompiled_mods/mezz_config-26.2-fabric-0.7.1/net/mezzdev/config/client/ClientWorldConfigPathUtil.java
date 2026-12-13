package net.mezzdev.config.client;

import java.net.IDN;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;
import net.mezzdev.config.registration.ConfigProvider;
import net.mezzdev.config.util.ErrorUtil;

public final class ClientWorldConfigPathUtil {
   private static final int DEFAULT_MINECRAFT_PORT = 25565;
   private static final int MAX_PORT = 65535;
   private static final Pattern INVALID_PATH_CHARACTERS = Pattern.compile("[./\\\"\\\\\\n\\r\\t\\x00\\f`?*<>|:]");
   private static final Pattern RESERVED_NAME = Pattern.compile("(?:COM|CLOCK\\$|CON|PRN|AUX|NUL|COM[1-9]|LPT[1-9])", 2);
   private static final Path WORLD_DIR_PATH = Path.of("world");
   private static final Path DEFAULT_DIR_PATH = WORLD_DIR_PATH.resolve("default");
   private static final Path LOCAL_DIR_PATH = WORLD_DIR_PATH.resolve("local");
   private static final Path SERVER_DIR_PATH = WORLD_DIR_PATH.resolve("server");

   private ClientWorldConfigPathUtil() {
   }

   public static Optional<Path> getWorldPath(Path configDirectory) {
      return ConfigProvider.getEnvironment().getClientWorldPath(ErrorUtil.checkNotNull(configDirectory, "configDirectory"));
   }

   public static Path getLocalWorldPath(String levelId) {
      return LOCAL_DIR_PATH.resolve(sanitizePathName(levelId));
   }

   public static Path getServerPath(String serverName, String serverAddress) {
      return getServerPath(serverName, serverAddress, false);
   }

   public static Path getServerPath(String serverName, String serverAddress, boolean isLan) {
      String name = ErrorUtil.checkNotNull(serverName, "serverName");
      String address = ErrorUtil.checkNotNull(serverAddress, "serverAddress");
      return isLan ? getNamedServerPath("%s (LAN connection)".formatted(name)) : parseServerAddress(address).map(serverAddressAndPort -> {
         String addressName = getAddressName(serverAddressAndPort);
         return getNamedServerPath("%s (%s)".formatted(name, addressName));
      }).orElseGet(() -> getNamedServerPath("%s (%s)".formatted(name, address)));
   }

   public static Path getServerPath(UUID serverId) {
      UUID id = ErrorUtil.checkNotNull(serverId, "serverId");
      return SERVER_DIR_PATH.resolve(id.toString());
   }

   public static Path getServerDirPath() {
      return SERVER_DIR_PATH;
   }

   public static Path getDefaultWorldPath(Path configDirectory) {
      Path configDir = ErrorUtil.checkNotNull(configDirectory, "configDirectory");
      return configDir.resolve(DEFAULT_DIR_PATH);
   }

   private static String getAddressName(ClientWorldConfigPathUtil.ServerAddressAndPort serverAddressAndPort) {
      String host = serverAddressAndPort.host();
      host = sanitizePathName(host.toLowerCase(Locale.ROOT));
      int port = serverAddressAndPort.port();
      return port != 25565 ? "%s %d".formatted(host, port) : host;
   }

   private static Optional<ClientWorldConfigPathUtil.ServerAddressAndPort> parseServerAddress(String serverAddress) {
      try {
         ClientWorldConfigPathUtil.ServerAddressAndPort addressAndPort = parseServerAddressUnchecked(serverAddress);
         if (!addressAndPort.host().isBlank()) {
            return Optional.of(addressAndPort);
         }
      } catch (IllegalArgumentException var2) {
      }

      return Optional.empty();
   }

   private static ClientWorldConfigPathUtil.ServerAddressAndPort parseServerAddressUnchecked(String serverAddress) {
      serverAddress = serverAddress.trim();
      if (serverAddress.startsWith("[")) {
         int hostEnd = serverAddress.indexOf(93);
         if (hostEnd < 0) {
            throw new IllegalArgumentException("Invalid bracketed server address: " + serverAddress);
         }

         String host = serverAddress.substring(1, hostEnd);
         int port = 25565;
         if (serverAddress.length() > hostEnd + 1) {
            if (serverAddress.charAt(hostEnd + 1) != ':') {
               throw new IllegalArgumentException("Invalid bracketed server address: " + serverAddress);
            }

            port = parsePort(serverAddress.substring(hostEnd + 2));
         }

         return new ClientWorldConfigPathUtil.ServerAddressAndPort(host, port);
      } else {
         int firstColon = serverAddress.indexOf(58);
         int lastColon = serverAddress.lastIndexOf(58);
         if (firstColon >= 0 && firstColon == lastColon) {
            String host = serverAddress.substring(0, firstColon);
            int port = parsePort(serverAddress.substring(firstColon + 1));
            return new ClientWorldConfigPathUtil.ServerAddressAndPort(toAscii(host), port);
         } else {
            return new ClientWorldConfigPathUtil.ServerAddressAndPort(toAscii(serverAddress), 25565);
         }
      }
   }

   private static String toAscii(String host) {
      return IDN.toASCII(host);
   }

   private static int parsePort(String value) {
      int port = Integer.parseInt(value);
      if (port >= 0 && port <= 65535) {
         return port;
      } else {
         throw new IllegalArgumentException("Invalid port: " + value);
      }
   }

   private static Path getNamedServerPath(String name) {
      name = sanitizePathName(name);
      return SERVER_DIR_PATH.resolve(name);
   }

   private static String sanitizePathName(String filename) {
      String sanitized = INVALID_PATH_CHARACTERS.matcher(filename).replaceAll("_").trim();
      if (sanitized.isEmpty()) {
         return "_";
      } else {
         return RESERVED_NAME.matcher(sanitized).matches() ? "_%s_".formatted(sanitized) : sanitized;
      }
   }

   private record ServerAddressAndPort(String host, int port) {
   }
}
