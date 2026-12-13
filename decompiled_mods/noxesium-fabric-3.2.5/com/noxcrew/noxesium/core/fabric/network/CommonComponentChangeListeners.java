package com.noxcrew.noxesium.core.fabric.network;

import com.noxcrew.noxesium.api.NoxesiumApi;
import com.noxcrew.noxesium.api.component.ComponentChangeContext;
import com.noxcrew.noxesium.api.component.GameComponents;
import com.noxcrew.noxesium.api.component.NoxesiumComponentType;
import com.noxcrew.noxesium.api.feature.NoxesiumFeature;
import com.noxcrew.noxesium.api.nms.serialization.ComponentSerializerRegistry;
import com.noxcrew.noxesium.api.nms.serialization.ComponentSerializers;
import com.noxcrew.noxesium.api.registry.NoxesiumRegistries;
import com.noxcrew.noxesium.core.fabric.NoxesiumMod;
import com.noxcrew.noxesium.core.fabric.feature.qib.QibBehaviorModule;
import com.noxcrew.noxesium.core.fabric.mixin.component.EntityExt;
import com.noxcrew.noxesium.core.fabric.mixin.feature.mouse.MouseHandlerExt;
import com.noxcrew.noxesium.core.feature.DebugOption;
import com.noxcrew.noxesium.core.nms.registry.NmsGameComponentTypes;
import com.noxcrew.noxesium.core.registry.CommonEntityComponentTypes;
import com.noxcrew.noxesium.core.registry.CommonGameComponentTypes;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Interaction;

public class CommonComponentChangeListeners extends NoxesiumFeature {
   public CommonComponentChangeListeners() {
      this.listenEntity(CommonEntityComponentTypes.HITBOX_OVERRIDE, (ignored, context) -> {
         Entity entity = (Entity)context.receiver();
         entity.setBoundingBox(((EntityExt)entity).invokeMakeBoundingBox());
      });
      this.listenEntity(CommonEntityComponentTypes.QIB_BEHAVIOR, (ignored, context) -> {
         Entity entity = (Entity)context.receiver();
         if (entity instanceof Interaction interaction) {
            NoxesiumApi.getInstance().getFeatureOptional(QibBehaviorModule.class).ifPresent(module -> {
               if (context.newValue() == null) {
                  module.getSpatialTree().remove(interaction);
               } else {
                  module.getSpatialTree().update(interaction);
               }
            });
         }
      });
      this.listenGame(CommonGameComponentTypes.CAMERA_LOCKED, (ignored, context) -> {
         if (context.oldValue() != null && context.newValue() == null) {
            MouseHandlerExt mouseHandler = (MouseHandlerExt)Minecraft.getInstance().mouseHandler;
            mouseHandler.setAccumulatedDeltaX(0.0);
            mouseHandler.setAccumulatedDeltaY(0.0);
         }
      });
      this.listenGame(CommonGameComponentTypes.DISABLE_VANILLA_MUSIC, (ignored, context) -> {
         if (context.newValue() != null) {
            Minecraft.getInstance().getMusicManager().stopPlaying();
         }
      });
      this.listenGame(
         CommonGameComponentTypes.RESTRICT_DEBUG_OPTIONS,
         (ignored, context) -> {
            if (Minecraft.getInstance().options != null) {
               Minecraft.getInstance().options.save();
            }

            if (Minecraft.getInstance().levelExtractor != null) {
               Minecraft.getInstance().levelExtractor.allChanged();
            }

            if (context.newValue() != null
               && ((List)context.newValue()).contains(DebugOption.HIDE_UI.getKeyCode())
               && Minecraft.getInstance().gui.hud.isHidden()) {
               Minecraft.getInstance().gui.hud.toggle();
            }
         }
      );
      this.listenGame(NmsGameComponentTypes.CUSTOM_CREATIVE_ITEMS, (ignored, context) -> NoxesiumMod.getInstance().hasCreativeTabChanged = true);
      this.listenGame(CommonGameComponentTypes.DISABLE_ALL_DEBUG_RENDERERS, (ignored, context) -> Minecraft.getInstance().debugEntries.rebuildCurrentList());
      this.listenGame(CommonGameComponentTypes.DEBUG_ENTRIES_ALLOWED, (ignored, context) -> Minecraft.getInstance().debugEntries.rebuildCurrentList());
      this.listenGame(CommonGameComponentTypes.DEBUG_ENTRIES_DENIED, (ignored, context) -> Minecraft.getInstance().debugEntries.rebuildCurrentList());
      this.listenGame(CommonGameComponentTypes.DEBUG_ENTRIES_OVERRIDE, (ignored, context) -> Minecraft.getInstance().debugEntries.rebuildCurrentList());
   }

   private <T> void listenEntity(NoxesiumComponentType<T> type, BiConsumer<CommonComponentChangeListeners, ComponentChangeContext<T, Entity>> consumer) {
      ComponentSerializers<T> serializer = ComponentSerializerRegistry.getSerializers(NoxesiumRegistries.ENTITY_COMPONENTS, type);
      if (serializer != null && serializer.listener() != null) {
         serializer.listener().addListener(this, (reference, context) -> {
            if (this.isRegistered()) {
               consumer.accept(reference, context);
            }
         });
      }
   }

   private <T> void listenGame(NoxesiumComponentType<T> type, BiConsumer<CommonComponentChangeListeners, ComponentChangeContext<T, GameComponents>> consumer) {
      ComponentSerializers<T> serializer = ComponentSerializerRegistry.getSerializers(NoxesiumRegistries.GAME_COMPONENTS, type);
      if (serializer != null && serializer.listener() != null) {
         serializer.listener().addListener(this, (reference, context) -> {
            if (this.isRegistered()) {
               consumer.accept(reference, context);
            }
         });
      }
   }
}
