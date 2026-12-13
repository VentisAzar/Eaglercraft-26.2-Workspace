package mezz.jei.library.render;

import com.google.common.base.Preconditions;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.TilingDirection;
import mezz.jei.api.ingredients.IIngredientRenderer;
import mezz.jei.api.ingredients.IIngredientTypeWithSubtypes;
import mezz.jei.common.platform.IPlatformFluidHelperInternal;
import mezz.jei.common.platform.IPlatformRenderHelper;
import mezz.jei.common.platform.Services;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.metadata.gui.GuiSpriteScaling.Tile;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import org.jspecify.annotations.Nullable;

public class FluidTankRenderer<T> implements IIngredientRenderer<T> {
   private static final NumberFormat nf = NumberFormat.getIntegerInstance();
   private static final int MIN_FLUID_HEIGHT = 1;
   private final IPlatformFluidHelperInternal<T> fluidHelper;
   private final IIngredientTypeWithSubtypes<Fluid, T> type;
   private final long capacity;
   private final FluidTankRenderer.TooltipMode tooltipMode;
   private final int width;
   private final int height;
   private final TilingDirection tilingDirection;

   public FluidTankRenderer(IPlatformFluidHelperInternal<T> fluidHelper) {
      this(
         fluidHelper,
         fluidHelper.getFluidIngredientType(),
         fluidHelper.bucketVolume(),
         FluidTankRenderer.TooltipMode.ITEM_LIST,
         16,
         16,
         TilingDirection.UP_RIGHT
      );
   }

   public FluidTankRenderer(
      IPlatformFluidHelperInternal<T> fluidHelper,
      IIngredientTypeWithSubtypes<Fluid, T> type,
      long capacity,
      boolean showCapacity,
      int width,
      int height,
      TilingDirection tilingDirection
   ) {
      this(fluidHelper, type, capacity, getTooltipMode(showCapacity), width, height, tilingDirection);
   }

   private static FluidTankRenderer.TooltipMode getTooltipMode(boolean showCapacity) {
      return showCapacity ? FluidTankRenderer.TooltipMode.SHOW_AMOUNT_AND_CAPACITY : FluidTankRenderer.TooltipMode.SHOW_AMOUNT;
   }

   private FluidTankRenderer(
      IPlatformFluidHelperInternal<T> fluidHelper,
      IIngredientTypeWithSubtypes<Fluid, T> type,
      long capacity,
      FluidTankRenderer.TooltipMode tooltipMode,
      int width,
      int height,
      TilingDirection tilingDirection
   ) {
      Preconditions.checkArgument(capacity > 0L, "capacity must be > 0");
      Preconditions.checkArgument(width > 0, "width must be > 0");
      Preconditions.checkArgument(height > 0, "height must be > 0");
      Preconditions.checkNotNull(type, "type");
      Preconditions.checkNotNull(tilingDirection, "tilingDirection");
      this.fluidHelper = fluidHelper;
      this.type = type;
      this.capacity = capacity;
      this.tooltipMode = tooltipMode;
      this.width = width;
      this.height = height;
      this.tilingDirection = tilingDirection;
   }

   @Override
   public void render(GuiGraphicsExtractor guiGraphics, T fluidStack) {
      this.render(guiGraphics, fluidStack, 0, 0);
   }

   @Override
   public void render(GuiGraphicsExtractor guiGraphics, T ingredient, int posX, int posY) {
      Fluid fluid = this.type.getBase(ingredient);
      if (!fluid.isSame(Fluids.EMPTY)) {
         this.fluidHelper.getStillFluidSprite(ingredient).ifPresent(fluidStillSprite -> {
            int fluidColor = this.fluidHelper.getColorTint(ingredient);
            long amount = this.fluidHelper.getAmount(ingredient);
            if (amount > 0L) {
               long longScaledAmount = amount * this.height / this.capacity;
               int scaledAmount = Math.clamp(longScaledAmount, 1, this.height);
               drawTiledSprite(guiGraphics, this.width, this.height, fluidColor, scaledAmount, fluidStillSprite, this.tilingDirection, posX, posY);
            }
         });
      }
   }

   private static void drawTiledSprite(
      GuiGraphicsExtractor guiGraphics,
      int tiledWidth,
      int tiledHeight,
      int color,
      int scaledAmount,
      TextureAtlasSprite sprite,
      TilingDirection tilingDirection,
      int posX,
      int posY
   ) {
      IPlatformRenderHelper renderHelper = Services.PLATFORM.getRenderHelper();
      SpriteContents spriteContents = sprite.contents();
      int spriteWidth = spriteContents.width();
      int spriteHeight = spriteContents.height();
      Tile tileScaling = new Tile(spriteWidth, spriteHeight);
      posY = posY + tiledHeight - scaledAmount;
      int xShift = getXShift(tilingDirection, tiledWidth, spriteWidth);
      int yShift = getYShift(tilingDirection, scaledAmount, spriteHeight);
      guiGraphics.enableScissor(posX, posY, posX + tiledWidth, posY + scaledAmount);
      renderHelper.blitTiledSprite(
         guiGraphics, RenderPipelines.GUI_TEXTURED, sprite, tileScaling, posX - xShift, posY - yShift, tiledWidth + xShift, scaledAmount + yShift, color
      );
      guiGraphics.disableScissor();
   }

   private static int getXShift(TilingDirection tilingDirection, int desiredWidth, int spriteWidth) {
      return switch (tilingDirection) {
         case DOWN_RIGHT, UP_RIGHT -> 0;
         case DOWN_LEFT, UP_LEFT -> getShift(desiredWidth, spriteWidth);
      };
   }

   private static int getYShift(TilingDirection tilingDirection, int desiredHeight, int spriteHeight) {
      return switch (tilingDirection) {
         case DOWN_RIGHT, DOWN_LEFT -> 0;
         case UP_RIGHT, UP_LEFT -> getShift(desiredHeight, spriteHeight);
      };
   }

   private static int getShift(int desired, int sprite) {
      int remainder = desired % sprite;
      return remainder == 0 ? 0 : sprite - remainder;
   }

   @Deprecated(since = "30.26.0", forRemoval = true)
   @Override
   public List<Component> getTooltip(T fluidStack, TooltipFlag tooltipFlag) {
      Minecraft minecraft = Minecraft.getInstance();
      TooltipContext tooltipContext = TooltipContext.of(minecraft.level);
      return this.getTooltip(fluidStack, tooltipContext, minecraft.player, tooltipFlag);
   }

   @Deprecated(since = "30.26.0", forRemoval = true)
   @Override
   public void getTooltip(ITooltipBuilder tooltip, T fluidStack, TooltipFlag tooltipFlag) {
      Minecraft minecraft = Minecraft.getInstance();
      TooltipContext tooltipContext = TooltipContext.of(minecraft.level);
      this.getTooltip(tooltip, fluidStack, tooltipContext, minecraft.player, tooltipFlag);
   }

   @Override
   public List<Component> getTooltip(T fluidStack, TooltipContext tooltipContext, @Nullable Player player, TooltipFlag tooltipFlag) {
      Fluid fluidType = this.type.getBase(fluidStack);
      if (fluidType.isSame(Fluids.EMPTY)) {
         return new ArrayList<>();
      }

      List<Component> tooltip = new ArrayList<>(this.fluidHelper.getTooltip(fluidStack, player, tooltipContext, tooltipFlag));
      long amount = this.fluidHelper.getAmount(fluidStack);
      long milliBuckets = amount * 1000L / this.fluidHelper.bucketVolume();
      if (this.tooltipMode == FluidTankRenderer.TooltipMode.SHOW_AMOUNT_AND_CAPACITY) {
         MutableComponent amountString = Component.translatable(
            "jei.tooltip.liquid.amount.with.capacity", new Object[]{nf.format(milliBuckets), nf.format(this.capacity)}
         );
         tooltip.add(amountString.withStyle(ChatFormatting.GRAY));
      } else if (this.tooltipMode == FluidTankRenderer.TooltipMode.SHOW_AMOUNT) {
         MutableComponent amountString = Component.translatable("jei.tooltip.liquid.amount", new Object[]{nf.format(milliBuckets)});
         tooltip.add(amountString.withStyle(ChatFormatting.GRAY));
      }

      return tooltip;
   }

   @Override
   public int getWidth() {
      return this.width;
   }

   @Override
   public int getHeight() {
      return this.height;
   }

   enum TooltipMode {
      SHOW_AMOUNT,
      SHOW_AMOUNT_AND_CAPACITY,
      ITEM_LIST;
   }
}
