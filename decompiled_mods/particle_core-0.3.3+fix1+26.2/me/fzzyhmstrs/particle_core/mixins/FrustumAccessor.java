package me.fzzyhmstrs.particle_core.mixins;

import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import me.fallenbreath.conditionalmixin.api.annotation.Condition.Type;
import me.fzzyhmstrs.particle_core.plugin.PcConditionTester;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.culling.Frustum;
import org.joml.FrustumIntersection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Restriction(require = @Condition(type = Type.TESTER, tester = PcConditionTester.class))
@Environment(EnvType.CLIENT)
@Mixin(Frustum.class)
public interface FrustumAccessor {
   @Accessor("intersection")
   FrustumIntersection getIntersection();

   @Accessor("camX")
   double getCamX();

   @Accessor("camY")
   double getCamY();

   @Accessor("camZ")
   double getCamZ();
}
