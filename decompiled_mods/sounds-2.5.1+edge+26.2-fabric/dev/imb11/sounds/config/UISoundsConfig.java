package dev.imb11.sounds.config;

import dev.imb11.sounds.api.config.ConfiguredSound;
import dev.imb11.sounds.api.config.DynamicConfiguredSound;
import dev.imb11.sounds.config.utils.ConfigGroup;
import dev.imb11.sounds.sound.CustomSounds;
import dev.imb11.sounds.sound.HotbarDynamicConfiguredSound;
import dev.imb11.sounds.sound.InventoryDynamicConfiguredSound;
import dev.imb11.sounds.sound.context.ScreenHandlerSoundContext;
import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.api.YetAnotherConfigLib.Builder;
import dev.isxander.yacl3.api.YetAnotherConfigLib.ConfigBackedBuilder;
import dev.isxander.yacl3.config.v2.api.SerialEntry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.inventory.AbstractContainerMenu;

public class UISoundsConfig extends ConfigGroup<UISoundsConfig> implements ConfigBackedBuilder<UISoundsConfig> {
   @SerialEntry
   public final HotbarDynamicConfiguredSound hotbarScrollSoundEffect = new HotbarDynamicConfiguredSound(
      "hotbarScroll", CustomSounds.INVENTORY_SCROLL, true, 1.8F, 0.2F, true
   );
   @SerialEntry
   public final HotbarDynamicConfiguredSound hotbarPickSoundEffect = new HotbarDynamicConfiguredSound(
      "hotbarPick", CustomSounds.INVENTORY_SCROLL, true, 1.8F, 0.2F, true
   );
   @SerialEntry
   public final DynamicConfiguredSound<AbstractContainerMenu, ScreenHandlerSoundContext> inventoryOpenSoundEffect = new DynamicConfiguredSound<>(
      "inventoryOpen", SoundEvents.UI_TOAST_IN, true, 2.0F, 0.5F, true
   );
   @SerialEntry
   public final DynamicConfiguredSound<AbstractContainerMenu, ScreenHandlerSoundContext> inventoryCloseSoundEffect = new DynamicConfiguredSound<>(
      "inventoryClose", SoundEvents.UI_TOAST_OUT, true, 2.0F, 0.5F, false
   );
   @SerialEntry
   public final ConfiguredSound inventoryScrollSoundEffect = new ConfiguredSound("inventoryScroll", CustomSounds.INVENTORY_SCROLL, true, 1.8F, 0.2F);
   @SerialEntry
   public final ConfiguredSound typingSoundEffect = new ConfiguredSound("typing", CustomSounds.INVENTORY_SCROLL, true, 1.6F, 0.4F);
   @SerialEntry
   public boolean ignoreEmptyInventorySlots = false;
   @SerialEntry
   public final InventoryDynamicConfiguredSound itemDropSoundEffect = new InventoryDynamicConfiguredSound(
      "itemDrop", CustomSounds.ITEM_DROP, true, 1.5F, 0.4F, true
   );
   @SerialEntry
   public final InventoryDynamicConfiguredSound itemCopySoundEffect = new InventoryDynamicConfiguredSound(
      "itemCopy", CustomSounds.ITEM_COPY, true, 2.0F, 0.2F, true
   );
   @SerialEntry
   public final InventoryDynamicConfiguredSound itemDeleteSoundEffect = new InventoryDynamicConfiguredSound(
      "itemDelete", CustomSounds.ITEM_DELETE, true, 1.6F, 0.2F, true
   );
   @SerialEntry
   public final InventoryDynamicConfiguredSound itemDragSoundEffect = new InventoryDynamicConfiguredSound(
      "itemDrag", CustomSounds.ITEM_PICK, true, 1.6F, 0.4F, true
   );
   @SerialEntry
   public final InventoryDynamicConfiguredSound itemClickSoundEffect = new InventoryDynamicConfiguredSound(
      "itemPick", CustomSounds.ITEM_PICK, true, 2.0F, 0.4F, true
   );
   @SerialEntry
   public boolean ignoreEmptyHotbarSlots = false;
   @SerialEntry
   public float itemSoundCooldown = 0.05F;
   @SerialEntry
   public boolean enableItemSoundCooldown = true;
   @SerialEntry
   public boolean enableDynamicItemSounds = true;

   public UISoundsConfig() {
      super(UISoundsConfig.class);
   }

   @Override
   public YetAnotherConfigLib getYACL() {
      return YetAnotherConfigLib.create(this.getHandler(), this);
   }

   @Override
   public Identifier getIcon() {
      return Identifier.fromNamespaceAndPath("sounds", "textures/gui/ui_sounds.png");
   }

   @Override
   public Component getName() {
      return Component.translatable("sounds.config.ui");
   }

   @Override
   public String getID() {
      return "ui";
   }

   public Builder build(UISoundsConfig defaults, UISoundsConfig config, Builder builder) {
      builder.title(Component.nullToEmpty("UI Sounds"));
      builder.category(
         ConfigCategory.createBuilder()
            .name(Component.translatable("sounds.config.ui.interface"))
            .option(
               SoundsConfig.HELPER
                  .get("ignoreEmptyHotbarSlots", defaults.ignoreEmptyHotbarSlots, () -> config.ignoreEmptyHotbarSlots, v -> config.ignoreEmptyHotbarSlots = v)
            )
            .group(config.hotbarScrollSoundEffect.getOptionGroup(defaults.hotbarScrollSoundEffect))
            .group(config.hotbarPickSoundEffect.getOptionGroup(defaults.hotbarPickSoundEffect))
            .group(config.inventoryOpenSoundEffect.getOptionGroup(defaults.inventoryOpenSoundEffect))
            .group(config.inventoryCloseSoundEffect.getOptionGroup(defaults.inventoryCloseSoundEffect))
            .group(config.inventoryScrollSoundEffect.getOptionGroup(defaults.inventoryScrollSoundEffect))
            .group(config.typingSoundEffect.getOptionGroup(defaults.typingSoundEffect))
            .build()
      );
      builder.category(
         ConfigCategory.createBuilder()
            .name(Component.translatable("sounds.config.ui.item_management"))
            .option(
               SoundsConfig.HELPER
                  .get(
                     "enableDynamicItemSounds", defaults.enableDynamicItemSounds, () -> config.enableDynamicItemSounds, v -> config.enableDynamicItemSounds = v
                  )
            )
            .option(
               SoundsConfig.HELPER
                  .get(
                     "ignoreEmptyInventorySlots",
                     defaults.ignoreEmptyInventorySlots,
                     () -> config.ignoreEmptyInventorySlots,
                     v -> config.ignoreEmptyInventorySlots = v
                  )
            )
            .option(
               SoundsConfig.HELPER
                  .get(
                     "enableItemSoundCooldown", defaults.enableItemSoundCooldown, () -> config.enableItemSoundCooldown, v -> config.enableItemSoundCooldown = v
                  )
            )
            .option(
               SoundsConfig.HELPER
                  .getField(
                     "itemSoundCooldown", 0.0F, Float.MAX_VALUE, defaults.itemSoundCooldown, () -> config.itemSoundCooldown, v -> config.itemSoundCooldown = v
                  )
            )
            .group(config.itemDropSoundEffect.getOptionGroup(defaults.itemDropSoundEffect))
            .group(config.itemCopySoundEffect.getOptionGroup(defaults.itemCopySoundEffect))
            .group(config.itemDeleteSoundEffect.getOptionGroup(defaults.itemDeleteSoundEffect))
            .group(config.itemDragSoundEffect.getOptionGroup(defaults.itemDragSoundEffect))
            .group(config.itemClickSoundEffect.getOptionGroup(defaults.itemClickSoundEffect))
            .build()
      );
      return builder;
   }
}
