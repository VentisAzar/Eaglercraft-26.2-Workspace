package net.caffeinemc.mods.sodium.client.render.immediate.model;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntIterator;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import java.util.BitSet;
import java.util.Collection;
import java.util.List;
import net.minecraft.client.renderer.block.dispatch.ModelState;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.resources.model.ModelBaker.Interner;
import net.minecraft.client.resources.model.cuboid.ItemModelGenerator;
import net.minecraft.client.resources.model.cuboid.CuboidFace.UVs;
import net.minecraft.client.resources.model.cuboid.ItemModelGenerator.SideDirection;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.BakedQuad.MaterialInfo;
import net.minecraft.client.resources.model.geometry.QuadCollection.Builder;
import net.minecraft.core.Direction;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public abstract class ImprovedItemModelBuilderBase<D> {
   public static final float LAYER_XY_BIAS = 0.005F;

   public static Collection<ImprovedItemModelBuilderBase.SideFace> buildSideFaces(SpriteContents sprite) {
      int width = sprite.width();
      int height = sprite.height();
      ImprovedItemModelBuilderBase.FaceStorage storage = new ImprovedItemModelBuilderBase.FaceStorage();
      sprite.getUniqueFrames().forEach(frame -> {
         for (int pixelY = 0; pixelY < height; pixelY++) {
            for (int pixelX = 0; pixelX < width; pixelX++) {
               storage.tryInsertPixel(sprite, frame, pixelX, pixelY, width, height);
            }
         }
      });
      return storage.buildSideFaces();
   }

   public abstract BakedQuad bakeQuad(Interner var1, Vector3fc var2, Vector3fc var3, UVs var4, MaterialInfo var5, Direction var6, ModelState var7, D var8);

   public void bakeSideQuads(Builder builder, Interner interner, MaterialInfo materialInfo, ModelState modelState, D extraFaceData) {
      SpriteContents sprite = materialInfo.sprite().contents();
      float xScale = 16.0F / sprite.width();
      float yScale = 16.0F / sprite.height();
      float layerBias = materialInfo.tintIndex() * 0.005F;

      for (ImprovedItemModelBuilderBase.SideFace sideFace : buildSideFaces(sprite)) {
         SideDirection faceFacing = sideFace.facing();
         int faceAnchor = sideFace.anchor();
         int faceMin = sideFace.min();
         int faceMax = sideFace.max();
         float minX = faceFacing.isHorizontal() ? faceMin : faceAnchor;
         float minY = faceFacing.isHorizontal() ? faceAnchor : faceMin;
         float length = faceMax - faceMin + 1.0F;
         float u0 = 0.0F;
         float v0 = 0.0F;
         float u1 = 0.0F;
         float v1 = 0.0F;
         if (faceFacing.isHorizontal()) {
            u0 = minX;
            v0 = minY + 0.1F;
            u1 = minX + length;
            v1 = minY + 1.0F - 0.1F;
         } else {
            u0 = minX + 0.1F;
            v0 = minY + length;
            u1 = minX + 1.0F - 0.1F;
            v1 = minY;
         }

         float fromX = minX;
         float fromY = minY;
         float toX = minX;
         float toY = minY;
         switch (faceFacing) {
            case UP:
               toX = minX + length;
               break;
            case LEFT:
               toY = minY + length;
               break;
            case DOWN:
               fromY = minY + 1.0F;
               toY = minY + 1.0F;
               toX = minX + length;
               break;
            case RIGHT:
               fromX = minX + 1.0F;
               toX = minX + 1.0F;
               toY = minY + length;
         }

         fromX *= xScale;
         fromY *= yScale;
         toX *= xScale;
         toY *= yScale;
         fromY = 16.0F - fromY;
         toY = 16.0F - toY;
         switch (faceFacing) {
            case UP:
               fromX -= layerBias;
               toX += layerBias;
               fromY = toY = fromY + layerBias;
               break;
            case LEFT:
               fromY += layerBias;
               toY -= layerBias;
               fromX = toX = fromX - layerBias;
               break;
            case DOWN:
               fromX -= layerBias;
               toX += layerBias;
               fromY = toY -= layerBias;
               break;
            case RIGHT:
               fromY += layerBias;
               toY -= layerBias;
               fromX = toX += layerBias;
         }

         builder.addUnculledFace(
            this.bakeQuad(
               interner,
               new Vector3f(fromX, fromY, 7.5F),
               new Vector3f(toX, toY, 8.5F),
               new UVs(u0 * xScale, v0 * yScale, u1 * xScale, v1 * yScale),
               materialInfo,
               faceFacing.getDirection(),
               modelState,
               extraFaceData
            )
         );
      }
   }

   public record FaceStorage(Int2ObjectMap<BitSet> up, Int2ObjectMap<BitSet> down, Int2ObjectMap<BitSet> left, Int2ObjectMap<BitSet> right) {
      public FaceStorage() {
         this(new Int2ObjectOpenHashMap(), new Int2ObjectOpenHashMap(), new Int2ObjectOpenHashMap(), new Int2ObjectOpenHashMap());
      }

      public void tryInsertPixel(SpriteContents sprite, int frame, int pixelX, int pixelY, int width, int height) {
         boolean opaque = !ItemModelGenerator.isTransparent(sprite, frame, pixelX, pixelY, width, height);
         if (opaque) {
            tryInsertFace(this.up, SideDirection.UP, sprite, frame, pixelX, pixelY, width, height);
            tryInsertFace(this.down, SideDirection.DOWN, sprite, frame, pixelX, pixelY, width, height);
            tryInsertFace(this.left, SideDirection.LEFT, sprite, frame, pixelX, pixelY, width, height);
            tryInsertFace(this.right, SideDirection.RIGHT, sprite, frame, pixelX, pixelY, width, height);
         }
      }

      public List<ImprovedItemModelBuilderBase.SideFace> buildSideFaces() {
         ReferenceArrayList<ImprovedItemModelBuilderBase.SideFace> output = new ReferenceArrayList();
         buildMergedFaces(output, this.up, SideDirection.UP);
         buildMergedFaces(output, this.down, SideDirection.DOWN);
         buildMergedFaces(output, this.left, SideDirection.LEFT);
         buildMergedFaces(output, this.right, SideDirection.RIGHT);
         return output;
      }

      private static void tryInsertFace(
         Int2ObjectMap<BitSet> storage, SideDirection faceFacing, SpriteContents sprite, int frame, int pixelX, int pixelY, int width, int height
      ) {
         boolean neighborTransparent = ItemModelGenerator.isTransparent(
            sprite, frame, pixelX - faceFacing.getDirection().getStepX(), pixelY - faceFacing.getDirection().getStepY(), width, height
         );
         if (neighborTransparent) {
            int anchor = faceFacing.isHorizontal() ? pixelY : pixelX;
            int offset = faceFacing.isHorizontal() ? pixelX : pixelY;
            ((BitSet)storage.computeIfAbsent(anchor, var0x -> new BitSet())).set(offset);
         }
      }

      private static void buildMergedFaces(
         Collection<ImprovedItemModelBuilderBase.SideFace> faceOutput, Int2ObjectMap<BitSet> storage, SideDirection faceFacing
      ) {
         IntIterator var3 = storage.keySet().iterator();

         while (var3.hasNext()) {
            int anchor = (Integer)var3.next();
            BitSet faces = (BitSet)storage.get(anchor);
            int accum = 0;

            for (int index = faces.nextSetBit(0); index < faces.length() + 1; index++) {
               if (faces.get(index)) {
                  accum++;
               } else {
                  if (accum > 0) {
                     faceOutput.add(new ImprovedItemModelBuilderBase.SideFace(faceFacing, index - accum, index - 1, anchor));
                  }

                  accum = 0;
               }
            }
         }
      }
   }

   public record SideFace(SideDirection facing, int min, int max, int anchor) {
   }
}
