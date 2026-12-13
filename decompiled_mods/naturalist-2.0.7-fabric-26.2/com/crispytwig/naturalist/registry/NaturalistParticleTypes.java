package com.crispytwig.naturalist.registry;

import com.crispytwig.naturalist.platform.registry.DeferredHolder;
import com.crispytwig.naturalist.platform.registry.DeferredRegister;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;

public class NaturalistParticleTypes {
   public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES = DeferredRegister.create(BuiltInRegistries.PARTICLE_TYPE.key(), "naturalist");
   public static final DeferredHolder<ParticleType<?>, SimpleParticleType> CAPTURE_NET_SWING = PARTICLE_TYPES.register(
      "capture_net_swing", () -> new SimpleParticleType(false) {}
   );
}
