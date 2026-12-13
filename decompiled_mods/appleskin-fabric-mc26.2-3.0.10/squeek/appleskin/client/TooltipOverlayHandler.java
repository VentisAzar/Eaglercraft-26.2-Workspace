package squeek.appleskin.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.contents.PlainTextContents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.FormattedCharSink;
import net.minecraft.util.StringDecomposer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.TooltipDisplay;
import org.joml.Matrix3x2fStack;
import squeek.appleskin.ModConfig;
import squeek.appleskin.api.event.TooltipOverlayEvent;
import squeek.appleskin.api.handler.EventHandler;
import squeek.appleskin.helpers.ColorHelper;
import squeek.appleskin.helpers.FoodHelper;
import squeek.appleskin.helpers.KeyHelper;
import squeek.appleskin.helpers.TextureHelper;

public class TooltipOverlayHandler {
   public static TooltipOverlayHandler INSTANCE;

   public static void init() {
      INSTANCE = new TooltipOverlayHandler();
   }

   public void onItemTooltip(ItemStack hoveredStack, Player player, TooltipContext context, TooltipFlag type, List tooltip) {
      if (hoveredStack != null && tooltip != null && ModConfig.INSTANCE != null) {
         if (this.shouldShowTooltip(hoveredStack, type)) {
            FoodHelper.QueriedFoodResult queriedFoodResult = FoodHelper.query(hoveredStack, player);
            if (queriedFoodResult != null) {
               FoodProperties defaultFood = queriedFoodResult.defaultFoodComponent;
               FoodProperties modifiedFood = queriedFoodResult.modifiedFoodComponent;
               TooltipOverlayEvent.Pre prerenderEvent = new TooltipOverlayEvent.Pre(hoveredStack, defaultFood, modifiedFood);
               ((EventHandler)TooltipOverlayEvent.Pre.EVENT.invoker()).interact(prerenderEvent);
               if (!prerenderEvent.isCanceled) {
                  TooltipOverlayHandler.FoodOverlay foodOverlay = new TooltipOverlayHandler.FoodOverlay(
                     prerenderEvent.itemStack, defaultFood, modifiedFood, queriedFoodResult.consumableComponent, player
                  );
                  if (foodOverlay.shouldRenderHungerBars()) {
                     try {
                        tooltip.add(new TooltipOverlayHandler.FoodOverlayTextComponent(foodOverlay));
                     } catch (UnsupportedOperationException var12) {
                     }
                  }
               }
            }
         }
      }
   }

   public void onRenderTooltip(GuiGraphicsExtractor context, TooltipOverlayHandler.FoodOverlay foodOverlay, int toolTipX, int toolTipY, Font textRenderer) {
      if (context != null && ModConfig.INSTANCE != null) {
         if (foodOverlay != null) {
            ItemStack itemStack = foodOverlay.itemStack;
            FoodProperties defaultFood = foodOverlay.defaultFood;
            FoodProperties modifiedFood = foodOverlay.modifiedFood;
            int x = toolTipX;
            int y = toolTipY;
            TooltipOverlayEvent.Render renderEvent = new TooltipOverlayEvent.Render(itemStack, x, y, context, defaultFood, modifiedFood);
            ((EventHandler)TooltipOverlayEvent.Render.EVENT.invoker()).interact(renderEvent);
            if (!renderEvent.isCanceled) {
               x = renderEvent.x;
               y = renderEvent.y;
               context = renderEvent.context;
               itemStack = renderEvent.itemStack;
               Matrix3x2fStack matrixStack = context.pose();
               int defaultFoodHunger = defaultFood.nutrition();
               int modifiedFoodHunger = modifiedFood.nutrition();
               x += (foodOverlay.hungerBars - 1) * 9;
               boolean isRotten = FoodHelper.isRotten(foodOverlay.consumableComponent);

               for (int i = 0; i < foodOverlay.hungerBars * 2; i += 2) {
                  context.blitSprite(RenderPipelines.GUI_TEXTURED, TextureHelper.FOOD_EMPTY_TEXTURE, x, y, 9, 9);
                  TooltipOverlayHandler.FoodOutline outline = TooltipOverlayHandler.FoodOutline.get(modifiedFoodHunger, defaultFoodHunger, i);
                  if (outline != TooltipOverlayHandler.FoodOutline.NORMAL) {
                     context.blitSprite(RenderPipelines.GUI_TEXTURED, TextureHelper.HUNGER_OUTLINE_SPRITE, x, y, 9, 9, outline.argb());
                  }

                  boolean isDefaultHalf = defaultFoodHunger - 1 == i;
                  Identifier defaultFoodIcon = TextureHelper.getFoodTexture(isRotten, isDefaultHalf ? TextureHelper.FoodType.HALF : TextureHelper.FoodType.FULL);
                  context.blitSprite(RenderPipelines.GUI_TEXTURED, defaultFoodIcon, x, y, 9, 9, ColorHelper.argbFromRGBA(1.0F, 1.0F, 1.0F, 0.25F));
                  if (modifiedFoodHunger > i) {
                     boolean isModifiedHalf = modifiedFoodHunger - 1 == i;
                     Identifier modifiedFoodIcon = TextureHelper.getFoodTexture(
                        isRotten, isModifiedHalf ? TextureHelper.FoodType.HALF : TextureHelper.FoodType.FULL
                     );
                     context.blitSprite(RenderPipelines.GUI_TEXTURED, modifiedFoodIcon, x, y, 9, 9);
                  }

                  x -= 9;
               }

               if (foodOverlay.hungerBarsText != null) {
                  x += 18;
                  matrixStack.pushMatrix();
                  matrixStack.translate(x, y);
                  matrixStack.scale(0.75F, 0.75F);
                  context.text(textRenderer, foodOverlay.hungerBarsText, 2, 2, -5592406);
                  matrixStack.popMatrix();
               }

               x = toolTipX;
               y += 10;
               float modifiedSaturationIncrement = modifiedFood.saturation();
               float absModifiedSaturationIncrement = Math.abs(modifiedSaturationIncrement);
               x += (foodOverlay.saturationBars - 1) * 7;

               for (int i = 0; i < foodOverlay.saturationBars * 2; i += 2) {
                  float effectiveSaturationOfBar = (absModifiedSaturationIncrement - i) / 2.0F;
                  boolean shouldBeFaded = absModifiedSaturationIncrement <= i;
                  int color = shouldBeFaded ? ColorHelper.argbFromRGBA(1.0F, 1.0F, 1.0F, 0.5F) : ColorHelper.argbFromRGBA(1.0F, 1.0F, 1.0F, 1.0F);
                  context.blit(
                     RenderPipelines.GUI_TEXTURED,
                     TextureHelper.MOD_ICONS,
                     x,
                     y,
                     effectiveSaturationOfBar >= 1.0F
                        ? 21.0F
                        : (effectiveSaturationOfBar > 0.5 ? 14.0F : (effectiveSaturationOfBar > 0.25 ? 7.0F : (effectiveSaturationOfBar > 0.0F ? 0.0F : 28.0F))),
                     modifiedSaturationIncrement >= 0.0F ? 27.0F : 34.0F,
                     7,
                     7,
                     256,
                     256,
                     color
                  );
                  x -= 7;
               }

               if (foodOverlay.saturationBarsText != null) {
                  x += 14;
                  matrixStack.pushMatrix();
                  matrixStack.translate(x, y);
                  matrixStack.scale(0.75F, 0.75F);
                  context.text(textRenderer, foodOverlay.saturationBarsText, 2, 1, -5592406);
                  matrixStack.popMatrix();
               }
            }
         }
      }
   }

   private boolean shouldShowTooltip(ItemStack hoveredStack, TooltipFlag type) {
      if (hoveredStack.isEmpty()) {
         return false;
      }

      if (!type.isCreative() && ((TooltipDisplay)hoveredStack.getOrDefault(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT)).hideTooltip()) {
         return false;
      }

      boolean shouldShowTooltip = ModConfig.INSTANCE.showFoodValuesInTooltip && KeyHelper.isShiftKeyDown() || ModConfig.INSTANCE.showFoodValuesInTooltipAlways;
      return !shouldShowTooltip ? false : FoodHelper.isFood(hoveredStack);
   }

   abstract static class EmptyText implements Component {
      static List<Component> emptySiblings = new ArrayList<>();

      public Style getStyle() {
         return Style.EMPTY;
      }

      public ComponentContents getContents() {
         return PlainTextContents.EMPTY;
      }

      public List<Component> getSiblings() {
         return emptySiblings;
      }
   }

   enum FoodOutline {
      NEGATIVE,
      EXTRA,
      NORMAL,
      PARTIAL,
      MISSING;

      public int argb() {
         return switch (this) {
            case NEGATIVE -> ColorHelper.argbFromRGBA(1.0F, 1.0F, 1.0F, 1.0F);
            case EXTRA -> ColorHelper.argbFromRGBA(0.06F, 0.32F, 0.02F, 1.0F);
            case NORMAL -> ColorHelper.argbFromRGBA(0.0F, 0.0F, 0.0F, 1.0F);
            case PARTIAL -> ColorHelper.argbFromRGBA(0.53F, 0.21F, 0.08F, 1.0F);
            case MISSING -> ColorHelper.argbFromRGBA(0.62F, 0.0F, 0.0F, 0.5F);
         };
      }

      public static TooltipOverlayHandler.FoodOutline get(int modifiedFoodHunger, int defaultFoodHunger, int i) {
         if (modifiedFoodHunger < 0) {
            return NEGATIVE;
         } else if (modifiedFoodHunger > defaultFoodHunger && defaultFoodHunger <= i) {
            return EXTRA;
         } else if (modifiedFoodHunger > i + 1 || defaultFoodHunger == modifiedFoodHunger) {
            return NORMAL;
         } else {
            return modifiedFoodHunger == i + 1 ? PARTIAL : MISSING;
         }
      }
   }

   public static class FoodOverlay implements ClientTooltipComponent, TooltipComponent {
      private FoodProperties defaultFood;
      private FoodProperties modifiedFood;
      private Consumable consumableComponent;
      private int biggestHunger;
      private float biggestSaturationIncrement;
      private int hungerBars;
      private String hungerBarsText;
      private int saturationBars;
      private String saturationBarsText;
      private ItemStack itemStack;

      FoodOverlay(ItemStack itemStack, FoodProperties defaultFood, FoodProperties modifiedFood, Consumable consumableComponent, Player player) {
         this.itemStack = itemStack;
         this.defaultFood = defaultFood;
         this.modifiedFood = modifiedFood;
         this.consumableComponent = consumableComponent;
         this.biggestHunger = Math.max(defaultFood.nutrition(), modifiedFood.nutrition());
         this.biggestSaturationIncrement = Math.max(defaultFood.saturation(), modifiedFood.saturation());
         this.hungerBars = (int)Math.ceil(Math.abs(this.biggestHunger) / 2.0F);
         if (this.hungerBars > 10) {
            this.hungerBarsText = "x" + (this.biggestHunger < 0 ? -1 : 1) * this.hungerBars;
            this.hungerBars = 1;
         }

         this.saturationBars = (int)Math.ceil(Math.abs(this.biggestSaturationIncrement) / 2.0F);
         if (this.saturationBars > 10 || this.saturationBars == 0) {
            this.saturationBarsText = "x" + (this.biggestSaturationIncrement < 0.0F ? -1 : 1) * this.saturationBars;
            this.saturationBars = 1;
         }
      }

      boolean shouldRenderHungerBars() {
         return this.hungerBars > 0;
      }

      public int getHeight(Font textRenderer) {
         return 20;
      }

      public int getWidth(Font textRenderer) {
         int hungerBarLength = this.hungerBars * 9;
         if (this.hungerBarsText != null) {
            hungerBarLength += textRenderer.width(this.hungerBarsText);
         }

         int saturationBarLength = this.saturationBars * 7;
         if (this.saturationBarsText != null) {
            saturationBarLength += textRenderer.width(this.saturationBarsText);
         }

         return Math.max(hungerBarLength, saturationBarLength);
      }

      public void extractImage(Font textRenderer, int x, int y, int width, int height, GuiGraphicsExtractor context) {
         if (TooltipOverlayHandler.INSTANCE != null) {
            TooltipOverlayHandler.INSTANCE.onRenderTooltip(context, this, x, y, textRenderer);
         }
      }
   }

   public static class FoodOverlayTextComponent extends TooltipOverlayHandler.EmptyText implements FormattedCharSequence {
      public TooltipOverlayHandler.FoodOverlay foodOverlay;

      FoodOverlayTextComponent(TooltipOverlayHandler.FoodOverlay foodOverlay) {
         this.foodOverlay = foodOverlay;
      }

      public FormattedCharSequence getVisualOrderText() {
         return this;
      }

      public boolean accept(FormattedCharSink visitor) {
         return StringDecomposer.iterateFormatted(this, this.getStyle(), visitor);
      }
   }
}
