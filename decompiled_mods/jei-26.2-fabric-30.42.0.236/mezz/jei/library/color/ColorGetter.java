package mezz.jei.library.color;

import com.mojang.blaze3d.platform.NativeImage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import mezz.jei.common.platform.IPlatformRenderHelper;
import mezz.jei.common.platform.Services;
import mezz.jei.common.util.ErrorUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.Mth;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class ColorGetter {
   private static final Logger LOGGER = LogManager.getLogger();

   public List<Integer> getColors(ItemStack itemStack, int colorCount) {
      try {
         return this.unsafeGetColors(itemStack, colorCount);
      } catch (RuntimeException | LinkageError e) {
         String itemStackInfo = ErrorUtil.getItemStackInfo(itemStack);
         LOGGER.warn("Failed to get color name for {}", itemStackInfo, e);
         return Collections.emptyList();
      }
   }

   private List<Integer> unsafeGetColors(ItemStack itemStack, int colorCount) {
      if (!itemStack.isEmpty() && itemStack.getItem() instanceof BlockItem itemBlock) {
         Block block = itemBlock.getBlock();
         if (block != null) {
            return this.getBlockColors(block, colorCount);
         }
      }

      return Collections.emptyList();
   }

   private List<Integer> getBlockColors(Block block, int colorCount) {
      BlockState blockState = block.defaultBlockState();
      BlockColors blockColors = Minecraft.getInstance().getBlockColors();
      BlockTintSource tintSource = blockColors.getTintSource(blockState, 0);
      int renderColor;
      if (tintSource == null) {
         renderColor = -1;
      } else {
         renderColor = tintSource.color(blockState);
      }

      IPlatformRenderHelper renderHelper = Services.PLATFORM.getRenderHelper();
      TextureAtlasSprite textureAtlasSprite = renderHelper.getTextureAtlasSprite(blockState);
      return textureAtlasSprite == null ? Collections.emptyList() : this.getColors(textureAtlasSprite, renderColor, colorCount);
   }

   public List<Integer> getColors(TextureAtlasSprite textureAtlasSprite, int renderColor, int colorCount) {
      return colorCount <= 0 ? Collections.emptyList() : getNativeImage(textureAtlasSprite).map(bufferedImage -> {
         List<Integer> colors = new ArrayList<>(colorCount);
         int[][] palette = ColorThief.getPalette(bufferedImage, colorCount, 2, false);

         for (int[] colorInt : palette) {
            int red = (int)((float)(colorInt[0] - 1) * (renderColor >> 16 & 0xFF) / 255.0F);
            int green = (int)((float)(colorInt[1] - 1) * (renderColor >> 8 & 0xFF) / 255.0F);
            int blue = (int)((float)(colorInt[2] - 1) * (renderColor & 0xFF) / 255.0F);
            red = Mth.clamp(red, 0, 255);
            green = Mth.clamp(green, 0, 255);
            blue = Mth.clamp(blue, 0, 255);
            int color = 0xFF000000 | (red & 0xFF) << 16 | (green & 0xFF) << 8 | blue & 0xFF;
            colors.add(color);
         }

         return colors;
      }).orElseGet(Collections::emptyList);
   }

   private static Optional<NativeImage> getNativeImage(TextureAtlasSprite textureAtlasSprite) {
      SpriteContents contents = textureAtlasSprite.contents();
      int iconWidth = contents.width();
      int iconHeight = contents.height();
      if (iconWidth > 0 && iconHeight > 0) {
         IPlatformRenderHelper renderHelper = Services.PLATFORM.getRenderHelper();
         return renderHelper.getMainImage(textureAtlasSprite);
      } else {
         return Optional.empty();
      }
   }
}
