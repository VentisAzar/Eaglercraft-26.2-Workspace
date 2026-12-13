package net.caffeinemc.mods.sodium.client.util.sorting;

import com.mojang.blaze3d.vertex.VertexSorting;
import org.joml.Vector3f;

public interface VertexSortingExtended extends VertexSorting {
   float applyMetric(float var1, float var2, float var3);

   default float applyMetric(Vector3f vector) {
      return this.applyMetric(vector.x, vector.y, vector.z);
   }
}
