package cc.cassian.mru.compat;

import cc.cassian.mru.Platform;

public class ModCompat {
   public static final boolean ACCESSORIES = Platform.INSTANCE.isLoaded("accessories");
   public static final boolean CLOTH_CONFIG = Platform.INSTANCE.isLoaded("cloth-config") || Platform.INSTANCE.isLoaded("cloth_config");
   public static final boolean CURIOS = Platform.INSTANCE.isLoaded("curios");
   public static final boolean FABRIC_API = Platform.INSTANCE.isLoaded("fabric-api") || Platform.INSTANCE.isLoaded("fabric_api");
   public static boolean OHMEGA = Platform.INSTANCE.isLoaded("ohmega");
   public static boolean SATCHELS = Platform.INSTANCE.isLoaded("satchels");
   public static final boolean SOPHISTICATED_BACKPACKS = Platform.INSTANCE.isLoaded("sophisticatedbackpacks");
   public static final boolean TRAVELERS_BACKPACK = Platform.INSTANCE.isLoaded("travelersbackpack");
   public static final boolean TRINKETS = Platform.INSTANCE.isLoaded("trinkets");
   public static final boolean TRINKETS_UPDATED = Platform.INSTANCE.isLoaded("trinkets_updated");
   public static final boolean YET_ANOTHER_CONFIG_LIB = Platform.INSTANCE.isLoaded("yet_another_config_lib_v3");
}
