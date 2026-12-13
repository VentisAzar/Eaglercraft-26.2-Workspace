package com.noxcrew.noxesium.core.fabric.feature.sprite;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.collect.LinkedListMultimap;
import com.google.common.collect.Multimap;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import com.mojang.blaze3d.font.GlyphInfo;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GlyphSource;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.client.gui.font.PlainTextRenderable;
import net.minecraft.client.gui.font.SingleSpriteSource;
import net.minecraft.client.gui.font.TextRenderable.Styled;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.client.renderer.PlayerSkinRenderCache;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.PlayerSkinRenderCache.RenderInfo;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.contents.objects.ObjectInfo;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.entity.player.PlayerSkin.Patch;
import net.minecraft.world.item.component.ResolvableProfile;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4fc;

public class SkullSprite implements ObjectInfo {
   public static final LoadingCache<SkullSprite, GlyphSource> GLYPH_SOURCE_CACHE = CacheBuilder.newBuilder()
      .expireAfterAccess(PlayerSkinRenderCache.CACHE_DURATION)
      .build(new CacheLoader<SkullSprite, GlyphSource>() {
         public GlyphSource load(final SkullSprite sprite) {
            return new SingleSpriteSource(new BakedGlyph() {
               public GlyphInfo info() {
                  return GlyphInfo.simple(8.0F * sprite.getScale() + sprite.getAdvance() + 1.0F);
               }

               public Styled createGlyph(float x, float y, int color, int shadowColor, Style style, float f, float shadowOffset) {
                  return sprite.skin == null ? null : new SkullSprite.SpriteInstance(sprite, x, y, color, shadowColor, shadowOffset, style);
               }
            });
         }
      });
   public static final MapCodec<SkullSprite> MAP_CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            UUIDUtil.STRING_CODEC.optionalFieldOf("uuid").forGetter(skull -> Optional.ofNullable(skull.getUuid())),
            Codec.STRING.optionalFieldOf("texture").forGetter(skull -> Optional.ofNullable(skull.getTexture())),
            Codec.INT.optionalFieldOf("advance", 0).forGetter(SkullSprite::getAdvance),
            Codec.INT.optionalFieldOf("ascent", 0).forGetter(SkullSprite::getAscent),
            Codec.FLOAT.optionalFieldOf("scale", 1.0F).forGetter(SkullSprite::getScale),
            Codec.BOOL.optionalFieldOf("hat", true).forGetter(SkullSprite::hasHat)
         )
         .apply(instance, SkullSprite::new)
   );
   private static final String PROPERTY_TEXTURES = "textures";
   private static final String RANDOM_SIGNATURE = "Lcgr04dLPH0GHOPFdI2/JdFM3wpXEEt2PGh0uc8P7AcUb+PLOpyazC7VWhtT2H2TyKA5qK6Qeg04pJ3dnFWW+ToRnnVkLxhk1pv7tZEVIj98d1eRy6BxQ4A6eihplyquSAjrb1xMii9W5PM0HcwHiai5yo/1keey9Sq4Nk3bI3DWzJjNGEEACAhsCdezYTzwPsIa8xqnXPi0r2vVQe0nLkgDInDWslyp+UbzKxmMx5IK920iEZhrHhDkmj9yC1Sn7L7lPW0kz7iRlXsnpVJ36JSCma/i57dOWDJbEWpZTnH8TqsyHLPY+voFU+D1UzUkgvOWXL3YAJfajhBZsk0NhFyio9iRh8delBksYdd87q7eu9q35gwUMiooaMxkJupz9tuS1MKMtalYTWXak3pxROMIBiS6kp85fpSd1a18JN6WivvjdDGjC6azL8zf2/ie2GFhSeo+a2HkaXqcuuYcWUTo2CDmTsgCYiTC0GpHA0rClFfpLaVVCZU9TPG4ErUy1HOXhc9R5+CRd4qQG+1LGbfddxsnNpp5Vv8DGS6roQw7zW4DwL7AOQZuw5QrEc6cqqEp/7/gejRSiYj2CXHw4wlVfhPqG+7w7waLHfq/5ZTCVXNLW/kCOD18vVFsNIc6oZjNgtDuwRrUjMX8LIFL2ERKx76FPlzUV40GQ4ZjJeE=";
   @Nullable
   private final UUID uuid;
   @Nullable
   private final String texture;
   private final Supplier<RenderInfo> skin;
   private final int advance;
   private final int ascent;
   private final float scale;
   private final boolean hat;

   public SkullSprite(Optional<UUID> uuid, Optional<String> texture, int advance, int ascent, float scale, boolean hat) {
      ResolvableProfile profile = null;
      if (texture.isPresent()) {
         Multimap<String, Property> mutable = LinkedListMultimap.create();
         mutable.put(
            "textures",
            new Property(
               "textures",
               texture.get(),
               "Lcgr04dLPH0GHOPFdI2/JdFM3wpXEEt2PGh0uc8P7AcUb+PLOpyazC7VWhtT2H2TyKA5qK6Qeg04pJ3dnFWW+ToRnnVkLxhk1pv7tZEVIj98d1eRy6BxQ4A6eihplyquSAjrb1xMii9W5PM0HcwHiai5yo/1keey9Sq4Nk3bI3DWzJjNGEEACAhsCdezYTzwPsIa8xqnXPi0r2vVQe0nLkgDInDWslyp+UbzKxmMx5IK920iEZhrHhDkmj9yC1Sn7L7lPW0kz7iRlXsnpVJ36JSCma/i57dOWDJbEWpZTnH8TqsyHLPY+voFU+D1UzUkgvOWXL3YAJfajhBZsk0NhFyio9iRh8delBksYdd87q7eu9q35gwUMiooaMxkJupz9tuS1MKMtalYTWXak3pxROMIBiS6kp85fpSd1a18JN6WivvjdDGjC6azL8zf2/ie2GFhSeo+a2HkaXqcuuYcWUTo2CDmTsgCYiTC0GpHA0rClFfpLaVVCZU9TPG4ErUy1HOXhc9R5+CRd4qQG+1LGbfddxsnNpp5Vv8DGS6roQw7zW4DwL7AOQZuw5QrEc6cqqEp/7/gejRSiYj2CXHw4wlVfhPqG+7w7waLHfq/5ZTCVXNLW/kCOD18vVFsNIc6oZjNgtDuwRrUjMX8LIFL2ERKx76FPlzUV40GQ4ZjJeE="
            )
         );
         GameProfile gameProfile = new GameProfile(UUID.randomUUID(), "", new PropertyMap(mutable));
         profile = ResolvableProfile.createResolved(gameProfile);
      } else if (uuid.isPresent()) {
         profile = ResolvableProfile.createUnresolved(uuid.get());
      }

      PlayerSkinRenderCache cache = Minecraft.getInstance().playerSkinRenderCache();
      if (cache == null) {
         this.skin = null;
      } else if (profile != null) {
         this.skin = cache.createLookup(profile);
      } else {
         GameProfile gameProfile = new GameProfile(UUID.randomUUID(), "");
         PlayerSkin defaultSkin = DefaultPlayerSkin.getDefaultSkin();
         Objects.requireNonNull(cache);
         RenderInfo renderInfo = new RenderInfo(cache, gameProfile, defaultSkin, Patch.EMPTY);
         this.skin = () -> renderInfo;
      }

      this.uuid = uuid.orElse(null);
      this.texture = texture.orElse(null);
      this.advance = advance;
      this.ascent = ascent;
      this.scale = scale;
      this.hat = hat;
   }

   @Nullable
   public UUID getUuid() {
      return this.uuid;
   }

   @Nullable
   public String getTexture() {
      return this.texture;
   }

   public int getAdvance() {
      return this.advance;
   }

   public int getAscent() {
      return this.ascent;
   }

   public float getScale() {
      return this.scale;
   }

   public boolean hasHat() {
      return this.hat;
   }

   public FontDescription fontDescription() {
      return new SkullFontDescription(this);
   }

   public String defaultFallback() {
      return "[player head]";
   }

   public MapCodec<SkullSprite> codec() {
      return MAP_CODEC;
   }

   private record SpriteInstance(SkullSprite sprite, float x, float y, int color, int shadowColor, float shadowOffset, Style style)
      implements PlainTextRenderable {
      public void renderSprite(Matrix4fc pose, VertexConsumer buffer, int packedLightCoords, float offsetX, float offsetY, float z, int color) {
         float f = offsetX + this.left();
         float f1 = offsetX + this.right();
         float f2 = offsetY + this.top();
         float f3 = offsetY + this.bottom();
         renderQuad(pose, buffer, packedLightCoords, f, f1, f2, f3, z, color, 8.0F, 8.0F, 8, 8, 64, 64);
         if (this.sprite.hasHat()) {
            renderQuad(pose, buffer, packedLightCoords, f, f1, f2, f3, z, color, 40.0F, 8.0F, 8, 8, 64, 64);
         }
      }

      private static void renderQuad(
         Matrix4fc matrix,
         VertexConsumer vertexConsumer,
         int light,
         float x0,
         float x1,
         float y,
         float z0,
         float z1,
         int color,
         float u,
         float v,
         int width,
         int height,
         int sizeX,
         int sizeZ
      ) {
         float u0 = (u + 0.0F) / sizeX;
         float u1 = (u + width) / sizeX;
         float v0 = (v + 0.0F) / sizeZ;
         float v1 = (v + height) / sizeZ;
         vertexConsumer.addVertex(matrix, x0, y, z1).setUv(u0, v0).setColor(color).setLight(light);
         vertexConsumer.addVertex(matrix, x0, z0, z1).setUv(u0, v1).setColor(color).setLight(light);
         vertexConsumer.addVertex(matrix, x1, z0, z1).setUv(u1, v1).setColor(color).setLight(light);
         vertexConsumer.addVertex(matrix, x1, y, z1).setUv(u1, v0).setColor(color).setLight(light);
      }

      public RenderType renderType(DisplayMode displayMode) {
         return this.sprite.skin == null ? RenderTypes.textBackground() : this.sprite.skin.get().glyphRenderTypes().select(displayMode);
      }

      public RenderPipeline guiPipeline() {
         return this.sprite.skin == null ? RenderPipelines.TEXT_BACKGROUND : this.sprite.skin.get().glyphRenderTypes().guiPipeline();
      }

      public GpuTextureView textureView() {
         Objects.requireNonNull(this.sprite.skin, "Tried to render a skull sprite that was fetched during start-up, this is NOT an issue in Noxesium!");
         return this.sprite.skin.get().textureView();
      }

      public float left() {
         return this.x();
      }

      public float right() {
         return this.left() + 8.0F * this.sprite.getScale();
      }

      public float top() {
         return this.y() + this.sprite.getAscent();
      }

      public float bottom() {
         return this.top() + 8.0F * this.sprite.getScale();
      }
   }
}
