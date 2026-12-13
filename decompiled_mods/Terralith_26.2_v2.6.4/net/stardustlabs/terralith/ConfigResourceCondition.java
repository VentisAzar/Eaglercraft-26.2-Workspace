package net.stardustlabs.terralith;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditionType;
import net.minecraft.resources.RegistryOps.RegistryInfoLookup;
import net.stardustlabs.terralith.config.ConfigHandler;

public record ConfigResourceCondition(String key, boolean invert) implements ResourceCondition {
   public static final MapCodec<ConfigResourceCondition> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            Codec.STRING.fieldOf("key").forGetter(ConfigResourceCondition::key),
            Codec.BOOL.optionalFieldOf("invert", false).forGetter(ConfigResourceCondition::invert)
         )
         .apply(instance, ConfigResourceCondition::new)
   );
   public static final ResourceConditionType<ConfigResourceCondition> TYPE = ResourceConditionType.create(Terralith.id("config"), CODEC);

   public ResourceConditionType<?> getType() {
      return TYPE;
   }

   public boolean test(RegistryInfoLookup registries) {
      boolean test = ConfigHandler.getState().test(this.key);
      return this.invert != test;
   }
}
