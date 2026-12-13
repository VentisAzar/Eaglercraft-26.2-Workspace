package net.fabricmc.fabric.impl.client.indigo.renderer.aocalc;

import net.fabricmc.fabric.impl.client.indigo.Indigo;

@FunctionalInterface
interface AoVertexClampFunction {
   AoVertexClampFunction CLAMP_FUNC = Indigo.FIX_EXTERIOR_VERTEX_LIGHTING ? x -> x < 0.0F ? 0.0F : (x > 1.0F ? 1.0F : x) : x -> x;

   float clamp(float var1);
}
