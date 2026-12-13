package com.noxcrew.noxesium.core.fabric.feature;

import com.noxcrew.noxesium.core.fabric.NoxesiumMod;
import com.noxcrew.noxesium.core.fabric.config.NoxesiumConfig;
import com.noxcrew.noxesium.core.feature.GuiElement;
import com.noxcrew.noxesium.core.feature.MapLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MapRenderer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.MapRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.joml.Matrix3x2fStack;

public class CustomMapUiWidget {
   public static final Identifier MAP_BACKGROUND = Identifier.withDefaultNamespace("map/map_background");
   public static final Identifier MAP_BACKGROUND_CHECKERBOARD = Identifier.withDefaultNamespace("map/map_background_checkerboard");
   private static final MapRenderState mapRenderState = new MapRenderState();

   public static void extract(GuiGraphicsExtractor guiGraphics) {
      Minecraft minecraft = Minecraft.getInstance();
      if (!minecraft.gui.hud.isHidden()) {
         if (minecraft.player != null) {
            NoxesiumConfig config = NoxesiumMod.getInstance().getConfig();
            if (config.shouldRenderMapsInUi()) {
               HumanoidArm mainArm = minecraft.player.getMainArm();

               for (HumanoidArm arm : HumanoidArm.values()) {
                  if (hasMapItem(minecraft.player, arm)) {
                     guiGraphics.nextStratum();
                     Matrix3x2fStack pose = guiGraphics.pose();
                     pose.pushMatrix();
                     renderMap(
                        minecraft,
                        guiGraphics,
                        pose,
                        arm,
                        minecraft.player.getItemInHand(mainArm == arm ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND),
                        config
                     );
                     pose.popMatrix();
                  }
               }
            }
         }
      }
   }

   private static boolean hasMapItem(LocalPlayer player, HumanoidArm arm) {
      HumanoidArm mainArm = player.getMainArm();
      InteractionHand hand = mainArm == arm ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
      ItemStack item = player.getItemInHand(hand);
      ItemStack otherHand = player.getItemInHand(hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
      return item.is(Items.FILLED_MAP) && (hand == InteractionHand.OFF_HAND || !otherHand.isEmpty());
   }

   private static void renderMap(
      Minecraft minecraft, GuiGraphicsExtractor graphics, Matrix3x2fStack pose, HumanoidArm arm, ItemStack item, NoxesiumConfig config
   ) {
      MapLocation setting = NoxesiumMod.getInstance().getConfig().mapUiLocation;
      boolean flipped = setting.isFlipped();
      float padding = 15.0F;
      int border = 7;
      int size = 128;
      float scale = (float)config.getScale(GuiElement.MAP) * 1.5F;
      float scaledHeight = size * scale;
      float offset = (float)((config.mapPosition + 1.0) * (graphics.guiHeight() - 2.0F * padding - scaledHeight) / 2.0);
      if (arm == HumanoidArm.RIGHT != flipped) {
         pose.translate(graphics.guiWidth() - 2.0F * padding - scaledHeight, offset);
      } else {
         pose.translate(0.0F, offset);
      }

      pose.translate(padding, padding);
      pose.scale(scale, scale);
      MapId mapId = (MapId)item.get(DataComponents.MAP_ID);
      MapItemSavedData mapitemsaveddata = MapItem.getSavedData(mapId, minecraft.level);
      graphics.blitSprite(
         RenderPipelines.GUI_TEXTURED,
         mapitemsaveddata == null ? MAP_BACKGROUND : MAP_BACKGROUND_CHECKERBOARD,
         -border,
         -border,
         size + 2 * border,
         size + 2 * border
      );
      if (mapitemsaveddata != null) {
         MapRenderer mapRenderer = minecraft.getMapRenderer();
         mapRenderer.extractRenderState(mapId, mapitemsaveddata, mapRenderState);
         mapRenderState.decorations.forEach(it -> it.renderOnFrame = true);
         graphics.map(mapRenderState);
      }
   }
}
