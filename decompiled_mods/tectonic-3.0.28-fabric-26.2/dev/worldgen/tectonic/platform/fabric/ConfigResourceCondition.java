package dev.worldgen.tectonic.platform.fabric;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.worldgen.tectonic.Tectonic;
import dev.worldgen.tectonic.config.ConfigState;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditionType;
import net.minecraft.resources.RegistryOps.RegistryInfoLookup;

public record ConfigResourceCondition(String key) implements ResourceCondition {
   public static final MapCodec<ConfigResourceCondition> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(Codec.STRING.fieldOf("key").forGetter(ConfigResourceCondition::key)).apply(instance, ConfigResourceCondition::new)
   );
   public static final ResourceConditionType<ConfigResourceCondition> TYPE = ResourceConditionType.create(Tectonic.id("config"), CODEC);

   public ResourceConditionType<?> getType() {
      return TYPE;
   }

   public boolean test(RegistryInfoLookup registries) {
      return ((ConfigState)Tectonic.CONFIG.getState()).test(this.key);
   }
}
