package com.noxcrew.noxesium.core.fabric.feature.qib;

import com.noxcrew.noxesium.api.feature.NoxesiumFeature;
import com.noxcrew.noxesium.api.registry.NoxesiumRegistries;
import com.noxcrew.noxesium.core.fabric.NoxesiumMod;
import com.noxcrew.noxesium.core.fabric.mixin.feature.qib.ClientLevelExt;
import com.noxcrew.noxesium.core.nms.feature.qib.QibCollisionManager;
import com.noxcrew.noxesium.core.registry.CommonEntityComponentTypes;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.kyori.adventure.key.Key;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Interaction;
import net.minecraft.world.entity.player.Player;

public class QibBehaviorModule extends NoxesiumFeature {
   private final ClientSpatialInteractionEntityTree spatialTree = new ClientSpatialInteractionEntityTree();
   private QibCollisionManager qibCollisionManager;

   public QibBehaviorModule() {
      ClientTickEvents.END_CLIENT_TICK.register((EndTick)ignored -> {
         if (this.isRegistered() && !NoxesiumRegistries.QIB_EFFECTS.isEmpty()) {
            LocalPlayer player = Minecraft.getInstance().player;
            if (player == null) {
               this.qibCollisionManager = null;
            } else {
               if (this.qibCollisionManager != null && this.qibCollisionManager.getPlayer() != player) {
                  this.qibCollisionManager = null;
               }

               if (this.qibCollisionManager == null) {
                  this.qibCollisionManager = new ClientQibCollisionManager(player, this.spatialTree);
               }

               this.qibCollisionManager.tick();
            }
         } else {
            this.qibCollisionManager = null;
         }
      });
   }

   public void onRegister() {
      this.refresh();
   }

   public void onTransfer() {
      this.refresh();
   }

   public void refresh() {
      this.spatialTree.clear();
      int oldAddedEntities = this.spatialTree.getPendingEntities().size();
      int oldRemovingEntities = this.spatialTree.getRemovedEntities().size();
      ClientLevel level = Minecraft.getInstance().level;
      if (level != null) {
         for (Entity entity : ((ClientLevelExt)level).invokeGetEntities().getAll()) {
            if (entity instanceof Interaction interaction && interaction.noxesium$hasComponent(CommonEntityComponentTypes.QIB_BEHAVIOR)) {
               this.spatialTree.update(interaction);
            }
         }

         if (NoxesiumMod.getInstance().getConfig().showQibSystemDebugging() && Minecraft.getInstance().player != null) {
            Minecraft.getInstance()
               .gui
               .hud
               .getChat()
               .addClientSystemMessage(
                  Component.literal(
                     "§eRefreshed spatial model, before: §f[A"
                        + oldAddedEntities
                        + ", R"
                        + oldRemovingEntities
                        + "]§e, after: §f[A"
                        + this.spatialTree.getPendingEntities().size()
                        + ", R"
                        + this.spatialTree.getRemovedEntities().size()
                        + "]"
                  )
               );
         }
      }
   }

   public ClientSpatialInteractionEntityTree getSpatialTree() {
      return this.spatialTree;
   }

   public void onPlayerJump() {
      if (this.qibCollisionManager != null) {
         this.qibCollisionManager.onPlayerJump();
      }
   }

   public boolean useItemBehavior(Player player, Key behavior) {
      return this.qibCollisionManager != null ? this.qibCollisionManager.onUseItemBehavior(player, behavior) : false;
   }

   public boolean attackItemBehavior(Player player, Key behavior) {
      return this.qibCollisionManager != null ? this.qibCollisionManager.onAttackItemBehavior(player, behavior) : false;
   }
}
