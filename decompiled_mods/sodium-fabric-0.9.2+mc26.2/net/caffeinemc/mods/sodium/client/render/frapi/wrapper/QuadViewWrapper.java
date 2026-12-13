package net.caffeinemc.mods.sodium.client.render.frapi.wrapper;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import net.caffeinemc.mods.sodium.client.render.model.QuadViewImpl;
import net.caffeinemc.mods.sodium.client.render.model.SodiumQuadAtlas;
import net.caffeinemc.mods.sodium.client.render.model.SodiumShadeMode;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadAtlas;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadView;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.ShadeMode;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.item.ItemStackRenderState.FoilType;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.Direction;
import org.joml.Matrix4f;
import org.joml.Vector2f;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.joml.Vector4f;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class QuadViewWrapper implements QuadView {
   private static final TriState[] TO_FABRIC = new TriState[]{TriState.TRUE, TriState.FALSE, TriState.DEFAULT};
   private QuadViewImpl quad;
   private final Vector4f posVec = new Vector4f();
   private final Vector3f normalVec = new Vector3f();
   private final Vector3f normalVec1 = new Vector3f();

   public QuadViewWrapper(QuadViewImpl quad) {
      this.quad = quad;
   }

   public float x(int vertexIndex) {
      return this.quad.getX(vertexIndex);
   }

   public float y(int vertexIndex) {
      return this.quad.getY(vertexIndex);
   }

   public float z(int vertexIndex) {
      return this.quad.getZ(vertexIndex);
   }

   public float posByIndex(int vertexIndex, int coordinateIndex) {
      return this.quad.posByIndex(vertexIndex, coordinateIndex);
   }

   public Vector3f copyPos(int vertexIndex, @Nullable Vector3f target) {
      return this.quad.copyPos(vertexIndex, target);
   }

   public int color(int vertexIndex) {
      return this.quad.getColor(vertexIndex);
   }

   public float u(int vertexIndex) {
      return this.quad.getTexU(vertexIndex);
   }

   public float v(int vertexIndex) {
      return this.quad.getTexV(vertexIndex);
   }

   public Vector2f copyUv(int vertexIndex, @Nullable Vector2f target) {
      return this.quad.copyUv(vertexIndex, target);
   }

   public int lightmap(int vertexIndex) {
      return this.quad.getLight(vertexIndex);
   }

   public boolean hasNormal(int vertexIndex) {
      return this.quad.hasNormal(vertexIndex);
   }

   public float normalX(int vertexIndex) {
      return this.quad.normalX(vertexIndex);
   }

   public float normalY(int vertexIndex) {
      return this.quad.normalY(vertexIndex);
   }

   public float normalZ(int vertexIndex) {
      return this.quad.normalZ(vertexIndex);
   }

   public @Nullable Vector3f copyNormal(int vertexIndex, @Nullable Vector3f target) {
      return this.quad.copyNormal(vertexIndex, target);
   }

   public Vector3fc faceNormal() {
      return this.quad.faceNormal();
   }

   public @NonNull Direction lightFace() {
      return this.quad.getLightFace();
   }

   public @Nullable Direction nominalFace() {
      return this.quad.getNominalFace();
   }

   public @Nullable Direction cullFace() {
      return this.quad.getCullFace();
   }

   public @Nullable ChunkSectionLayer chunkLayer() {
      return this.quad.getRenderType();
   }

   public RenderType itemRenderType() {
      return this.quad.itemRenderType();
   }

   public boolean emissive() {
      return this.quad.emissive();
   }

   public boolean diffuseShade() {
      return this.quad.diffuseShade();
   }

   public TriState ambientOcclusion() {
      return TO_FABRIC[this.quad.ambientOcclusion().ordinal()];
   }

   public @Nullable FoilType foilType() {
      return this.quad.glint();
   }

   public ShadeMode shadeMode() {
      return this.quad.getShadeMode() == SodiumShadeMode.ENHANCED ? ShadeMode.ENHANCED : ShadeMode.VANILLA;
   }

   public boolean animated() {
      return this.quad.animated();
   }

   public QuadAtlas atlas() {
      return this.quad.getQuadAtlas() == SodiumQuadAtlas.BLOCK ? QuadAtlas.BLOCK : QuadAtlas.ITEM;
   }

   public int tintIndex() {
      return this.quad.getTintIndex();
   }

   public int tag() {
      return this.quad.getTag();
   }

   public final void buffer(int overlayCoords, VertexConsumer vertexConsumer) {
      if (!this.quad.hasVertexNormals()) {
         Vector3fc faceNormal = this.faceNormal();

         for (int i = 0; i < 4; i++) {
            vertexConsumer.addVertex(
               this.x(i),
               this.y(i),
               this.z(i),
               this.color(i),
               this.u(i),
               this.v(i),
               overlayCoords,
               this.lightmap(i),
               faceNormal.x(),
               faceNormal.y(),
               faceNormal.z()
            );
         }
      } else if (this.quad.hasAllVertexNormals()) {
         Vector3f normalVec = this.normalVec;

         for (int i = 0; i < 4; i++) {
            this.copyNormal(i, normalVec);
            vertexConsumer.addVertex(
               this.x(i),
               this.y(i),
               this.z(i),
               this.color(i),
               this.u(i),
               this.v(i),
               overlayCoords,
               this.lightmap(i),
               normalVec.x(),
               normalVec.y(),
               normalVec.z()
            );
         }
      } else {
         Vector3f normalVec = this.normalVec;
         Vector3fc faceNormal = this.faceNormal();

         for (int i = 0; i < 4; i++) {
            if (this.hasNormal(i)) {
               this.copyNormal(i, normalVec);
            } else {
               normalVec.set(faceNormal);
            }

            vertexConsumer.addVertex(
               this.x(i),
               this.y(i),
               this.z(i),
               this.color(i),
               this.u(i),
               this.v(i),
               overlayCoords,
               this.lightmap(i),
               normalVec.x(),
               normalVec.y(),
               normalVec.z()
            );
         }
      }
   }

   public final void buffer(int overlayCoords, Pose pose, VertexConsumer vertexConsumer) {
      Vector4f posVec = this.posVec;
      Vector3f normalVec = this.normalVec;
      Matrix4f posMatrix = pose.pose();
      if (!this.quad.hasVertexNormals()) {
         pose.transformNormal(this.faceNormal(), normalVec);

         for (int i = 0; i < 4; i++) {
            posVec.set(this.x(i), this.y(i), this.z(i), 1.0F);
            posVec.mul(posMatrix);
            vertexConsumer.addVertex(
               posVec.x(),
               posVec.y(),
               posVec.z(),
               this.color(i),
               this.u(i),
               this.v(i),
               overlayCoords,
               this.lightmap(i),
               normalVec.x(),
               normalVec.y(),
               normalVec.z()
            );
         }
      } else if (this.quad.hasAllVertexNormals()) {
         for (int i = 0; i < 4; i++) {
            posVec.set(this.x(i), this.y(i), this.z(i), 1.0F);
            posVec.mul(posMatrix);
            this.copyNormal(i, normalVec);
            pose.transformNormal(normalVec, normalVec);
            vertexConsumer.addVertex(
               posVec.x(),
               posVec.y(),
               posVec.z(),
               this.color(i),
               this.u(i),
               this.v(i),
               overlayCoords,
               this.lightmap(i),
               normalVec.x(),
               normalVec.y(),
               normalVec.z()
            );
         }
      } else {
         Vector3f transformedFaceNormal = pose.transformNormal(this.faceNormal(), this.normalVec1);

         for (int i = 0; i < 4; i++) {
            posVec.set(this.x(i), this.y(i), this.z(i), 1.0F);
            posVec.mul(posMatrix);
            if (this.hasNormal(i)) {
               this.copyNormal(i, normalVec);
               pose.transformNormal(normalVec, normalVec);
            } else {
               normalVec.set(transformedFaceNormal);
            }

            vertexConsumer.addVertex(
               posVec.x(),
               posVec.y(),
               posVec.z(),
               this.color(i),
               this.u(i),
               this.v(i),
               overlayCoords,
               this.lightmap(i),
               normalVec.x(),
               normalVec.y(),
               normalVec.z()
            );
         }
      }
   }

   public QuadViewImpl getOriginal() {
      return this.quad;
   }

   protected void setDelegate(QuadViewImpl impl) {
      this.quad = impl;
   }
}
