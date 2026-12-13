package net.caffeinemc.mods.sodium.client.render.chunk.occlusion;

import net.minecraft.client.Camera;
import net.minecraft.world.phys.Vec3;

public class AsyncCameraTimingControl {
   private static final double ENTER_SYNC_STEP_THRESHOLD = 32.0;
   private static final double EXIT_SYNC_STEP_THRESHOLD = 20.0;
   private Vec3 previousPosition;
   private boolean isSyncRendering = false;

   public boolean getShouldRenderSync(Camera camera) {
      Vec3 cameraPosition = camera.position();
      if (this.previousPosition == null) {
         this.previousPosition = cameraPosition;
         return true;
      }

      double distance = Math.max(
         Math.abs(cameraPosition.x - this.previousPosition.x),
         Math.max(Math.abs(cameraPosition.y - this.previousPosition.y), Math.abs(cameraPosition.z - this.previousPosition.z))
      );
      if (this.isSyncRendering && distance <= 20.0) {
         this.isSyncRendering = false;
      } else if (!this.isSyncRendering && distance >= 32.0) {
         this.isSyncRendering = true;
      }

      this.previousPosition = cameraPosition;
      return this.isSyncRendering;
   }
}
