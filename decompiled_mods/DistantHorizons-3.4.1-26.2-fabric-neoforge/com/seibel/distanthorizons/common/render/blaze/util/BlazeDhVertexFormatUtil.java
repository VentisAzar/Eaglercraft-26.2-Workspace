package com.seibel.distanthorizons.common.render.blaze.util;

import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import com.seibel.distanthorizons.core.dependencyInjection.SingletonInjector;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.wrapperInterfaces.minecraft.IMinecraftClientWrapper;
import org.jetbrains.annotations.NotNull;

public class BlazeDhVertexFormatUtil {
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();
   @NotNull
   public static final VertexFormatElement SCREEN_POS;
   @NotNull
   public static final VertexFormatElement RGBA_FLOAT_COLOR;
   @NotNull
   public static final VertexFormatElement SHORT_XYZ_POS_AND_W_META;
   @NotNull
   public static final VertexFormatElement BYTE_PAD;
   @NotNull
   public static final VertexFormatElement OFFSET_DATA;
   @NotNull
   public static final VertexFormatElement RGBA_UBYTE_COLOR;
   @NotNull
   public static final VertexFormatElement IRIS_MATERIAL;
   @NotNull
   public static final VertexFormatElement MATERIAL_NORMAL_TILE;
   @NotNull
   public static final VertexFormatElement UV_NORMAL;
   @NotNull
   public static final VertexFormatElement FLOAT_XYZ_POS;

   static {
      LOGGER.debug("Attempting to register [" + VertexFormatElement.class.getSimpleName() + "]...");

      try {
         SCREEN_POS = new VertexFormatElement("Screen Pos", 8, GpuFormat.RG32_FLOAT);
         RGBA_FLOAT_COLOR = new VertexFormatElement("RGBA Float Color", 16, GpuFormat.RGBA32_FLOAT);
         SHORT_XYZ_POS_AND_W_META = new VertexFormatElement("Short XYZ Pos and W Meta", 8, GpuFormat.RGBA16_UINT);
         BYTE_PAD = new VertexFormatElement("Byte Pad", 1, GpuFormat.R8_UINT);
         OFFSET_DATA = new VertexFormatElement("DH Offset Data", 4, GpuFormat.RGBA8_UINT);
         RGBA_UBYTE_COLOR = new VertexFormatElement("Rgba Ubyte Color", 4, GpuFormat.RGBA8_UNORM);
         IRIS_MATERIAL = new VertexFormatElement("Iris Material", 1, GpuFormat.R8_UINT);
         MATERIAL_NORMAL_TILE = new VertexFormatElement("DH Material Normal Tile", 4, GpuFormat.RGBA8_UINT);
         FLOAT_XYZ_POS = new VertexFormatElement("Float XYZ Pos", 12, GpuFormat.RGB32_FLOAT);
         UV_NORMAL = new VertexFormatElement("DH UV Normal", 4, GpuFormat.RGBA8_UINT);
      } catch (Exception e) {
         String message = "Unable to register one or more ["
            + VertexFormatElement.class.getSimpleName()
            + "] this is likely caused by another mod registering their own custom ["
            + VertexFormatElement.class.getSimpleName()
            + "]'s. This should be fixed in the next major Minecraft version.";
         IMinecraftClientWrapper mc = SingletonInjector.INSTANCE.get(IMinecraftClientWrapper.class);
         mc.crashMinecraft(message, new Exception(message, e));
         throw new RuntimeException(e);
      }

      LOGGER.debug("Successfully registered [" + VertexFormatElement.class.getSimpleName() + "].");
   }
}
