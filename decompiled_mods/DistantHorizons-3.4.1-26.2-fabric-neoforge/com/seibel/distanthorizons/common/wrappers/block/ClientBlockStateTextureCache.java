package com.seibel.distanthorizons.common.wrappers.block;

import com.seibel.distanthorizons.api.enums.rendering.EDhApiDirection;
import com.seibel.distanthorizons.api.interfaces.block.IDhApiBlockStateWrapper;
import com.seibel.distanthorizons.api.methods.events.abstractEvents.DhApiBlockModelOverrideEvent;
import com.seibel.distanthorizons.api.methods.events.abstractEvents.DhApiBlockTextureOverrideEvent;
import com.seibel.distanthorizons.api.objects.render.DhApiModelQuad;
import com.seibel.distanthorizons.core.dataObjects.render.textures.BlockFaceTexture;
import com.seibel.distanthorizons.core.dataObjects.render.textures.BlockRenderRegistry;
import com.seibel.distanthorizons.core.dataObjects.render.textures.DhBlockModelQuad;
import com.seibel.distanthorizons.core.enums.EDhDirection;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.coreapi.DependencyInjection.ApiEventInjector;
import com.seibel.distanthorizons.coreapi.util.ColorUtil;
import com.seibel.distanthorizons.coreapi.util.MathUtil;
import com.seibel.distanthorizons.coreapi.util.TextureUtil;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3fc;

public class ClientBlockStateTextureCache {
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();
   private static final Minecraft MC = Minecraft.getInstance();
   public static final int TEXTURE_WIDTH_AND_HEIGHT = TextureUtil.TEXTURE_WIDTH_AND_HEIGHT;
   private static final EDhDirection[] FACE_DIRECTIONS = new EDhDirection[]{
      EDhDirection.DOWN, EDhDirection.UP, EDhDirection.NORTH, EDhDirection.SOUTH, EDhDirection.WEST, EDhDirection.EAST
   };
   private static final float[] QUAD_TILE_U_BY_VERTEX = new float[]{0.0F, 0.0F, 1.0F, 1.0F};
   private static final float[] QUAD_TILE_V_BY_VERTEX = new float[]{0.0F, 1.0F, 1.0F, 0.0F};
   private static final ReentrantLock BAKE_LOCK = new ReentrantLock();
   private static final ConcurrentHashMap<BlockStateWrapper, BlockFaceTexture[]> TEXTURES_BY_BLOCK_WRAPPER = new ConcurrentHashMap<>();
   private static final ConcurrentHashMap<BlockStateWrapper, DhBlockModelQuad[]> MODELS_BY_BLOCK_WRAPPER = new ConcurrentHashMap<>();
   private static final boolean WRITE_TEXTURES_TO_FILE_FOR_DEBUGGING = false;
   private static final String TEST_TEXTURE_OUTPUT_FOLDER_PATH = "C:/Users/James_Seibel/Desktop/tex_output/";
   private static final ThreadLocal<DhApiBlockTextureOverrideEvent.EventParam> TEXTURE_OVERRIDE_EVENT_PARAM_THREAD_LOCAL = ThreadLocal.withInitial(
      DhApiBlockTextureOverrideEvent.EventParam::new
   );

   public static BlockFaceTexture getFaceTexture(BlockStateWrapper blockStateWrapper, EDhDirection direction) {
      BlockFaceTexture[] faceTextures = TEXTURES_BY_BLOCK_WRAPPER.computeIfAbsent(blockStateWrapper, ClientBlockStateTextureCache::computeFaceTextures);
      return faceTextures[direction.faceIndex];
   }

   public static DhBlockModelQuad[] getModel(BlockStateWrapper blockStateWrapper) {
      return MODELS_BY_BLOCK_WRAPPER.computeIfAbsent(blockStateWrapper, ClientBlockStateTextureCache::bakeModel);
   }

   public static boolean isFaceTinted(BlockStateWrapper blockStateWrapper, EDhDirection direction) {
      if (blockStateWrapper.isLiquid()) {
         return true;
      }

      try {
         List<BakedQuad> quads = QuadWrapper.getQuadsForDirection(blockStateWrapper.blockState, direction);
         if (quads == null || quads.isEmpty()) {
            quads = QuadWrapper.getUnculledQuads(blockStateWrapper.blockState);
         }

         if (quads != null) {
            for (BakedQuad quad : quads) {
               if (isQuadTinted(quad)) {
                  return true;
               }
            }
         }
      } catch (Exception var5) {
      }

      return false;
   }

   public static void clearCache() {
      TEXTURES_BY_BLOCK_WRAPPER.clear();
      MODELS_BY_BLOCK_WRAPPER.clear();
   }

   private static void addModelQuads(
      BlockStateWrapper blockStateWrapper,
      @Nullable EDhDirection cullDirection,
      ArrayList<DhBlockModelQuad> modelQuads,
      HashMap<TextureAtlasSprite, BlockFaceTexture> textureBySprite
   ) throws Exception {
      Set<BakedQuad> quadsWithoutAmbientOcclusion = new HashSet<>();
      List<BakedQuad> bakedQuads = QuadWrapper.getQuadsForDirection(blockStateWrapper.blockState, cullDirection, quadsWithoutAmbientOcclusion);
      if (bakedQuads != null) {
         for (BakedQuad bakedQuad : bakedQuads) {
            addModelQuad(decodeQuad(bakedQuad, null), cullDirection, !quadsWithoutAmbientOcclusion.contains(bakedQuad), modelQuads, textureBySprite);
         }
      }
   }

   private static void addModelQuad(
      ClientBlockStateTextureCache.QuadGeometry geometry,
      @Nullable EDhDirection cullDirection,
      boolean ambientOcclusion,
      ArrayList<DhBlockModelQuad> modelQuads,
      HashMap<TextureAtlasSprite, BlockFaceTexture> textureBySprite
   ) {
      float[] uByVertex = geometry.spriteUByVertex;
      float[] vByVertex = geometry.spriteVByVertex;
      BlockFaceTexture texture;
      if (needsOwnTile(geometry)) {
         texture = bakeQuadTexture(geometry);
         uByVertex = QUAD_TILE_U_BY_VERTEX;
         vByVertex = QUAD_TILE_V_BY_VERTEX;
      } else {
         texture = textureBySprite.computeIfAbsent(geometry.sprite, ClientBlockStateTextureCache::bakeSpriteTexture);
      }

      if (BlockRenderRegistry.calculateAverageVisibleColor(texture) != ColorUtil.INVISIBLE) {
         modelQuads.add(
            new DhBlockModelQuad(
               geometry.xByVertex,
               geometry.yByVertex,
               geometry.zByVertex,
               uByVertex,
               vByVertex,
               texture,
               cullDirection,
               geometry.tinted,
               geometry.shadeDirectionOverride,
               ambientOcclusion
            )
         );
      }
   }

   private static boolean needsOwnTile(ClientBlockStateTextureCache.QuadGeometry geometry) {
      return geometry.sprite != null
         && (
            TextureAtlasSpriteWrapper.getWidth(geometry.sprite) > TEXTURE_WIDTH_AND_HEIGHT
               || TextureAtlasSpriteWrapper.getHeight(geometry.sprite) > TEXTURE_WIDTH_AND_HEIGHT
         );
   }

   private static BlockFaceTexture bakeQuadTexture(ClientBlockStateTextureCache.QuadGeometry geometry) {
      int spriteWidth = TextureAtlasSpriteWrapper.getWidth(geometry.sprite);
      int spriteHeight = TextureAtlasSpriteWrapper.getHeight(geometry.sprite);
      int[] pixels = new int[TEXTURE_WIDTH_AND_HEIGHT * TEXTURE_WIDTH_AND_HEIGHT];

      for (int pixelX = 0; pixelX < TEXTURE_WIDTH_AND_HEIGHT; pixelX++) {
         for (int pixelY = 0; pixelY < TEXTURE_WIDTH_AND_HEIGHT; pixelY++) {
            float quadU = (pixelX + 0.5F) / TEXTURE_WIDTH_AND_HEIGHT;
            float quadV = (pixelY + 0.5F) / TEXTURE_WIDTH_AND_HEIGHT;
            float[] cornerWeights = new float[]{(1.0F - quadU) * (1.0F - quadV), (1.0F - quadU) * quadV, quadU * quadV, quadU * (1.0F - quadV)};
            float spriteU = 0.0F;
            float spriteV = 0.0F;

            for (int i = 0; i < 4; i++) {
               spriteU += cornerWeights[i] * geometry.spriteUByVertex[i];
               spriteV += cornerWeights[i] * geometry.spriteVByVertex[i];
            }

            int texelX = MathUtil.clamp(0, (int)(spriteU * spriteWidth), spriteWidth - 1);
            int texelY = MathUtil.clamp(0, (int)(spriteV * spriteHeight), spriteHeight - 1);
            pixels[TextureUtil.getPixelIndex(pixelX, pixelY)] = TextureAtlasSpriteWrapper.getPixelARGB(geometry.sprite, 0, texelX, texelY);
         }
      }

      return BlockFaceTexture.createTexture(TEXTURE_WIDTH_AND_HEIGHT, TEXTURE_WIDTH_AND_HEIGHT, pixels);
   }

   private static DhBlockModelQuad[] bakeModel(BlockStateWrapper blockStateWrapper) {
      if (!BlockStateWrapper.isAir(blockStateWrapper.blockState) && (!blockStateWrapper.isLiquid() || blockStateWrapper.isWaterlogged())) {
         DhApiBlockModelOverrideEvent.EventParam eventParam = null;
         if (blockStateWrapper.allowApiModelOverride()) {
            eventParam = new DhApiBlockModelOverrideEvent.EventParam(blockStateWrapper);
            ApiEventInjector.INSTANCE.fireAllEvents(DhApiBlockModelOverrideEvent.class, eventParam);
         }

         ArrayList<DhBlockModelQuad> modelQuads = new ArrayList<>();
         HashMap<TextureAtlasSprite, BlockFaceTexture> textureBySprite = new HashMap<>();

         try {
            BAKE_LOCK.lock();
            ArrayList<BlockStateWrapper> modelBlocks = new ArrayList<>();
            if (eventParam == null || eventParam.getKeepBlockModel()) {
               modelBlocks.add(blockStateWrapper);
            }

            if (eventParam != null) {
               for (IDhApiBlockStateWrapper copiedBlock : eventParam.getCopiedBlocks()) {
                  if (!(copiedBlock instanceof BlockStateWrapper)) {
                     throw new ClassCastException(
                        "Invalid ["
                           + IDhApiBlockStateWrapper.class.getSimpleName()
                           + "] value given. Block State wrapper object must be one given by the DH API (it can't be a custom implementation), specifically of type ["
                           + BlockStateWrapper.class.getName()
                           + "]."
                     );
                  }

                  modelBlocks.add((BlockStateWrapper)copiedBlock);
               }
            }

            for (BlockStateWrapper modelBlock : modelBlocks) {
               addModelQuads(modelBlock, null, modelQuads, textureBySprite);

               for (EDhDirection direction : FACE_DIRECTIONS) {
                  addModelQuads(modelBlock, direction, modelQuads, textureBySprite);
               }
            }

            if (eventParam != null) {
               for (DhApiModelQuad apiQuad : eventParam.getAddedQuads()) {
                  EDhDirection cullDirection = apiQuad.cullDirection != null ? EDhDirection.fromApiVersion(apiQuad.cullDirection) : null;
                  BlockFaceTexture texture = BlockFaceTexture.createTexture(TEXTURE_WIDTH_AND_HEIGHT, TEXTURE_WIDTH_AND_HEIGHT, apiQuad.argbPixels);
                  modelQuads.add(
                     new DhBlockModelQuad(
                        apiQuad.xByCorner,
                        apiQuad.yByCorner,
                        apiQuad.zByCorner,
                        apiQuad.uByCorner,
                        apiQuad.vByCorner,
                        texture,
                        cullDirection,
                        false,
                        null,
                        true
                     )
                  );
               }
            }
         } catch (Exception bakeError) {
            LOGGER.warn(
               "Failed to read the model for block ["
                  + blockStateWrapper.getSerialString()
                  + "], error: ["
                  + bakeError.getMessage()
                  + "], block will render as a box.",
               bakeError
            );
            modelQuads.clear();
         } finally {
            BAKE_LOCK.unlock();
         }

         return modelQuads.toArray(new DhBlockModelQuad[0]);
      } else {
         return new DhBlockModelQuad[0];
      }
   }

   private static BlockFaceTexture[] computeFaceTextures(BlockStateWrapper blockStateWrapper) {
      BlockFaceTexture[] blockFaceTextures = bakeAllFaceTextures(blockStateWrapper);
      if (blockStateWrapper.allowApiTextureOverride()) {
         DhApiBlockTextureOverrideEvent.EventParam eventParam = TEXTURE_OVERRIDE_EVENT_PARAM_THREAD_LOCAL.get();

         for (int faceIndex = 0; faceIndex < FACE_DIRECTIONS.length; faceIndex++) {
            BlockFaceTexture blockFaceTexture = blockFaceTextures[faceIndex];
            EDhDirection faceDirection = FACE_DIRECTIONS[faceIndex];
            eventParam.update(blockStateWrapper, faceDirection.getApiVersion(), blockFaceTexture.argbPixels, ClientBlockStateTextureCache::ApiTextureRegenFunc);
            ApiEventInjector.INSTANCE.fireAllEvents(DhApiBlockTextureOverrideEvent.class, eventParam);
            blockFaceTexture.updateFromApiEvent(eventParam);
         }
      }

      return blockFaceTextures;
   }

   public static void ApiTextureRegenFunc(
      DhApiBlockTextureOverrideEvent.EventParam newEventParam, IDhApiBlockStateWrapper newApiBlockState, EDhApiDirection newApiDirection
   ) {
      if (!(newApiBlockState instanceof BlockStateWrapper newBlockState)) {
         throw new ClassCastException(
            "Invalid ["
               + IDhApiBlockStateWrapper.class.getSimpleName()
               + "] value given. Block State wrapper object must be one given by the DH API (it can't be a custom implementation), specifically of type ["
               + BlockStateWrapper.class.getName()
               + "]."
         );
      } else {
         BlockFaceTexture newFaceTexture = bakeFaceTexture(newBlockState, EDhDirection.fromApiVersion(newApiDirection));

         for (int u = 0; u < TextureUtil.TEXTURE_WIDTH_AND_HEIGHT; u++) {
            for (int v = 0; v < TextureUtil.TEXTURE_WIDTH_AND_HEIGHT; v++) {
               int newColor = newFaceTexture.argbPixels[TextureUtil.getPixelIndex(u, v)];
               int a = ColorUtil.getAlpha(newColor);
               int r = ColorUtil.getRed(newColor);
               int g = ColorUtil.getGreen(newColor);
               int b = ColorUtil.getBlue(newColor);
               newEventParam.setColor(u, v, a, r, g, b);
            }
         }
      }
   }

   private static BlockFaceTexture[] bakeAllFaceTextures(BlockStateWrapper blockStateWrapper) {
      BlockFaceTexture[] faceTextures = new BlockFaceTexture[FACE_DIRECTIONS.length];
      if (!blockStateWrapper.renderTexture()) {
         for (int faceIndex = 0; faceIndex < faceTextures.length; faceIndex++) {
            faceTextures[faceIndex] = BlockFaceTexture.createSolidColor(ColorUtil.INVISIBLE);
         }

         return faceTextures;
      } else {
         try {
            BAKE_LOCK.lock();
            if (BlockStateWrapper.isAir(blockStateWrapper.blockState)) {
               BlockFaceTexture invisibleTexture = BlockFaceTexture.createSolidColor(ColorUtil.INVISIBLE);
               Arrays.fill(faceTextures, invisibleTexture);
               return faceTextures;
            }

            if (blockStateWrapper.isLiquid()) {
               BlockFaceTexture liquidTexture = bakeSpriteTexture(getParticleSprite(blockStateWrapper));
               Arrays.fill(faceTextures, liquidTexture);
               return faceTextures;
            }

            for (int faceIndex = 0; faceIndex < FACE_DIRECTIONS.length; faceIndex++) {
               faceTextures[faceIndex] = bakeFaceTexture(blockStateWrapper, FACE_DIRECTIONS[faceIndex]);
            }
         } catch (Exception bakeError) {
            LOGGER.warn(
               "Failed to bake face textures for block ["
                  + blockStateWrapper.getSerialString()
                  + "], error: ["
                  + bakeError.getMessage()
                  + "], block will render as hot pink.",
               bakeError
            );
         } finally {
            BAKE_LOCK.unlock();
         }

         for (int faceIndex = 0; faceIndex < faceTextures.length; faceIndex++) {
            if (faceTextures[faceIndex] == null) {
               faceTextures[faceIndex] = BlockFaceTexture.createErrorGridTexture();
            }
         }

         return faceTextures;
      }
   }

   private static BlockFaceTexture bakeFaceTexture(BlockStateWrapper blockStateWrapper, EDhDirection dhDirection) {
      ArrayList<BakedQuad> rasterQuadList = new ArrayList<>();

      try {
         EDhDirection quadDirection = dhDirection;
         List<BakedQuad> bakedQuads;
         if (blockStateWrapper.useBottomTextureForSides() && dhDirection != EDhDirection.UP && dhDirection != EDhDirection.DOWN) {
            bakedQuads = QuadWrapper.getQuadsForDirection(blockStateWrapper.blockState, EDhDirection.DOWN);
            quadDirection = EDhDirection.DOWN;
         } else if (dhDirection != EDhDirection.UP) {
            bakedQuads = QuadWrapper.getQuadsForDirection(blockStateWrapper.blockState, dhDirection);
         } else {
            bakedQuads = QuadWrapper.getUnculledQuads(blockStateWrapper.blockState);
            if (bakedQuads == null || bakedQuads.isEmpty()) {
               bakedQuads = QuadWrapper.getQuadsForDirection(blockStateWrapper.blockState, dhDirection);
            }
         }

         if (!blockStateWrapper.alwaysRasterizeTexture() && bakedQuads != null && !bakedQuads.isEmpty()) {
            BakedQuad faceQuad = pickFaceQuad(bakedQuads);
            int[] pixels = new int[TEXTURE_WIDTH_AND_HEIGHT * TEXTURE_WIDTH_AND_HEIGHT];
            if (rasterizeQuad(decodeQuad(faceQuad, quadDirection), pixels)) {
               return BlockFaceTexture.createTexture(TEXTURE_WIDTH_AND_HEIGHT, TEXTURE_WIDTH_AND_HEIGHT, pixels);
            }

            return bakeSpriteTexture(getQuadSprite(faceQuad));
         }

         List<BakedQuad> unculledQuads = QuadWrapper.getUnculledQuads(blockStateWrapper.blockState);
         if (unculledQuads != null) {
            rasterQuadList.addAll(unculledQuads);
         }
      } catch (Exception var7) {
      }

      if (rasterQuadList.isEmpty()) {
         TextureAtlasSprite particleSprite = getParticleSprite(blockStateWrapper);
         return bakeSpriteTexture(particleSprite);
      } else {
         return createTextureByRasterizingQuads(blockStateWrapper, dhDirection, rasterQuadList);
      }
   }

   private static BlockFaceTexture createTextureByRasterizingQuads(BlockStateWrapper blockStateWrapper, EDhDirection dhDirection, ArrayList<BakedQuad> quadList) {
      ArrayList<ClientBlockStateTextureCache.QuadGeometry> geometryList = new ArrayList<>(quadList.size());
      boolean anyQuadTinted = false;
      boolean anyQuadUntinted = false;

      for (int quadIndex = 0; quadIndex < quadList.size(); quadIndex++) {
         ClientBlockStateTextureCache.QuadGeometry quadGeometry = decodeQuad(quadList.get(quadIndex), dhDirection);
         geometryList.add(quadGeometry);
         anyQuadTinted |= quadGeometry.tinted;
         anyQuadUntinted |= !quadGeometry.tinted;
      }

      boolean skipTintedQuads = anyQuadTinted && anyQuadUntinted;
      if (anyQuadTinted && !anyQuadUntinted) {
         boolean textureTinted = true;
      } else {
         boolean textureTinted = false;
      }

      geometryList.sort(Comparator.comparingDouble(ClientBlockStateTextureCache.QuadGeometry::getAverageDepth));
      int[] pixels = new int[TEXTURE_WIDTH_AND_HEIGHT * TEXTURE_WIDTH_AND_HEIGHT];
      boolean anyPixelDrawn = false;

      for (int geometryIndex = 0; geometryIndex < geometryList.size(); geometryIndex++) {
         ClientBlockStateTextureCache.QuadGeometry geometry = geometryList.get(geometryIndex);
         if (!skipTintedQuads || !geometry.tinted) {
            anyPixelDrawn |= rasterizeQuad(geometry, pixels);
         }
      }

      return !anyPixelDrawn
         ? bakeSpriteTexture(getParticleSprite(blockStateWrapper))
         : BlockFaceTexture.createTexture(TEXTURE_WIDTH_AND_HEIGHT, TEXTURE_WIDTH_AND_HEIGHT, pixels);
   }

   private static BlockFaceTexture bakeSpriteTexture(@Nullable TextureAtlasSprite sprite) {
      if (sprite == null) {
         return BlockFaceTexture.createErrorGridTexture();
      }

      int spriteWidth = TextureAtlasSpriteWrapper.getWidth(sprite);
      int spriteHeight = TextureAtlasSpriteWrapper.getHeight(sprite);
      if (spriteWidth > 0 && spriteHeight > 0) {
         int[] pixels = new int[TEXTURE_WIDTH_AND_HEIGHT * TEXTURE_WIDTH_AND_HEIGHT];

         for (int u = 0; u < TEXTURE_WIDTH_AND_HEIGHT; u++) {
            for (int v = 0; v < TEXTURE_WIDTH_AND_HEIGHT; v++) {
               int texelX = u * spriteWidth / TEXTURE_WIDTH_AND_HEIGHT;
               int texelY = v * spriteHeight / TEXTURE_WIDTH_AND_HEIGHT;
               pixels[TextureUtil.getPixelIndex(u, v)] = TextureAtlasSpriteWrapper.getPixelARGB(sprite, 0, texelX, texelY);
            }
         }

         return BlockFaceTexture.createTexture(TEXTURE_WIDTH_AND_HEIGHT, TEXTURE_WIDTH_AND_HEIGHT, pixels);
      } else {
         return BlockFaceTexture.createErrorGridTexture();
      }
   }

   private static boolean rasterizeQuad(ClientBlockStateTextureCache.QuadGeometry geometry, int[] pixels) {
      boolean anyPixelDrawn = rasterizeTriangle(geometry, 0, 1, 2, pixels);
      return anyPixelDrawn | rasterizeTriangle(geometry, 0, 2, 3, pixels);
   }

   private static boolean rasterizeTriangle(
      ClientBlockStateTextureCache.QuadGeometry geometry, int vertexIndexA, int vertexIndexB, int vertexIndexC, int[] pixels
   ) {
      float faceAU = geometry.faceUByVertex[vertexIndexA];
      float faceAV = geometry.faceVByVertex[vertexIndexA];
      float faceBU = geometry.faceUByVertex[vertexIndexB];
      float faceBV = geometry.faceVByVertex[vertexIndexB];
      float faceCU = geometry.faceUByVertex[vertexIndexC];
      float faceCV = geometry.faceVByVertex[vertexIndexC];
      float area = (faceBU - faceAU) * (faceCV - faceAV) - (faceBV - faceAV) * (faceCU - faceAU);
      if (Math.abs(area) < 1.0E-6F) {
         return false;
      }

      int spriteWidth = TextureAtlasSpriteWrapper.getWidth(geometry.sprite);
      int spriteHeight = TextureAtlasSpriteWrapper.getHeight(geometry.sprite);
      if (spriteWidth > 0 && spriteHeight > 0) {
         int minPixelU = Math.max((int)Math.floor(Math.min(faceAU, Math.min(faceBU, faceCU)) * TEXTURE_WIDTH_AND_HEIGHT), 0);
         int maxPixelU = Math.min((int)Math.ceil(Math.max(faceAU, Math.max(faceBU, faceCU)) * TEXTURE_WIDTH_AND_HEIGHT), TEXTURE_WIDTH_AND_HEIGHT - 1);
         int minPixelV = Math.max((int)Math.floor(Math.min(faceAV, Math.min(faceBV, faceCV)) * TEXTURE_WIDTH_AND_HEIGHT), 0);
         int maxPixelV = Math.min((int)Math.ceil(Math.max(faceAV, Math.max(faceBV, faceCV)) * TEXTURE_WIDTH_AND_HEIGHT), TEXTURE_WIDTH_AND_HEIGHT - 1);
         boolean anyPixelDrawn = false;

         for (int pixelV = minPixelV; pixelV <= maxPixelV; pixelV++) {
            for (int pixelU = minPixelU; pixelU <= maxPixelU; pixelU++) {
               float sampleU = (pixelU + 0.5F) / TEXTURE_WIDTH_AND_HEIGHT;
               float sampleV = (pixelV + 0.5F) / TEXTURE_WIDTH_AND_HEIGHT;
               float weightB = ((sampleU - faceAU) * (faceCV - faceAV) - (sampleV - faceAV) * (faceCU - faceAU)) / area;
               float weightC = ((faceBU - faceAU) * (sampleV - faceAV) - (faceBV - faceAV) * (sampleU - faceAU)) / area;
               float weightA = 1.0F - weightB - weightC;
               if (!(weightA < 0.0F) && !(weightB < 0.0F) && !(weightC < 0.0F)) {
                  float spriteU = weightA * geometry.spriteUByVertex[vertexIndexA]
                     + weightB * geometry.spriteUByVertex[vertexIndexB]
                     + weightC * geometry.spriteUByVertex[vertexIndexC];
                  float spriteV = weightA * geometry.spriteVByVertex[vertexIndexA]
                     + weightB * geometry.spriteVByVertex[vertexIndexB]
                     + weightC * geometry.spriteVByVertex[vertexIndexC];
                  int texelX = MathUtil.clamp(0, (int)(spriteU * spriteWidth), spriteWidth - 1);
                  int texelY = MathUtil.clamp(0, (int)(spriteV * spriteHeight), spriteHeight - 1);
                  int argbSourceColor = TextureAtlasSpriteWrapper.getPixelARGB(geometry.sprite, 0, texelX, texelY);
                  if (ColorUtil.getAlpha(argbSourceColor) != 0) {
                     int pixelIndex = pixelV * TEXTURE_WIDTH_AND_HEIGHT + pixelU;
                     pixels[pixelIndex] = blendSourceOver(argbSourceColor, pixels[pixelIndex]);
                     anyPixelDrawn = true;
                  }
               }
            }
         }

         return anyPixelDrawn;
      } else {
         return false;
      }
   }

   private static int blendSourceOver(int sourceArgb, int destArgb) {
      int sourceAlpha = ColorUtil.getAlpha(sourceArgb);
      if (sourceAlpha == 255) {
         return sourceArgb;
      }

      int destAlpha = ColorUtil.getAlpha(destArgb);
      int inverseSourceAlpha = 255 - sourceAlpha;
      int outAlpha = sourceAlpha + destAlpha * inverseSourceAlpha / 255;
      if (outAlpha == 0) {
         return ColorUtil.INVISIBLE;
      }

      int outRed = (ColorUtil.getRed(sourceArgb) * sourceAlpha + ColorUtil.getRed(destArgb) * destAlpha * inverseSourceAlpha / 255) / outAlpha;
      int outGreen = (ColorUtil.getGreen(sourceArgb) * sourceAlpha + ColorUtil.getGreen(destArgb) * destAlpha * inverseSourceAlpha / 255) / outAlpha;
      int outBlue = (ColorUtil.getBlue(sourceArgb) * sourceAlpha + ColorUtil.getBlue(destArgb) * destAlpha * inverseSourceAlpha / 255) / outAlpha;
      return ColorUtil.argbToInt(outAlpha, outRed, outGreen, outBlue);
   }

   private static ClientBlockStateTextureCache.QuadGeometry decodeQuad(BakedQuad quad, @Nullable EDhDirection dhDirection) {
      ClientBlockStateTextureCache.QuadGeometry geometry = new ClientBlockStateTextureCache.QuadGeometry();
      geometry.sprite = getQuadSprite(quad);
      geometry.tinted = isQuadTinted(quad);
      geometry.shadeDirectionOverride = getQuadShadeDirectionOverride(quad);

      for (int vertexIndex = 0; vertexIndex < 4; vertexIndex++) {
         Vector3fc position = quad.position(vertexIndex);
         float x = position.x();
         float y = position.y();
         float z = position.z();
         long packedUv = quad.packedUV(vertexIndex);
         float u = UVPair.unpackU(packedUv);
         float v = UVPair.unpackV(packedUv);
         float minU = TextureAtlasSpriteWrapper.getMinU(geometry.sprite);
         float maxU = TextureAtlasSpriteWrapper.getMaxU(geometry.sprite);
         float minV = TextureAtlasSpriteWrapper.getMinV(geometry.sprite);
         float maxV = TextureAtlasSpriteWrapper.getMaxV(geometry.sprite);
         geometry.spriteUByVertex[vertexIndex] = maxU != minU ? (u - minU) / (maxU - minU) : 0.0F;
         geometry.spriteVByVertex[vertexIndex] = maxV != minV ? (v - minV) / (maxV - minV) : 0.0F;
         if (dhDirection != null) {
            projectOntoQuadFace(dhDirection, x, y, z, geometry, vertexIndex);
         } else {
            geometry.xByVertex[vertexIndex] = x;
            geometry.yByVertex[vertexIndex] = y;
            geometry.zByVertex[vertexIndex] = z;
         }
      }

      return geometry;
   }

   private static void projectOntoQuadFace(
      EDhDirection dhDirection, float x, float y, float z, ClientBlockStateTextureCache.QuadGeometry geometry, int vertexIndex
   ) {
      float faceU;
      float faceV;
      float depth;
      switch (dhDirection) {
         case UP:
            faceU = x;
            faceV = z;
            depth = y;
            break;
         case DOWN:
            faceU = x;
            faceV = 1.0F - z;
            depth = 1.0F - y;
            break;
         case NORTH:
            faceU = 1.0F - x;
            faceV = 1.0F - y;
            depth = 1.0F - z;
            break;
         case SOUTH:
            faceU = x;
            faceV = 1.0F - y;
            depth = z;
            break;
         case WEST:
            faceU = z;
            faceV = 1.0F - y;
            depth = 1.0F - x;
            break;
         case EAST:
            faceU = 1.0F - z;
            faceV = 1.0F - y;
            depth = x;
            break;
         default:
            throw new IllegalArgumentException("No face projection for direction [" + dhDirection + "].");
      }

      geometry.faceUByVertex[vertexIndex] = faceU;
      geometry.faceVByVertex[vertexIndex] = faceV;
      geometry.depthByVertex[vertexIndex] = depth;
   }

   @Nullable
   private static TextureAtlasSprite getParticleSprite(BlockStateWrapper blockStateWrapper) {
      if (blockStateWrapper.blockState == null) {
         return null;
      }

      try {
         return MC.getModelManager().getBlockStateModelSet().get(blockStateWrapper.blockState).particleMaterial().sprite();
      } catch (Exception e) {
         LOGGER.warn("Failed to get particle sprite for block [" + blockStateWrapper.getSerialString() + "], error: [" + e.getMessage() + "].", e);
         return null;
      }
   }

   private static BakedQuad pickFaceQuad(List<BakedQuad> quadList) {
      for (int i = 0; i < quadList.size(); i++) {
         if (!isQuadTinted(quadList.get(i))) {
            return quadList.get(i);
         }
      }

      return quadList.get(0);
   }

   static TextureAtlasSprite getQuadSprite(BakedQuad quad) {
      return quad.materialInfo().sprite();
   }

   static boolean isQuadTinted(BakedQuad quad) {
      return quad.materialInfo().isTinted();
   }

   @Nullable
   static EDhDirection getQuadShadeDirectionOverride(BakedQuad quad) {
      return quad.materialInfo().shade() ? null : EDhDirection.UP;
   }

   private static void writeTopAndNorthTexturesToFile(BlockStateWrapper blockStateWrapper, BlockFaceTexture[] blockFaceTextures) {
      for (int i = 0; i < blockFaceTextures.length; i++) {
         EDhDirection dir = FACE_DIRECTIONS[i];
         if (dir == EDhDirection.UP || dir == EDhDirection.NORTH) {
            BlockFaceTexture faceTexture = blockFaceTextures[dir.faceIndex];
            String blockSerial = blockStateWrapper.getSerialString().replace(":", "-").replace("{", "[").replace("}", "]");
            String filePath = "C:/Users/James_Seibel/Desktop/tex_output/" + blockSerial + "_" + dir + ".png";

            try {
               writeArgbPixelsToPng(faceTexture, filePath);
            } catch (Exception e) {
               LOGGER.error("failed to save file [" + filePath + "], error: [" + e.getMessage() + "]");
            }
         }
      }
   }

   public static void writeArgbPixelsToPng(BlockFaceTexture faceTexture, String outputPath) throws IOException {
      int scale = 8;
      BufferedImage image = new BufferedImage(faceTexture.width * scale, faceTexture.height * scale, 2);

      for (int u = 0; u < faceTexture.width; u++) {
         for (int v = 0; v < faceTexture.height; v++) {
            int argb = faceTexture.argbPixels[v * faceTexture.width + u];

            for (int uScale = 0; uScale < scale; uScale++) {
               for (int vScale = 0; vScale < scale; vScale++) {
                  image.setRGB(u * scale + uScale, v * scale + vScale, argb);
               }
            }
         }
      }

      File outputFile = new File(outputPath);
      outputFile.mkdirs();
      if (!ImageIO.write(image, "png", outputFile)) {
         throw new IOException("No PNG writer found, javax.imageio may not be available.");
      }
   }

   private static class QuadGeometry {
      public final float[] faceUByVertex = new float[4];
      public final float[] faceVByVertex = new float[4];
      public final float[] depthByVertex = new float[4];
      public final float[] spriteUByVertex = new float[4];
      public final float[] spriteVByVertex = new float[4];
      public final float[] xByVertex = new float[4];
      public final float[] yByVertex = new float[4];
      public final float[] zByVertex = new float[4];
      public TextureAtlasSprite sprite;
      public boolean tinted;
      @Nullable
      public EDhDirection shadeDirectionOverride;

      public double getAverageDepth() {
         return (this.depthByVertex[0] + this.depthByVertex[1] + this.depthByVertex[2] + this.depthByVertex[3]) / 4.0;
      }
   }
}
