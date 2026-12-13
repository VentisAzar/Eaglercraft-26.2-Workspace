package net.fabricmc.fabric.api.client.renderer.v1.mesh;

import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.item.ItemStackRenderState.FoilType;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material.Baked;
import net.minecraft.core.Direction;
import org.joml.Vector2f;
import org.joml.Vector2fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

public interface QuadEmitter extends MutableQuadView {
   QuadEmitter pos(int var1, float var2, float var3, float var4);

   default QuadEmitter pos(int vertexIndex, Vector3f pos) {
      MutableQuadView.super.pos(vertexIndex, pos);
      return this;
   }

   default QuadEmitter pos(int vertexIndex, Vector3fc pos) {
      MutableQuadView.super.pos(vertexIndex, pos);
      return this;
   }

   default QuadEmitter translate(float x, float y, float z) {
      MutableQuadView.super.translate(x, y, z);
      return this;
   }

   QuadEmitter color(int var1, int var2);

   default QuadEmitter color(int c0, int c1, int c2, int c3) {
      MutableQuadView.super.color(c0, c1, c2, c3);
      return this;
   }

   default QuadEmitter multiplyColor(int color) {
      MutableQuadView.super.multiplyColor(color);
      return this;
   }

   QuadEmitter uv(int var1, float var2, float var3);

   default QuadEmitter uv(int vertexIndex, Vector2f uv) {
      MutableQuadView.super.uv(vertexIndex, uv);
      return this;
   }

   default QuadEmitter uv(int vertexIndex, Vector2fc uv) {
      MutableQuadView.super.uv(vertexIndex, uv);
      return this;
   }

   @Override
   default MutableQuadView uvUnitSquare() {
      MutableQuadView.super.uvUnitSquare();
      return this;
   }

   default QuadEmitter materialBake(Baked material, int bakeFlags) {
      MutableQuadView.super.materialBake(material, bakeFlags);
      return this;
   }

   default QuadEmitter postMaterialBake(Baked material) {
      MutableQuadView.super.postMaterialBake(material);
      return this;
   }

   QuadEmitter lightmap(int var1, int var2);

   default QuadEmitter lightmap(int l0, int l1, int l2, int l3) {
      MutableQuadView.super.lightmap(l0, l1, l2, l3);
      return this;
   }

   default QuadEmitter minLightmap(int lightmap) {
      MutableQuadView.super.minLightmap(lightmap);
      return this;
   }

   QuadEmitter normal(int var1, float var2, float var3, float var4);

   default QuadEmitter normal(int vertexIndex, Vector3f normal) {
      MutableQuadView.super.normal(vertexIndex, normal);
      return this;
   }

   default QuadEmitter normal(int vertexIndex, Vector3fc normal) {
      MutableQuadView.super.normal(vertexIndex, normal);
      return this;
   }

   QuadEmitter nominalFace(@Nullable Direction var1);

   QuadEmitter cullFace(@Nullable Direction var1);

   QuadEmitter atlas(QuadAtlas var1);

   QuadEmitter chunkLayer(ChunkSectionLayer var1);

   QuadEmitter itemRenderType(RenderType var1);

   QuadEmitter emissive(boolean var1);

   QuadEmitter diffuseShade(boolean var1);

   QuadEmitter ambientOcclusion(TriState var1);

   QuadEmitter foilType(@Nullable FoilType var1);

   QuadEmitter shadeMode(ShadeMode var1);

   QuadEmitter animated(boolean var1);

   QuadEmitter tintIndex(int var1);

   QuadEmitter tag(int var1);

   QuadEmitter copyFrom(QuadView var1);

   QuadEmitter fromBakedQuad(BakedQuad var1);

   QuadEmitter clear();

   default QuadEmitter square(Direction nominalFace, float left, float bottom, float right, float top, float depth) {
      MutableQuadView.super.square(nominalFace, left, bottom, right, top, depth);
      return this;
   }

   void pushTransform(QuadTransform var1);

   void popTransform();

   QuadEmitter emit();
}
