package dev.imb11.sounds.mixin;

import dev.isxander.yacl3.api.utils.Dimension;
import dev.isxander.yacl3.gui.YACLScreen;
import dev.isxander.yacl3.gui.controllers.ActionController;
import dev.isxander.yacl3.gui.controllers.ControllerWidget;
import dev.isxander.yacl3.gui.controllers.ActionController.ActionControllerElement;
import dev.isxander.yacl3.gui.utils.GuiUtils;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(value = ActionControllerElement.class, remap = false)
public abstract class ActionControllerElementMixin extends ControllerWidget<ActionController> {
   public ActionControllerElementMixin(ActionController control, YACLScreen screen, Dimension<Integer> dim) {
      super(control, screen, dim);
   }

   @Inject(method = "executeAction", at = @At("HEAD"), cancellable = true)
   public void $dontClickSound(CallbackInfo ci) {
      if (((ActionController)this.control).option().name().getString().contains(Component.translatable("sounds.config.preview.name").getString().split(" ")[0])
         )
       {
         ci.cancel();
         ((ActionController)this.control).option().action().accept(this.screen, ((ActionController)this.control).option());
      }
   }

   public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
      if (((ActionController)this.control).option().name().getString().contains(Component.translatable("sounds.config.preview.name").getString().split(" ")[0])
         )
       {
         this.hovered = this.isMouseOver(mouseX, mouseY);
         Component name = ((ActionController)this.control).option().changed() ? this.modifiedOptionName : ((ActionController)this.control).option().name();
         Component shortenedName = Component.literal(
               GuiUtils.shortenString(
                  name.getString(), this.textRenderer, (Integer)this.getDimension().width() - this.getControlWidth() - this.getXPadding() - 7, "..."
               )
            )
            .setStyle(name.getStyle());
         this.drawButtonRect(
            graphics,
            (Integer)this.getDimension().x(),
            (Integer)this.getDimension().y(),
            (Integer)this.getDimension().xLimit(),
            (Integer)this.getDimension().yLimit(),
            this.hovered || this.focused,
            this.isAvailable()
         );
         graphics.text(this.textRenderer, shortenedName, (Integer)this.getDimension().x() + this.getXPadding(), this.getTextY(), this.getValueColor(), true);
         String valueText = "LISTEN";
         graphics.text(
            this.textRenderer,
            valueText,
            (Integer)this.getDimension().xLimit() - this.textRenderer.width(valueText) - this.getXPadding(),
            this.getTextY(),
            this.getValueColor(),
            true
         );
         if (this.isHovered()) {
            this.extractHoveredControl(graphics, mouseX, mouseY, delta);
         }
      } else {
         super.extractRenderState(graphics, mouseX, mouseY, delta);
      }
   }
}
