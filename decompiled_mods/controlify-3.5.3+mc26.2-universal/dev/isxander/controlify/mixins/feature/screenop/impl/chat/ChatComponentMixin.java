package dev.isxander.controlify.mixins.feature.screenop.impl.chat;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.isxander.controlify.screenop.keyboard.ChatKeyboardDucky;
import dev.isxander.controlify.utils.MinecraftUtil;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.screens.ChatScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ChatComponent.class)
public abstract class ChatComponentMixin {
   @Unique
   private static final int VANILLA_CHAT_PADDING = 40;
   @Unique
   private static final int SHIFTED_CHAT_PADDING = 20;

   @ModifyExpressionValue(
      method = "extractRenderState(Lnet/minecraft/client/gui/components/ChatComponent$ChatGraphicsAccess;IILnet/minecraft/client/gui/components/ChatComponent$DisplayMode;)V",
      at = @At("MIXINEXTRAS:EXPRESSION")
   )
   @Definition(id = "floor", method = "Lnet/minecraft/util/Mth;floor(F)I")
   @Expression("floor((float) (@(?) - 40) / ?)")
   private int modifyChatOffset(int y) {
      return MinecraftUtil.getScreen() instanceof ChatScreen chat ? (int)(y * (1.0F - ChatKeyboardDucky.getKeyboardShiftAmount(chat))) : y;
   }

   @ModifyExpressionValue(
      method = "extractRenderState(Lnet/minecraft/client/gui/components/ChatComponent$ChatGraphicsAccess;IILnet/minecraft/client/gui/components/ChatComponent$DisplayMode;)V",
      at = @At(value = "CONSTANT", args = "intValue=40")
   )
   private int modifyChatToInputPadding(int padding) {
      return MinecraftUtil.getScreen() instanceof ChatScreen chat && ChatKeyboardDucky.getKeyboardShiftAmount(chat) > 0.0F ? 20 : padding;
   }
}
