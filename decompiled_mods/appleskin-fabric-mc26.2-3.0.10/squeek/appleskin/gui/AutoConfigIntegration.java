package squeek.appleskin.gui;

import java.io.IOException;
import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.ConfigHolder;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry.Gui.Excluded;
import me.shedaniel.autoconfig.annotation.ConfigEntry.Gui.Tooltip;
import me.shedaniel.autoconfig.serializer.DummyConfigSerializer;
import net.minecraft.world.InteractionResult;
import squeek.appleskin.ModConfig;

@Config(name = "appleskin")
public class AutoConfigIntegration implements ConfigData {
   @Excluded
   private static final ModConfig DEFAULTS = new ModConfig();
   @Tooltip
   public boolean showFoodValuesInTooltip;
   @Tooltip
   public boolean showFoodValuesInTooltipAlways;
   @Tooltip
   public boolean showSaturationHudOverlay;
   @Tooltip
   public boolean showFoodValuesHudOverlay;
   @Tooltip
   public boolean showFoodValuesHudOverlayWhenOffhand;
   @Tooltip
   public boolean showFoodExhaustionHudUnderlay;
   @Tooltip
   public boolean showFoodHealthHudOverlay;
   @Tooltip
   public boolean showVanillaAnimationsOverlay;
   @Tooltip
   public float maxHudOverlayFlashAlpha;

   public AutoConfigIntegration() {
      this.showFoodValuesInTooltip = DEFAULTS.showFoodValuesInTooltip;
      this.showFoodValuesInTooltipAlways = DEFAULTS.showFoodValuesInTooltipAlways;
      this.showSaturationHudOverlay = DEFAULTS.showSaturationHudOverlay;
      this.showFoodValuesHudOverlay = DEFAULTS.showFoodValuesHudOverlay;
      this.showFoodValuesHudOverlayWhenOffhand = DEFAULTS.showFoodValuesHudOverlayWhenOffhand;
      this.showFoodExhaustionHudUnderlay = DEFAULTS.showFoodExhaustionHudUnderlay;
      this.showFoodHealthHudOverlay = DEFAULTS.showFoodHealthHudOverlay;
      this.showVanillaAnimationsOverlay = DEFAULTS.showVanillaAnimationsOverlay;
      this.maxHudOverlayFlashAlpha = DEFAULTS.maxHudOverlayFlashAlpha;
   }

   public static void init() {
      ConfigHolder<AutoConfigIntegration> holder = AutoConfig.register(AutoConfigIntegration.class, DummyConfigSerializer::new);
      holder.registerSaveListener((manager, data) -> {
         ModConfig.INSTANCE.maxHudOverlayFlashAlpha = data.maxHudOverlayFlashAlpha;
         ModConfig.INSTANCE.showFoodHealthHudOverlay = data.showFoodHealthHudOverlay;
         ModConfig.INSTANCE.showFoodExhaustionHudUnderlay = data.showFoodExhaustionHudUnderlay;
         ModConfig.INSTANCE.showFoodValuesInTooltip = data.showFoodValuesInTooltip;
         ModConfig.INSTANCE.showFoodValuesHudOverlay = data.showFoodValuesHudOverlay;
         ModConfig.INSTANCE.showFoodValuesInTooltipAlways = data.showFoodValuesInTooltipAlways;
         ModConfig.INSTANCE.showSaturationHudOverlay = data.showSaturationHudOverlay;
         ModConfig.INSTANCE.showVanillaAnimationsOverlay = data.showVanillaAnimationsOverlay;
         ModConfig.INSTANCE.showFoodValuesHudOverlayWhenOffhand = data.showFoodValuesHudOverlayWhenOffhand;

         try {
            ModConfig.INSTANCE.save();
            return InteractionResult.SUCCESS;
         } catch (IOException e) {
            throw new RuntimeException(e);
         }
      });
      holder.registerLoadListener((manager, data) -> {
         data.maxHudOverlayFlashAlpha = ModConfig.INSTANCE.maxHudOverlayFlashAlpha;
         data.showFoodHealthHudOverlay = ModConfig.INSTANCE.showFoodHealthHudOverlay;
         data.showFoodExhaustionHudUnderlay = ModConfig.INSTANCE.showFoodExhaustionHudUnderlay;
         data.showFoodValuesInTooltip = ModConfig.INSTANCE.showFoodValuesInTooltip;
         data.showFoodValuesHudOverlay = ModConfig.INSTANCE.showFoodValuesHudOverlay;
         data.showFoodValuesInTooltipAlways = ModConfig.INSTANCE.showFoodValuesInTooltipAlways;
         data.showSaturationHudOverlay = ModConfig.INSTANCE.showSaturationHudOverlay;
         data.showVanillaAnimationsOverlay = ModConfig.INSTANCE.showVanillaAnimationsOverlay;
         data.showFoodValuesHudOverlayWhenOffhand = ModConfig.INSTANCE.showFoodValuesHudOverlayWhenOffhand;
         return InteractionResult.SUCCESS;
      });
      holder.load();
   }
}
