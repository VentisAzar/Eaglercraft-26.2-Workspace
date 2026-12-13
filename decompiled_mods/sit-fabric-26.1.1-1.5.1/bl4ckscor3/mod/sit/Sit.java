package bl4ckscor3.mod.sit;

import com.google.common.base.Suppliers;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntityType.Builder;

public class Sit {
   public static final String MODID = "sit";
   private static final Identifier SIT_ENTITY_ID = id("entity_sit");
   public static final Supplier<EntityType<?>> SIT_ENTITY_TYPE = Suppliers.memoize(
      () -> Builder.of(SitEntity::new, MobCategory.MISC)
         .clientTrackingRange(256)
         .updateInterval(20)
         .sized(1.0E-4F, 1.0E-4F)
         .build(ResourceKey.create(Registries.ENTITY_TYPE, SIT_ENTITY_ID))
   );
   private static Platform platform;

   public static synchronized void initialize(Platform platform) {
      if (Sit.platform != null) {
         throw new IllegalArgumentException("Sit platform has already been initialized");
      }

      Sit.platform = platform;
      platform.register(Registries.ENTITY_TYPE, SIT_ENTITY_TYPE, SIT_ENTITY_ID);
   }

   public static Identifier id(String path) {
      return Identifier.fromNamespaceAndPath("sit", path);
   }

   public static Platform platform() {
      return platform;
   }
}
