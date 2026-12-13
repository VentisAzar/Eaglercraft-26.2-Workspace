package net.fabricmc.fabric.impl.client.renderer;

import net.fabricmc.fabric.api.client.renderer.v1.mesh.MutableMesh;
import org.jspecify.annotations.Nullable;

public interface LayerRenderStateExtension {
   @Nullable MutableMesh fabric_getMutableMesh();
}
