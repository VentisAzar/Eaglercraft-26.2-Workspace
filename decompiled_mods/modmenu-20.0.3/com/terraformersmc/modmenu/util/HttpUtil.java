package com.terraformersmc.modmenu.util;

import com.terraformersmc.modmenu.ModMenu;
import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpResponse;
import java.net.http.HttpRequest.Builder;
import java.net.http.HttpResponse.BodyHandler;
import java.time.Duration;
import java.util.Optional;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.SharedConstants;
import net.minecraft.util.Util;

public class HttpUtil {
   private static final Duration TIMEOUT = Duration.ofSeconds(30L);
   private static final String USER_AGENT = buildUserAgent();
   private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder().executor(Util.nonCriticalIoPool()).connectTimeout(TIMEOUT).build();

   private HttpUtil() {
   }

   public static <T> HttpResponse<T> request(Builder builder, BodyHandler<T> handler) throws IOException, InterruptedException {
      builder.setHeader("User-Agent", USER_AGENT);
      builder.timeout(TIMEOUT);
      return HTTP_CLIENT.send(builder.build(), handler);
   }

   private static String buildUserAgent() {
      String env = ModMenu.DEV_ENVIRONMENT ? "/development" : "";
      String loader = ModMenu.RUNNING_QUILT ? "quilt" : "fabric";
      String modMenuVersion = getModMenuVersion();
      String minecraftVersion = SharedConstants.getCurrentVersion().name();
      return "%s/%s (%s/%s%s)".formatted("TerraformersMC/ModMenu", modMenuVersion, minecraftVersion, loader, env);
   }

   private static String getModMenuVersion() {
      Optional<ModContainer> container = FabricLoader.getInstance().getModContainer("modmenu");
      if (container.isEmpty()) {
         throw new RuntimeException("Unable to find Modmenu's own mod container!");
      } else {
         return VersionUtil.removeBuildMetadata(container.get().getMetadata().getVersion().getFriendlyString());
      }
   }
}
