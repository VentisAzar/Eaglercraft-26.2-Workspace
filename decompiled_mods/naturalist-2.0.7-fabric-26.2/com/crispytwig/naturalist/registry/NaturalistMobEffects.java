package com.crispytwig.naturalist.registry;

import com.crispytwig.naturalist.platform.registry.DeferredHolder;
import com.crispytwig.naturalist.platform.registry.DeferredRegister;
import com.crispytwig.naturalist.world.effect.AntivenomMobEffect;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

public class NaturalistMobEffects {
   public static final DeferredRegister<MobEffect> MOB_EFFECTS = DeferredRegister.create(BuiltInRegistries.MOB_EFFECT, "naturalist");
   public static final DeferredHolder<MobEffect, MobEffect> ANTIVENOM = MOB_EFFECTS.register(
      "antivenom", () -> new AntivenomMobEffect(MobEffectCategory.BENEFICIAL, 7329458)
   );
}
