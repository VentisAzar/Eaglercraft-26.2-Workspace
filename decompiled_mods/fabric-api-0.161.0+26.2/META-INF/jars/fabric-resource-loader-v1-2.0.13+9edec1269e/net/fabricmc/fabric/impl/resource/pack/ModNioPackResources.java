package net.fabricmc.fabric.impl.resource.pack;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.DirectoryStream;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;
import net.fabricmc.fabric.api.resource.v1.pack.ModPackResources;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.metadata.ModMetadata;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PackResources.ResourceOutput;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import net.minecraft.server.packs.repository.KnownPack;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraft.server.packs.resources.ResourceMetadata;
import net.minecraft.util.FileUtil;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ModNioPackResources implements PackResources, ModPackResources {
   private static final Logger LOGGER = LoggerFactory.getLogger(ModNioPackResources.class);
   private static final Pattern RESOURCE_PACK_PATH = Pattern.compile("[a-z0-9-_.]+");
   private static final FileSystem DEFAULT_FS = FileSystems.getDefault();
   private final String id;
   private final ModContainer mod;
   private final List<Path> basePaths;
   private final PackType type;
   private final PackActivationType activationType;
   private final Map<PackType, Set<String>> namespaces;
   private final PackLocationInfo metadata;
   private final boolean modBundled;
   private static final String resPrefix = PackType.CLIENT_RESOURCES.getDirectory() + "/";
   private static final String dataPrefix = PackType.SERVER_DATA.getDirectory() + "/";

   public static @Nullable ModNioPackResources create(
      String id, ModContainer mod, String subPath, PackType type, PackActivationType activationType, boolean modBundled
   ) {
      List<Path> rootPaths = mod.getRootPaths();
      List<Path> paths;
      if (subPath == null) {
         paths = rootPaths;
      } else {
         paths = new ArrayList<>(rootPaths.size());

         for (Path path : rootPaths) {
            path = path.toAbsolutePath().normalize();
            Path childPath = path.resolve(subPath.replace("/", path.getFileSystem().getSeparator())).normalize();
            if (childPath.startsWith(path) && exists(childPath)) {
               paths.add(childPath);
            }
         }
      }

      if (paths.isEmpty()) {
         return null;
      }

      String packId = subPath != null && modBundled ? id + "_" + subPath : id;
      Component displayName = subPath == null
         ? Component.translatable("pack.name.fabricMod", new Object[]{mod.getMetadata().getName()})
         : Component.translatable(
            "pack.name.fabricMod.subPack", new Object[]{mod.getMetadata().getName(), Component.translatable("resourcePack." + subPath + ".name")}
         );
      PackLocationInfo metadata = new PackLocationInfo(
         packId,
         displayName,
         ModResourcePackCreator.RESOURCE_PACK_SOURCE,
         Optional.of(new KnownPack("vanilla", packId, mod.getMetadata().getVersion().getFriendlyString()))
      );
      ModNioPackResources ret = new ModNioPackResources(packId, mod, paths, type, activationType, modBundled, metadata);
      return ret.getNamespaces(type).isEmpty() ? null : ret;
   }

   private ModNioPackResources(
      String id, ModContainer mod, List<Path> paths, PackType type, PackActivationType activationType, boolean modBundled, PackLocationInfo metadata
   ) {
      this.id = id;
      this.mod = mod;
      this.basePaths = paths;
      this.type = type;
      this.activationType = activationType;
      this.modBundled = modBundled;
      this.namespaces = readNamespaces(paths, mod.getMetadata().getId());
      this.metadata = metadata;
   }

   public ModNioPackResources createOverlay(String overlay) {
      return new ModNioPackResources(
         this.id, this.mod, this.basePaths.stream().map(path -> path.resolve(overlay)).toList(), this.type, this.activationType, this.modBundled, this.metadata
      );
   }

   public static Map<PackType, Set<String>> readNamespaces(List<Path> paths, String modId) {
      EnumMap<PackType, Set<String>> ret = new EnumMap<>(PackType.class);

      for (PackType type : PackType.values()) {
         Set<String> namespaces = null;

         for (Path path : paths) {
            Path dir = path.resolve(type.getDirectory());
            if (Files.isDirectory(dir)) {
               String separator = path.getFileSystem().getSeparator();

               try (DirectoryStream<Path> ds = Files.newDirectoryStream(dir)) {
                  for (Path p : ds) {
                     if (Files.isDirectory(p)) {
                        String s = p.getFileName().toString();
                        s = s.replace(separator, "");
                        if (!RESOURCE_PACK_PATH.matcher(s).matches()) {
                           LOGGER.warn("Fabric NioResourcePack: ignored invalid namespace: {} in mod ID {}", s, modId);
                        } else {
                           if (namespaces == null) {
                              namespaces = new HashSet<>();
                           }

                           namespaces.add(s);
                        }
                     }
                  }
               } catch (IOException e) {
                  LOGGER.warn("getNamespaces in mod " + modId + " failed!", e);
               }
            }
         }

         ret.put(type, namespaces != null ? namespaces : Collections.emptySet());
      }

      return ret;
   }

   private Path getPath(String filename) {
      if (this.hasAbsentNs(filename)) {
         return null;
      }

      for (Path basePath : this.basePaths) {
         Path childPath = basePath.resolve(filename.replace("/", basePath.getFileSystem().getSeparator())).toAbsolutePath().normalize();
         if (childPath.startsWith(basePath) && exists(childPath)) {
            return childPath;
         }
      }

      return null;
   }

   private boolean hasAbsentNs(String filename) {
      int prefixLen;
      if (filename.startsWith(resPrefix)) {
         prefixLen = resPrefix.length();
         PackType type = PackType.CLIENT_RESOURCES;
      } else {
         if (!filename.startsWith(dataPrefix)) {
            return false;
         }

         prefixLen = dataPrefix.length();
         PackType type = PackType.SERVER_DATA;
      }

      int nsEnd = filename.indexOf(47, prefixLen);
      return nsEnd < 0 ? false : !this.namespaces.get(this.type).contains(filename.substring(prefixLen, nsEnd));
   }

   private IoSupplier<InputStream> openFile(String filename) {
      Path path = this.getPath(filename);
      if (path != null && Files.isRegularFile(path)) {
         return () -> Files.newInputStream(path);
      } else {
         return ModPackResourcesUtil.containsDefault(filename, this.modBundled) ? () -> ModPackResourcesUtil.openDefault(this.mod, this.type, filename) : null;
      }
   }

   public @Nullable IoSupplier<InputStream> getRootResource(String... pathSegments) {
      FileUtil.validatePath(pathSegments);
      return this.openFile(String.join("/", pathSegments));
   }

   public @Nullable IoSupplier<InputStream> getResource(PackType type, Identifier id) {
      Path path = this.getPath(getFilename(type, id));
      return path == null ? null : IoSupplier.create(path);
   }

   public void listResources(PackType type, final String namespace, String path, final ResourceOutput visitor) {
      if (this.namespaces.getOrDefault(type, Collections.emptySet()).contains(namespace)) {
         for (Path basePath : this.basePaths) {
            final String separator = basePath.getFileSystem().getSeparator();
            final Path nsPath = basePath.resolve(type.getDirectory()).resolve(namespace);
            Path searchPath = nsPath.resolve(path.replace("/", separator)).normalize();
            if (exists(searchPath)) {
               try {
                  Files.walkFileTree(
                     searchPath,
                     new SimpleFileVisitor<Path>() {
                        public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                           String filename = nsPath.relativize(file).toString().replace(separator, "/");
                           Identifier identifier = Identifier.tryBuild(namespace, filename);
                           if (identifier == null) {
                              ModNioPackResources.LOGGER
                                 .error("Invalid path in mod resource-pack {}: {}:{}, ignoring", new Object[]{ModNioPackResources.this.id, namespace, filename});
                           } else {
                              visitor.accept(identifier, IoSupplier.create(file));
                           }

                           return FileVisitResult.CONTINUE;
                        }
                     }
                  );
               } catch (IOException e) {
                  LOGGER.warn("findResources at " + path + " in namespace " + namespace + ", mod " + this.mod.getMetadata().getId() + " failed!", e);
               }
            }
         }
      }
   }

   public Set<String> getNamespaces(PackType type) {
      return this.namespaces.getOrDefault(type, Set.of());
   }

   public <T> T getMetadataSection(MetadataSectionType<T> metaReader) throws IOException {
      try (InputStream is = (InputStream)Objects.requireNonNull(this.openFile("pack.mcmeta")).get()) {
         ResourceMetadata resourceMetadata = ResourceMetadata.fromJsonStream(is);
         Optional<T> section = resourceMetadata.getSection(metaReader);
         return section.orElse(null);
      }
   }

   public PackLocationInfo location() {
      return this.metadata;
   }

   public void close() {
   }

   @Override
   public ModMetadata getFabricModMetadata() {
      return this.mod.getMetadata();
   }

   public PackActivationType getActivationType() {
      return this.activationType;
   }

   public String packId() {
      return this.id;
   }

   private static boolean exists(Path path) {
      return path.getFileSystem() == DEFAULT_FS ? path.toFile().exists() : Files.exists(path);
   }

   private static String getFilename(PackType type, Identifier id) {
      return String.format(Locale.ROOT, "%s/%s/%s", type.getDirectory(), id.getNamespace(), id.getPath());
   }
}
