package com.noxcrew.noxesium.core.fabric.mixin.feature.scale;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.noxcrew.noxesium.core.feature.GuiElement;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.components.ChatComponent.DisplayMode;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ChatComponent.class)
public class ChatMixin {
   @WrapMethod(
      method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/gui/Font;IIILnet/minecraft/client/gui/components/ChatComponent$DisplayMode;Z)V"
   )
   public void wrapChatRender(
      GuiGraphicsExtractor graphics,
      Font font,
      int ticks,
      int mouseX,
      int mouseY,
      DisplayMode displayMode,
      boolean changeCursorOnInsertions,
      Operation<Void> original
   ) {
      graphics.noxesium$whileRescaled(
         GuiElement.CHAT, () -> original.call(new Object[]{graphics, font, ticks, mouseX, mouseY, displayMode, changeCursorOnInsertions})
      );
   }
}
