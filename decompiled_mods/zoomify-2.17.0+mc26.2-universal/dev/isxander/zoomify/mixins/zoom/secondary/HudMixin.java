package dev.isxander.zoomify.mixins.zoom.secondary;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.isxander.zoomify.Zoomify;
import dev.isxander.zoomify.config.ZoomifySettings;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Hud.class)
public class HudMixin {
   @WrapMethod(method = "extractRenderState")
   private void preventHudRender(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, Operation<Void> original) {
      if (!Zoomify.INSTANCE.getSecondaryZooming() || !(Boolean)ZoomifySettings.Companion.getSecondaryHideHUDOnZoom().get()) {
         original.call(new Object[]{graphics, deltaTracker});
      }
   }
}
