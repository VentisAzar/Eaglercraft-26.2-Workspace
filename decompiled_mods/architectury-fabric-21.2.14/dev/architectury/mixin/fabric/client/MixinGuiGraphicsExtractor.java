package dev.architectury.mixin.fabric.client;

import dev.architectury.event.events.client.ClientTooltipEvent;
import dev.architectury.impl.TooltipEventPositionContextImpl;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiGraphicsExtractor.class)
public abstract class MixinGuiGraphicsExtractor {
   @Unique
   private static ThreadLocal<TooltipEventPositionContextImpl> tooltipPositionContext = ThreadLocal.withInitial(TooltipEventPositionContextImpl::new);

   @Inject(method = "setTooltipForNextFrame(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;II)V", at = @At("HEAD"))
   private void preRenderTooltipItem(Font font, ItemStack stack, int x, int y, CallbackInfo ci) {
      ClientTooltipEvent.additionalContexts().setItem(stack);
   }

   @Inject(method = "tooltip", at = @At("RETURN"))
   private void postRenderTooltipItem(
      Font font, List<ClientTooltipComponent> list, int i, int j, ClientTooltipPositioner clientTooltipPositioner, Identifier resourceLocation, CallbackInfo ci
   ) {
      ClientTooltipEvent.additionalContexts().setItem(null);
   }

   @Inject(method = "tooltip", at = @At("HEAD"), cancellable = true)
   private void renderTooltip(
      Font font, List<ClientTooltipComponent> list, int x, int y, ClientTooltipPositioner positioner, @Nullable Identifier background, CallbackInfo ci
   ) {
      if (!list.isEmpty()) {
         TooltipEventPositionContextImpl positionContext = tooltipPositionContext.get();
         positionContext.reset(x, y);
         if (ClientTooltipEvent.RENDER_PRE.invoker().renderTooltip((GuiGraphicsExtractor)this, list, x, y).isFalse()) {
            ci.cancel();
         } else {
            ClientTooltipEvent.RENDER_MODIFY_POSITION.invoker().renderTooltip((GuiGraphicsExtractor)this, positionContext);
         }
      }
   }

   @ModifyVariable(method = "tooltip", at = @At("HEAD"), ordinal = 0, argsOnly = true)
   private int modifyTooltipX(int original) {
      return tooltipPositionContext.get().getTooltipX();
   }

   @ModifyVariable(method = "tooltip", at = @At("HEAD"), ordinal = 1, argsOnly = true)
   private int modifyTooltipY(int original) {
      return tooltipPositionContext.get().getTooltipY();
   }
}
