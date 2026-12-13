package squeek.appleskin.client;

import java.util.Random;
import java.util.Vector;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import squeek.appleskin.ModConfig;
import squeek.appleskin.api.event.HUDOverlayEvent;
import squeek.appleskin.api.handler.EventHandler;
import squeek.appleskin.helpers.ColorHelper;
import squeek.appleskin.helpers.ConsumableFood;
import squeek.appleskin.helpers.ExhaustionHelper;
import squeek.appleskin.helpers.FoodHelper;
import squeek.appleskin.helpers.TextureHelper;
import squeek.appleskin.util.IntPoint;

public class HUDOverlayHandler {
   public static HUDOverlayHandler INSTANCE;
   private float unclampedFlashAlpha = 0.0F;
   private float flashAlpha = 0.0F;
   private byte alphaDir = 1;
   private boolean needDisableBlend = false;
   public final HUDOverlayHandler.OffsetsCache barOffsets = new HUDOverlayHandler.OffsetsCache();
   public final HUDOverlayHandler.HeldFoodCache heldFood = new HUDOverlayHandler.HeldFoodCache();

   public static void init() {
      INSTANCE = new HUDOverlayHandler();
   }

   public void onPreRenderFood(GuiGraphicsExtractor context, Player player, int top, int right) {
      if (ModConfig.INSTANCE != null) {
         if (ModConfig.INSTANCE.showFoodExhaustionHudUnderlay) {
            assert player != null;
            float exhaustion = ExhaustionHelper.getExhaustion(player);
            HUDOverlayEvent.Exhaustion renderEvent = new HUDOverlayEvent.Exhaustion(exhaustion, right, top, context);
            ((EventHandler)HUDOverlayEvent.Exhaustion.EVENT.invoker()).interact(renderEvent);
            if (!renderEvent.isCanceled) {
               this.drawExhaustionOverlay(renderEvent, 1.0F);
            }
         }
      }
   }

   public void onRenderFood(GuiGraphicsExtractor context, Player player, int top, int right) {
      if (ModConfig.INSTANCE != null) {
         if (this.shouldRenderAnyOverlays()) {
            Minecraft mc = Minecraft.getInstance();
            assert player != null;
            FoodData stats = player.getFoodData();
            HUDOverlayEvent.Saturation saturationRenderEvent = new HUDOverlayEvent.Saturation(stats.getSaturationLevel(), right, top, context);
            if (!ModConfig.INSTANCE.showSaturationHudOverlay) {
               saturationRenderEvent.isCanceled = true;
            }

            if (!saturationRenderEvent.isCanceled) {
               ((EventHandler)HUDOverlayEvent.Saturation.EVENT.invoker()).interact(saturationRenderEvent);
            }

            if (!saturationRenderEvent.isCanceled) {
               this.drawSaturationOverlay(saturationRenderEvent, mc, 0.0F, 1.0F, mc.gui.hud.getGuiTicks());
            }

            FoodHelper.QueriedFoodResult result = this.heldFood.result(mc.gui.hud.getGuiTicks(), player);
            if (result == null) {
               this.resetFlash();
            } else {
               if (ModConfig.INSTANCE.showFoodValuesHudOverlay) {
                  HUDOverlayEvent.HungerRestored hungerRenderEvent = new HUDOverlayEvent.HungerRestored(
                     stats.getFoodLevel(), result.itemStack, result.modifiedFoodComponent, right, top, context
                  );
                  ((EventHandler)HUDOverlayEvent.HungerRestored.EVENT.invoker()).interact(hungerRenderEvent);
                  if (hungerRenderEvent.isCanceled) {
                     return;
                  }

                  int foodHunger = result.modifiedFoodComponent.nutrition();
                  float foodSaturationIncrement = result.modifiedFoodComponent.saturation();
                  this.drawHungerOverlay(
                     hungerRenderEvent, mc, foodHunger, this.flashAlpha, FoodHelper.isRotten(result.consumableComponent), mc.gui.hud.getGuiTicks()
                  );
                  int newFoodValue = stats.getFoodLevel() + foodHunger;
                  float newSaturationValue = stats.getSaturationLevel() + foodSaturationIncrement;
                  if (!saturationRenderEvent.isCanceled) {
                     float saturationGained = newSaturationValue > newFoodValue ? newFoodValue - stats.getSaturationLevel() : foodSaturationIncrement;
                     this.drawSaturationOverlay(saturationRenderEvent, mc, saturationGained, this.flashAlpha, mc.gui.hud.getGuiTicks());
                  }
               }
            }
         }
      }
   }

   public void onRenderHealth(
      GuiGraphicsExtractor context,
      Player player,
      int left,
      int top,
      int lines,
      int regeneratingHeartIndex,
      float maxHealth,
      int lastHealth,
      int health,
      int absorption,
      boolean blinking
   ) {
      if (ModConfig.INSTANCE != null) {
         if (this.shouldRenderAnyOverlays()) {
            Minecraft mc = Minecraft.getInstance();
            assert player != null;
            FoodHelper.QueriedFoodResult result = this.heldFood.result(mc.gui.hud.getGuiTicks(), player);
            if (result == null) {
               this.resetFlash();
            } else {
               if (this.shouldShowEstimatedHealth(player, mc.gui.hud.getGuiTicks())) {
                  float foodHealthIncrement = FoodHelper.getEstimatedHealthIncrement(
                     player, new ConsumableFood(result.modifiedFoodComponent, result.consumableComponent)
                  );
                  float currentHealth = player.getHealth();
                  float modifiedHealth = Math.min(currentHealth + foodHealthIncrement, player.getMaxHealth());
                  HUDOverlayEvent.HealthRestored healthRenderEvent = null;
                  if (currentHealth < modifiedHealth) {
                     healthRenderEvent = new HUDOverlayEvent.HealthRestored(modifiedHealth, result.itemStack, result.modifiedFoodComponent, left, top, context);
                  }

                  if (healthRenderEvent != null) {
                     ((EventHandler)HUDOverlayEvent.HealthRestored.EVENT.invoker()).interact(healthRenderEvent);
                  }

                  if (healthRenderEvent != null && !healthRenderEvent.isCanceled) {
                     this.drawHealthOverlay(healthRenderEvent, mc, this.flashAlpha, mc.gui.hud.getGuiTicks());
                  }
               }
            }
         }
      }
   }

   public void drawSaturationOverlay(
      GuiGraphicsExtractor context, float saturationGained, float saturationLevel, Minecraft mc, int right, int top, float alpha, int guiTicks
   ) {
      if (!(saturationLevel + saturationGained < 0.0F)) {
         int alphaColor = ColorHelper.argbFromRGBA(1.0F, 1.0F, 1.0F, alpha);
         float modifiedSaturation = Math.max(0.0F, Math.min(saturationLevel + saturationGained, 20.0F));
         int startSaturationBar = 0;
         int endSaturationBar = (int)Math.ceil(modifiedSaturation / 2.0F);
         if (saturationGained != 0.0F) {
            startSaturationBar = (int)Math.max(saturationLevel / 2.0F, 0.0F);
         }

         int iconSize = 9;
         Vector<IntPoint> foodBarOffsets = this.barOffsets.foodBarOffsets(guiTicks, mc.player);

         for (int i = startSaturationBar; i < endSaturationBar; i++) {
            IntPoint offset = i < foodBarOffsets.size() ? foodBarOffsets.get(i) : new IntPoint();
            if (offset != null) {
               int x = right + offset.x;
               int y = top + offset.y;
               int v = 0;
               int u = 0;
               float effectiveSaturationOfBar = modifiedSaturation / 2.0F - i;
               if (effectiveSaturationOfBar >= 1.0F) {
                  u = 3 * iconSize;
               } else if (effectiveSaturationOfBar > 0.5) {
                  u = 2 * iconSize;
               } else if (effectiveSaturationOfBar > 0.25) {
                  u = 1 * iconSize;
               }

               context.blit(RenderPipelines.GUI_TEXTURED, TextureHelper.MOD_ICONS, x, y, u, v, iconSize, iconSize, 256, 256, alphaColor);
            }
         }
      }
   }

   public void drawHungerOverlay(
      GuiGraphicsExtractor context, int hungerRestored, int foodLevel, Minecraft mc, int right, int top, float alpha, boolean useRottenTextures, int guiTicks
   ) {
      if (hungerRestored > 0) {
         int alphaColor = ColorHelper.argbFromRGBA(1.0F, 1.0F, 1.0F, alpha);
         int modifiedFood = Math.max(0, Math.min(20, foodLevel + hungerRestored));
         int startFoodBars = Math.max(0, foodLevel / 2);
         int endFoodBars = (int)Math.ceil(modifiedFood / 2.0F);
         int iconSize = 9;
         Vector<IntPoint> foodBarOffsets = this.barOffsets.foodBarOffsets(guiTicks, mc.player);

         for (int i = startFoodBars; i < endFoodBars; i++) {
            IntPoint offset = i < foodBarOffsets.size() ? foodBarOffsets.get(i) : new IntPoint();
            if (offset != null) {
               int x = right + offset.x;
               int y = top + offset.y;
               Identifier backgroundSprite = TextureHelper.getFoodTexture(useRottenTextures, TextureHelper.FoodType.EMPTY);
               int bgColor = ColorHelper.argbFromRGBA(1.0F, 1.0F, 1.0F, alpha * 0.25F);
               context.blitSprite(RenderPipelines.GUI_TEXTURED, backgroundSprite, x, y, iconSize, iconSize, bgColor);
               boolean isHalf = i * 2 + 1 == modifiedFood;
               Identifier iconSprite = TextureHelper.getFoodTexture(useRottenTextures, isHalf ? TextureHelper.FoodType.HALF : TextureHelper.FoodType.FULL);
               context.blitSprite(RenderPipelines.GUI_TEXTURED, iconSprite, x, y, iconSize, iconSize, alphaColor);
            }
         }
      }
   }

   public void drawHealthOverlay(GuiGraphicsExtractor context, float health, float modifiedHealth, Minecraft mc, int right, int top, float alpha, int guiTicks) {
      if (!(modifiedHealth <= health)) {
         int alphaColor = ColorHelper.argbFromRGBA(1.0F, 1.0F, 1.0F, alpha);
         int fixedModifiedHealth = (int)Math.ceil(modifiedHealth);
         boolean isHardcore = mc.player.level() != null && mc.player.level().getLevelData().isHardcore();
         int startHealthBars = (int)Math.max(0.0, Math.ceil(health) / 2.0);
         int endHealthBars = (int)Math.max(0.0, Math.ceil(modifiedHealth / 2.0F));
         int iconSize = 9;
         Vector<IntPoint> healthBarOffsets = this.barOffsets.healthBarOffsets(guiTicks, mc.player);

         for (int i = startHealthBars; i < endHealthBars; i++) {
            IntPoint offset = i < healthBarOffsets.size() ? healthBarOffsets.get(i) : new IntPoint();
            if (offset != null) {
               int x = right + offset.x;
               int y = top + offset.y;
               Identifier backgroundSprite = TextureHelper.getHeartTexture(isHardcore, TextureHelper.HeartType.CONTAINER);
               int bgColor = ColorHelper.argbFromRGBA(1.0F, 1.0F, 1.0F, alpha * 0.25F);
               context.blitSprite(RenderPipelines.GUI_TEXTURED, backgroundSprite, x, y, iconSize, iconSize, bgColor);
               boolean isHalf = i * 2 + 1 == fixedModifiedHealth;
               Identifier iconSprite = TextureHelper.getHeartTexture(isHardcore, isHalf ? TextureHelper.HeartType.HALF : TextureHelper.HeartType.FULL);
               context.blitSprite(RenderPipelines.GUI_TEXTURED, iconSprite, x, y, iconSize, iconSize, alphaColor);
            }
         }
      }
   }

   public void drawExhaustionOverlay(GuiGraphicsExtractor context, float exhaustion, int right, int top, float alpha) {
      float maxExhaustion = FoodHelper.MAX_EXHAUSTION;
      float ratio = Math.min(1.0F, Math.max(0.0F, exhaustion / maxExhaustion));
      int width = (int)(ratio * 81.0F);
      int height = 9;
      int color = ColorHelper.argbFromRGBA(1.0F, 1.0F, 1.0F, 0.75F);
      context.blit(RenderPipelines.GUI_TEXTURED, TextureHelper.MOD_ICONS, right - width, top, 81 - width, 18.0F, width, height, 256, 256, color);
   }

   private void drawSaturationOverlay(HUDOverlayEvent.Saturation event, Minecraft mc, float saturationGained, float alpha, int guiTicks) {
      this.drawSaturationOverlay(event.context, saturationGained, event.saturationLevel, mc, event.x, event.y, alpha, guiTicks);
   }

   private void drawHungerOverlay(HUDOverlayEvent.HungerRestored event, Minecraft mc, int hunger, float alpha, boolean useRottenTextures, int guiTicks) {
      this.drawHungerOverlay(event.context, hunger, event.currentFoodLevel, mc, event.x, event.y, alpha, useRottenTextures, guiTicks);
   }

   private void drawHealthOverlay(HUDOverlayEvent.HealthRestored event, Minecraft mc, float alpha, int guiTicks) {
      this.drawHealthOverlay(event.context, mc.player.getHealth(), event.modifiedHealth, mc, event.x, event.y, alpha, guiTicks);
   }

   private void drawExhaustionOverlay(HUDOverlayEvent.Exhaustion event, float alpha) {
      this.drawExhaustionOverlay(event.context, event.exhaustion, event.x, event.y, alpha);
   }

   private boolean shouldRenderAnyOverlays() {
      return ModConfig.INSTANCE.showFoodValuesHudOverlay || ModConfig.INSTANCE.showSaturationHudOverlay || ModConfig.INSTANCE.showFoodHealthHudOverlay;
   }

   public void onClientTick() {
      this.unclampedFlashAlpha = this.unclampedFlashAlpha + this.alphaDir * 0.125F;
      if (this.unclampedFlashAlpha >= 1.5F) {
         this.alphaDir = -1;
      } else if (this.unclampedFlashAlpha <= -0.5F) {
         this.alphaDir = 1;
      }

      this.flashAlpha = Math.max(0.0F, Math.min(1.0F, this.unclampedFlashAlpha)) * Math.max(0.0F, Math.min(1.0F, ModConfig.INSTANCE.maxHudOverlayFlashAlpha));
   }

   public void resetFlash() {
      this.unclampedFlashAlpha = this.flashAlpha = 0.0F;
      this.alphaDir = 1;
   }

   private boolean shouldShowEstimatedHealth(Player player, int guiTicks) {
      if (!ModConfig.INSTANCE.showFoodHealthHudOverlay) {
         return false;
      } else if (this.barOffsets.healthBarOffsets(guiTicks, player).isEmpty()) {
         return false;
      } else {
         FoodData stats = player.getFoodData();
         if (player.level().getDifficulty() == Difficulty.PEACEFUL) {
            return false;
         } else if (stats.getFoodLevel() >= 18) {
            return false;
         } else if (player.hasEffect(MobEffects.POISON)) {
            return false;
         } else {
            return player.hasEffect(MobEffects.WITHER) ? false : !player.hasEffect(MobEffects.REGENERATION);
         }
      }
   }

   public static class HeldFoodCache {
      @Nullable
      protected FoodHelper.QueriedFoodResult result;
      public int lastGuiTick = 0;

      protected void query(Player player) {
         ItemStack heldItem = player.getMainHandItem();
         FoodHelper.QueriedFoodResult heldFood = FoodHelper.query(heldItem, player);
         boolean canConsume = heldFood != null && FoodHelper.canConsume(player, heldFood.modifiedFoodComponent);
         if (ModConfig.INSTANCE.showFoodValuesHudOverlayWhenOffhand && !canConsume) {
            heldItem = player.getOffhandItem();
            heldFood = FoodHelper.query(heldItem, player);
            canConsume = heldFood != null && FoodHelper.canConsume(player, heldFood.modifiedFoodComponent);
         }

         boolean shouldRenderHeldItemValues = !heldItem.isEmpty() && canConsume;
         if (!shouldRenderHeldItemValues) {
            this.result = null;
         } else {
            this.result = heldFood;
         }
      }

      public FoodHelper.QueriedFoodResult result(int guiTick, Player player) {
         if (guiTick != this.lastGuiTick) {
            this.query(player);
            this.lastGuiTick = guiTick;
         }

         return this.result;
      }
   }

   private static class OffsetsCache {
      protected final Vector<IntPoint> foodBarOffsets = new Vector<>();
      protected final Vector<IntPoint> healthBarOffsets = new Vector<>();
      public int lastGuiTick = 0;
      protected final Random random = new Random();

      protected void generate(int guiTicks, Player player) {
         int preferHealthBars = 10;
         int preferFoodBars = 10;
         float maxHealth = player.getMaxHealth();
         float absorptionHealth = (float)Math.ceil(player.getAbsorptionAmount());
         int healthBars = (int)Math.ceil((maxHealth + absorptionHealth) / 2.0F);
         if (healthBars < 0 || healthBars > 1000) {
            healthBars = 0;
         }

         int healthRows = (int)Math.ceil(healthBars / 10.0F);
         int healthRowHeight = Math.max(10 - (healthRows - 2), 3);
         boolean shouldAnimatedHealth = false;
         boolean shouldAnimatedFood = false;
         if (ModConfig.INSTANCE.showVanillaAnimationsOverlay) {
            FoodData hungerManager = player.getFoodData();
            float saturationLevel = hungerManager.getSaturationLevel();
            int foodLevel = hungerManager.getFoodLevel();
            shouldAnimatedFood = saturationLevel <= 0.0F && guiTicks % (foodLevel * 3 + 1) == 0;
            shouldAnimatedHealth = Math.ceil(player.getHealth()) <= 4.0;
         }

         this.random.setSeed(guiTicks * 312871);
         if (this.healthBarOffsets.size() != healthBars) {
            this.healthBarOffsets.setSize(healthBars);
         }

         if (this.foodBarOffsets.size() != 10) {
            this.foodBarOffsets.setSize(10);
         }

         for (int i = healthBars - 1; i >= 0; i--) {
            int row = (int)Math.ceil((i + 1) / 10.0F) - 1;
            int x = i % 10 * 8;
            int y = -(row * healthRowHeight);
            if (shouldAnimatedHealth) {
               y += this.random.nextInt(2);
            }

            IntPoint point = this.healthBarOffsets.get(i);
            if (point == null) {
               point = new IntPoint();
               this.healthBarOffsets.set(i, point);
            }

            point.x = x;
            point.y = y;
         }

         for (int i = 0; i < 10; i++) {
            int x = -(i * 8) - 9;
            int y = 0;
            if (shouldAnimatedFood) {
               y += this.random.nextInt(3) - 1;
            }

            IntPoint point = this.foodBarOffsets.get(i);
            if (point == null) {
               point = new IntPoint();
               this.foodBarOffsets.set(i, point);
            }

            point.x = x;
            point.y = y;
         }
      }

      public Vector<IntPoint> healthBarOffsets(int guiTick, Player player) {
         if (guiTick != this.lastGuiTick) {
            this.generate(guiTick, player);
            this.lastGuiTick = guiTick;
         }

         return this.healthBarOffsets;
      }

      public Vector<IntPoint> foodBarOffsets(int guiTicks, Player player) {
         if (guiTicks != this.lastGuiTick) {
            this.generate(guiTicks, player);
            this.lastGuiTick = guiTicks;
         }

         return this.foodBarOffsets;
      }
   }
}
