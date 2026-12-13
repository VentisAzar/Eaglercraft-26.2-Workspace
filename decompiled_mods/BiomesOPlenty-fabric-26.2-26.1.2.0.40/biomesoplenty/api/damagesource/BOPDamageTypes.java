package biomesoplenty.api.damagesource;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;

public class BOPDamageTypes {
   public static final ResourceKey<DamageType> BRAMBLE = register("bramble");
   public static final ResourceKey<DamageType> FUMAROLE = register("fumarole");

   private static ResourceKey<DamageType> register(String name) {
      return ResourceKey.create(Registries.DAMAGE_TYPE, Identifier.fromNamespaceAndPath("biomesoplenty", name));
   }
}
