package com.noxcrew.noxesium.core.fabric.mixin.network;

import com.noxcrew.noxesium.api.network.NoxesiumServerboundNetworking;
import com.noxcrew.noxesium.core.fabric.NoxesiumMod;
import com.noxcrew.noxesium.core.network.CommonPackets;
import com.noxcrew.noxesium.core.network.serverbound.ServerboundMouseButtonClickPacket;
import com.noxcrew.noxesium.core.network.serverbound.ServerboundMouseButtonClickPacket.Action;
import com.noxcrew.noxesium.core.network.serverbound.ServerboundMouseButtonClickPacket.Button;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public class MouseButtonClickMixin {
   @Unique
   private final List<Button> noxesium$pressedButtons = new ArrayList<>();

   @Inject(
      method = "releaseMouse",
      at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/InputConstants;grabOrReleaseMouse(Lcom/mojang/blaze3d/platform/Window;IDD)V")
   )
   private void onReleaseMouse(CallbackInfo ci) {
      if (NoxesiumServerboundNetworking.getInstance().shouldSendLazy(CommonPackets.SERVER_MOUSE_BUTTON_CLICK)) {
         Iterator<Button> iterator = this.noxesium$pressedButtons.iterator();

         while (iterator.hasNext()) {
            Button button = iterator.next();
            NoxesiumServerboundNetworking.send(new ServerboundMouseButtonClickPacket(Action.RELEASE, button));
            iterator.remove();
         }
      }
   }

   @Inject(method = "onButton", at = @At("HEAD"))
   private void onButton(long window, MouseButtonInfo info, int action, CallbackInfo ci) {
      Minecraft client = Minecraft.getInstance();
      LocalPlayer player = client.player;
      if (player != null) {
         if (NoxesiumServerboundNetworking.getInstance().shouldSendLazy(CommonPackets.SERVER_MOUSE_BUTTON_CLICK)) {
            if (action == 0 || action == 1) {
               int buttonId = info.button();
               if (buttonId >= 0 && buttonId <= 2) {
                  Button button = switch (buttonId) {
                     case 0 -> Button.LEFT;
                     case 1 -> Button.RIGHT;
                     case 2 -> Button.MIDDLE;
                     default -> throw new IllegalStateException("Unexpected value: " + buttonId);
                  };
                  if (action == 1) {
                     if (!client.gui.hud.getChat().isChatFocused() && client.gui.screen() == null) {
                        if (NoxesiumMod.getInstance().sentButtonClicks.contains(button)) {
                           return;
                        }

                        NoxesiumMod.getInstance().sentButtonClicks.add(button);
                        NoxesiumServerboundNetworking.send(new ServerboundMouseButtonClickPacket(Action.PRESS_DOWN, button));
                        this.noxesium$pressedButtons.add(button);
                     }
                  } else if (this.noxesium$pressedButtons.contains(button)) {
                     NoxesiumServerboundNetworking.send(new ServerboundMouseButtonClickPacket(Action.RELEASE, button));
                     this.noxesium$pressedButtons.remove(button);
                  }
               }
            }
         }
      }
   }
}
