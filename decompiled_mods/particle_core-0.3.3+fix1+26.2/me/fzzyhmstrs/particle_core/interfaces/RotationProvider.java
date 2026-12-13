package me.fzzyhmstrs.particle_core.interfaces;

import net.minecraft.client.Camera;
import org.joml.Vector3f;

public interface RotationProvider {
   Vector3f particle_core_getDefaultBillboardVectors(float var1, float var2);

   void particle_core_setupDefaultBillboardVectors(Camera var1);
}
