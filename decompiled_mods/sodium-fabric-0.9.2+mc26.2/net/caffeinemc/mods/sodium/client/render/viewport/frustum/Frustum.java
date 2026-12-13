package net.caffeinemc.mods.sodium.client.render.viewport.frustum;

public interface Frustum {
   boolean testAab(float var1, float var2, float var3, float var4, float var5, float var6);

   int intersectAab(float var1, float var2, float var3, float var4, float var5, float var6);

   boolean testSection(float var1, float var2, float var3);

   boolean testSectionExpanded(float var1, float var2, float var3, float var4);
}
