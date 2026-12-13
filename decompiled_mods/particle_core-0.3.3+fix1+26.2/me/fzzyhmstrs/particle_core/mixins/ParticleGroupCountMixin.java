package me.fzzyhmstrs.particle_core.mixins;

import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import me.fallenbreath.conditionalmixin.api.annotation.Condition.Type;
import me.fzzyhmstrs.particle_core.PcConfig;
import me.fzzyhmstrs.particle_core.plugin.PcConditionTester;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.particle.ParticleGroup;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Restriction(require = @Condition(type = Type.TESTER, tester = PcConditionTester.class))
@Environment(EnvType.CLIENT)
@Mixin(value = ParticleGroup.class, priority = 100000)
public class ParticleGroupCountMixin {
   @ModifyConstant(method = "<init>", constant = @Constant(intValue = 16384))
   private int particle_core_modifyParticleMaxCount(int original) {
      return (Integer)PcConfig.INSTANCE.getImpl().getMaxParticlesPerSheet().get();
   }
}
