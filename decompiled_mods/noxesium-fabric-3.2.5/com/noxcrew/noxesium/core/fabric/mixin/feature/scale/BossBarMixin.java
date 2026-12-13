package com.noxcrew.noxesium.core.fabric.mixin.feature.scale;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.noxcrew.noxesium.core.fabric.NoxesiumMod;
import com.noxcrew.noxesium.core.fabric.config.NoxesiumConfig;
import com.noxcrew.noxesium.core.feature.GuiElement;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.BossHealthOverlay;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(BossHealthOverlay.class)
public class BossBarMixin {
   @WrapMethod(method = "extractRenderState")
   public void wrapBossBarRender(GuiGraphicsExtractor guiGraphics, Operation<Void> original) {
      NoxesiumConfig config = NoxesiumMod.getInstance().getConfig();
      guiGraphics.noxesium$whileRescaled(GuiElement.BOSS_BAR, () -> {
         guiGraphics.pose().translate((float)(config.bossBarPosition * guiGraphics.guiWidth() / 2.0), 0.0F);
         original.call(new Object[]{guiGraphics});
      });
   }
}
