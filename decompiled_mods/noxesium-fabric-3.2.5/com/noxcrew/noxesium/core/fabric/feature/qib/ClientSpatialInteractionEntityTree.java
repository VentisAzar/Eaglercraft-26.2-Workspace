package com.noxcrew.noxesium.core.fabric.feature.qib;

import com.mojang.datafixers.util.Pair;
import com.noxcrew.noxesium.core.fabric.NoxesiumMod;
import com.noxcrew.noxesium.core.nms.feature.qib.SpatialTree;
import com.noxcrew.noxesium.core.registry.CommonEntityComponentTypes;
import java.util.HashSet;
import java.util.Set;
import net.kyori.adventure.key.Key;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

public class ClientSpatialInteractionEntityTree extends SpatialTree {
   private HashSet<Pair<Key, AABB>> modelContents = new HashSet<>();

   public ClientSpatialInteractionEntityTree() {
      super(new EntityMBRConverter());
      this.staticModel.load(Set.of());
   }

   public Set<Pair<Key, AABB>> getModelContents() {
      return this.modelContents;
   }

   @Nullable
   @Override
   public Entity getEntity(int entityId) {
      return Minecraft.getInstance().level.getEntity(entityId);
   }

   @Override
   protected void rebuild() {
      if (!this.rebuilding.get()) {
         ClientLevel world = Minecraft.getInstance().level;
         if (world != null) {
            int oldStaticEntities = this.staticEntities.size();
            int oldAddedEntities = this.pendingEntities.size();
            int oldRemovingEntities = this.removedEntities.size();
            super.rebuild();
            if (NoxesiumMod.getInstance().getConfig().showQibSystemDebugging()) {
               if (Minecraft.getInstance().player != null) {
                  MutableComponent message = Component.literal(
                     "§eRebuilt spatial model, before: §f[S"
                        + oldStaticEntities
                        + ", A"
                        + oldAddedEntities
                        + ", R"
                        + oldRemovingEntities
                        + "]§e, after: §f[S"
                        + this.staticEntities.size()
                        + ", A"
                        + this.pendingEntities.size()
                        + ", R"
                        + this.removedEntities.size()
                        + "]"
                  );
                  NoxesiumMod.getInstance().ensureMain(() -> Minecraft.getInstance().gui.hud.getChat().addClientSystemMessage(message));
               }

               HashSet<Pair<Key, AABB>> newContents = new HashSet<>();

               for (Integer entity : this.staticEntities) {
                  Entity fetched = world.getEntity(entity);
                  if (fetched != null) {
                     Key type = (Key)fetched.noxesium$getComponent(CommonEntityComponentTypes.QIB_BEHAVIOR);
                     if (type != null) {
                        newContents.add(Pair.of(type, fetched.getBoundingBox()));
                     }
                  }
               }

               this.modelContents = newContents;
            }
         }
      }
   }
}
