package net.caffeinemc.mods.sodium.client.render.texture;

import java.util.Map;
import net.caffeinemc.mods.sodium.client.model.quad.ModelQuadView;
import net.caffeinemc.mods.sodium.client.render.model.SodiumQuadAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SodiumSpriteFinderImpl implements SodiumSpriteFinder {
   private static final Logger LOGGER = LoggerFactory.getLogger(SodiumSpriteFinderImpl.class);
   private final SodiumSpriteFinderImpl.Node root;
   private final TextureAtlasSprite missingSprite;
   private final SodiumQuadAtlas atlas;
   private int badSpriteCount = 0;

   public SodiumSpriteFinderImpl(Map<Identifier, TextureAtlasSprite> sprites, TextureAtlasSprite missingSprite, SodiumQuadAtlas atlas) {
      this.root = new SodiumSpriteFinderImpl.Node(0.5F, 0.5F, 0.25F);
      this.missingSprite = missingSprite;
      this.atlas = atlas;
      sprites.values().forEach(this.root::add);
   }

   @Override
   public TextureAtlasSprite find(ModelQuadView quad) {
      float u = 0.0F;
      float v = 0.0F;

      for (int i = 0; i < 4; i++) {
         u += quad.getTexU(i);
         v += quad.getTexV(i);
      }

      return this.find(u * 0.25F, v * 0.25F);
   }

   @Override
   public TextureAtlasSprite find(float u, float v) {
      return this.root.find(u, v);
   }

   @Override
   public SodiumQuadAtlas getAtlas() {
      return this.atlas;
   }

   private class Node {
      final float midU;
      final float midV;
      final float cellRadius;
      @Nullable Object lowLow = null;
      @Nullable Object lowHigh = null;
      @Nullable Object highLow = null;
      @Nullable Object highHigh = null;
      static final float EPS = 1.0E-5F;

      Node(float midU, float midV, float radius) {
         this.midU = midU;
         this.midV = midV;
         this.cellRadius = radius;
      }

      void add(TextureAtlasSprite sprite) {
         if (!(sprite.getU0() < -1.0E-5F) && !(sprite.getU1() > 1.00001F) && !(sprite.getV0() < -1.0E-5F) && !(sprite.getV1() > 1.00001F)) {
            boolean lowU = sprite.getU0() < this.midU - 1.0E-5F;
            boolean highU = sprite.getU1() > this.midU + 1.0E-5F;
            boolean lowV = sprite.getV0() < this.midV - 1.0E-5F;
            boolean highV = sprite.getV1() > this.midV + 1.0E-5F;
            if (lowU && lowV) {
               this.lowLow = this.addInner(sprite, this.lowLow, -1, -1);
            }

            if (lowU && highV) {
               this.lowHigh = this.addInner(sprite, this.lowHigh, -1, 1);
            }

            if (highU && lowV) {
               this.highLow = this.addInner(sprite, this.highLow, 1, -1);
            }

            if (highU && highV) {
               this.highHigh = this.addInner(sprite, this.highHigh, 1, 1);
            }
         } else {
            if (SodiumSpriteFinderImpl.this.badSpriteCount++ < 5) {
               String errorMessage = "SpriteFinderImpl: Skipping sprite {} with broken bounds [{}, {}]x[{}, {}]. Sprite bounds should be between 0 and 1.";
               SodiumSpriteFinderImpl.LOGGER
                  .error(errorMessage, new Object[]{sprite.contents().name(), sprite.getU0(), sprite.getU1(), sprite.getV0(), sprite.getV1()});
            }
         }
      }

      private Object addInner(TextureAtlasSprite sprite, @Nullable Object quadrant, int uStep, int vStep) {
         if (quadrant == null) {
            return sprite;
         } else if (quadrant instanceof SodiumSpriteFinderImpl.Node node) {
            node.add(sprite);
            return quadrant;
         } else {
            SodiumSpriteFinderImpl.Node n = SodiumSpriteFinderImpl.this.new Node(
               this.midU + this.cellRadius * uStep, this.midV + this.cellRadius * vStep, this.cellRadius * 0.5F
            );
            if (quadrant instanceof TextureAtlasSprite prevSprite) {
               n.add(prevSprite);
            }

            n.add(sprite);
            return n;
         }
      }

      private TextureAtlasSprite find(float u, float v) {
         if (u < this.midU) {
            return v < this.midV ? this.findInner(this.lowLow, u, v) : this.findInner(this.lowHigh, u, v);
         } else {
            return v < this.midV ? this.findInner(this.highLow, u, v) : this.findInner(this.highHigh, u, v);
         }
      }

      private TextureAtlasSprite findInner(@Nullable Object quadrant, float u, float v) {
         if (quadrant instanceof SodiumSpriteFinderImpl.Node node) {
            return node.find(u, v);
         } else {
            return quadrant instanceof TextureAtlasSprite sprite ? sprite : SodiumSpriteFinderImpl.this.missingSprite;
         }
      }
   }
}
