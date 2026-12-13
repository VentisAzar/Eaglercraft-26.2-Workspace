package squeek.appleskin.mixin;

import com.mojang.datafixers.util.Either;
import java.util.List;
import java.util.Optional;
import mezz.jei.fabric.platform.RenderHelper;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import squeek.appleskin.client.TooltipOverlayHandler;

@Mixin(RenderHelper.class)
public class JEIRenderHelperMixin {
   @Inject(at = @At("HEAD"), method = "renderTooltip", require = 0)
   private void renderFoodPre(
      GuiGraphicsExtractor guiGraphics, List<Either<FormattedText, TooltipComponent>> elements, int x, int y, Font font, ItemStack stack, CallbackInfo info
   ) {
      for (int i = 0; i < elements.size(); i++) {
         Either<FormattedText, TooltipComponent> element = elements.get(i);
         Optional<FormattedText> maybeLeft = element.left();
         if (!maybeLeft.isEmpty()) {
            FormattedText left = maybeLeft.get();
            if (left instanceof TooltipOverlayHandler.FoodOverlayTextComponent) {
               TooltipOverlayHandler.FoodOverlay tooltipData = ((TooltipOverlayHandler.FoodOverlayTextComponent)left).foodOverlay;
               elements.set(i, Either.right(tooltipData));
            }
         }
      }
   }
}
