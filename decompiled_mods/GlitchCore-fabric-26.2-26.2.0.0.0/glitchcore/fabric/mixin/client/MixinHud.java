package glitchcore.fabric.mixin.client;

import glitchcore.event.EventManager;
import glitchcore.event.client.RenderHudEvent;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public abstract class MixinHud {
   @Unique
   private DeltaTracker deltaTracker;

   @Shadow(remap = false)
   protected abstract int getAirBubbleYLine(int var1, int var2);

   @Inject(method = "extractRenderState", at = @At("HEAD"), remap = false)
   public void onExtractRenderState(GuiGraphicsExtractor p_282884_, DeltaTracker deltaTracker, CallbackInfo ci) {
      this.deltaTracker = deltaTracker;
   }

   @Inject(method = "extractCameraOverlays", at = @At(value = "INVOKE", target = "net/minecraft/client/player/LocalPlayer.getTicksFrozen()I"), remap = false)
   private void onExtractCameraOverlays(GuiGraphicsExtractor guiGraphics, DeltaTracker p_348538_, CallbackInfo ci) {
      EventManager.fire(
         new RenderHudEvent.Pre(RenderHudEvent.Type.FROSTBITE, (Hud)this, guiGraphics, this.deltaTracker, guiGraphics.guiWidth(), guiGraphics.guiHeight())
      );
   }

   @Inject(
      method = "extractPlayerHealth",
      at = @At(value = "INVOKE", target = "net/minecraft/client/gui/Hud.getVehicleMaxHearts(Lnet/minecraft/world/entity/LivingEntity;)I"),
      remap = false
   )
   private void onExtractFoodLevel(GuiGraphicsExtractor guiGraphics, CallbackInfo ci) {
      EventManager.fire(
         new RenderHudEvent.Pre(RenderHudEvent.Type.FOOD, (Hud)this, guiGraphics, this.deltaTracker, guiGraphics.guiWidth(), guiGraphics.guiHeight())
      );
   }

   @ModifyVariable(method = "extractAirBubbles", at = @At("HEAD"), ordinal = 1, require = 1, argsOnly = true, remap = false)
   private int onBeginRenderAir(int rightTop, GuiGraphicsExtractor guiGraphics, Player player, int vehicleHearts, int y, int x) {
      int yLine = this.getAirBubbleYLine(vehicleHearts, y);
      RenderHudEvent.Pre event = new RenderHudEvent.Pre(
         RenderHudEvent.Type.AIR, (Hud)this, guiGraphics, this.deltaTracker, guiGraphics.guiWidth(), guiGraphics.guiHeight(), yLine
      );
      EventManager.fire(event);
      return event.getRowTop() - 10;
   }
}
