package com.noxcrew.noxesium.core.fabric.feature.qib;

import com.mojang.datafixers.util.Pair;
import com.noxcrew.noxesium.api.NoxesiumApi;
import java.awt.Color;
import java.util.Random;
import java.util.Set;
import net.kyori.adventure.key.Key;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.debug.DebugRenderer.SimpleDebugRenderer;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.TextGizmo.Style;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class SpatialDebuggingRenderer implements SimpleDebugRenderer {
   public void emitGizmos(double cameraX, double cameraY, double cameraZ, DebugValueAccess debugValueAccess, Frustum frustum, float v3) {
      Set<Pair<Key, AABB>> models = NoxesiumApi.getInstance()
         .getFeatureOptional(QibBehaviorModule.class)
         .map(module -> module.getSpatialTree().getModelContents())
         .orElse(null);
      if (models != null) {
         for (Pair<Key, AABB> pair : models) {
            Random seededRandom = new Random(((Key)pair.getFirst()).hashCode());
            Color color = new Color(seededRandom.nextInt());
            Gizmos.cuboid((AABB)pair.getSecond(), GizmoStyle.stroke(color.getRGB()));
         }

         for (Pair<Key, AABB> pair : models) {
            if (!((Key)pair.getFirst()).asString().isBlank()) {
               Vec3 center = ((AABB)pair.getSecond()).getCenter();
               Gizmos.billboardText(((Key)pair.getFirst()).asString(), center, Style.whiteAndCentered());
            }
         }
      }
   }
}
