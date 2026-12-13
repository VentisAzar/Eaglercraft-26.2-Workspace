package net.caffeinemc.mods.sodium.api.vertex.format.common;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.caffeinemc.mods.sodium.api.vertex.attributes.common.ColorAttribute;
import net.caffeinemc.mods.sodium.api.vertex.attributes.common.LightAttribute;
import net.caffeinemc.mods.sodium.api.vertex.attributes.common.PositionAttribute;
import net.caffeinemc.mods.sodium.api.vertex.attributes.common.TextureAttribute;

public final class GlyphVertex {
   public static final VertexFormat FORMAT = DefaultVertexFormat.POSITION_TEX_LIGHTMAP_COLOR;
   public static final int STRIDE = 28;
   private static final int OFFSET_POSITION = 0;
   private static final int OFFSET_TEXTURE = 12;
   private static final int OFFSET_LIGHTMAP = 20;
   private static final int OFFSET_COLOR = 24;

   public static void put(long ptr, float x, float y, float z, int color, float u, float v, int light) {
      PositionAttribute.put(ptr + 0L, x, y, z);
      ColorAttribute.set(ptr + 24L, color);
      TextureAttribute.put(ptr + 12L, u, v);
      LightAttribute.set(ptr + 20L, light);
   }
}
