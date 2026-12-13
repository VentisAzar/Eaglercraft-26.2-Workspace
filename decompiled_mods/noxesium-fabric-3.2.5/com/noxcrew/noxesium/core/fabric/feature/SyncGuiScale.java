package com.noxcrew.noxesium.core.fabric.feature;

import com.mojang.blaze3d.platform.Window;
import com.noxcrew.noxesium.api.feature.NoxesiumFeature;
import com.noxcrew.noxesium.api.network.NoxesiumServerboundNetworking;
import com.noxcrew.noxesium.core.feature.ChatVisibility;
import com.noxcrew.noxesium.core.feature.ClientSettings;
import com.noxcrew.noxesium.core.network.serverbound.ServerboundClientSettingsPacketV2;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.world.entity.player.ChatVisiblity;

public class SyncGuiScale extends NoxesiumFeature {
   private boolean requested = false;
   private int requestedCooldown = 0;

   public SyncGuiScale() {
      ClientTickEvents.END_CLIENT_TICK
         .register(
            (EndTick)ignored -> {
               if (this.isRegistered()) {
                  if (this.requested && this.requestedCooldown-- <= 0) {
                     this.requested = false;
                     this.requestedCooldown = 20;
                     if (Minecraft.getInstance().getConnection() != null) {
                        Window window = Minecraft.getInstance().getWindow();
                        Options options = Minecraft.getInstance().options;

                        NoxesiumServerboundNetworking.send(
                           new ServerboundClientSettingsPacketV2(
                              new ClientSettings(
                                 (Integer)options.guiScale().get(),
                                 window.getGuiScale(),
                                 window.getGuiScaledWidth(),
                                 window.getGuiScaledHeight(),
                                 Minecraft.getInstance().isEnforceUnicode(),
                                 false,
                                 (Double)options.notificationDisplayTime().get(),
                                 switch ((ChatVisiblity)options.chatVisibility().get()) {
                                    case FULL -> ChatVisibility.FULL;
                                    case HIDDEN -> ChatVisibility.HIDDEN;
                                    case SYSTEM -> ChatVisibility.SYSTEM;
                                    default -> throw new MatchException(null, null);
                                 },
                                 (Double)options.chatWidth().get(),
                                 (Double)options.chatHeightUnfocused().get(),
                                 (Integer)options.fov().get(),
                                 (Double)options.fovEffectScale().get()
                              )
                           )
                        );
                     }
                  }
               }
            }
         );
   }

   public void onRegister() {
      this.syncGuiScale();
   }

   public void syncGuiScale() {
      this.requested = true;
   }
}
