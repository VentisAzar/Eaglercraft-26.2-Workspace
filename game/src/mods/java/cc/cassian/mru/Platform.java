package cc.cassian.mru;

import cc.cassian.mru.fabric.FabricPlatformImpl;
import java.nio.file.Path;
import java.util.ArrayList;

public interface Platform {
   Platform INSTANCE = new FabricPlatformImpl();

   boolean isLoaded(String var1);

   boolean isLoadingLoaded(String var1);

   String loader();

   Path configPath();

   ArrayList<String> getMods();

   boolean isDeveloperEnvironment();

   boolean isClient();
}
