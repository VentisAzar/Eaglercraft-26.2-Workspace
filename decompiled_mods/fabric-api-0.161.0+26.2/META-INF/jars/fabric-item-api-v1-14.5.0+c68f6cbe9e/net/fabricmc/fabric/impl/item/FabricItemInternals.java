package net.fabricmc.fabric.impl.item;

import java.util.WeakHashMap;
import net.fabricmc.fabric.api.item.v1.CustomDamageHandler;
import net.fabricmc.fabric.api.item.v1.EquipmentSlotProvider;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import org.jspecify.annotations.Nullable;

public final class FabricItemInternals {
   private static final WeakHashMap<Properties, FabricItemInternals.ExtraData> extraData = new WeakHashMap<>();

   private FabricItemInternals() {
   }

   public static FabricItemInternals.ExtraData computeExtraData(Properties properties) {
      return extraData.computeIfAbsent(properties, s -> new FabricItemInternals.ExtraData());
   }

   public static void onBuild(Properties properties, Item item) {
      FabricItemInternals.ExtraData data = extraData.get(properties);
      if (data != null) {
         ((ItemExtensions)item).fabric_setEquipmentSlotProvider(data.equipmentSlotProvider);
         ((ItemExtensions)item).fabric_setCustomDamageHandler(data.customDamageHandler);
      }
   }

   public static final class ExtraData {
      private @Nullable EquipmentSlotProvider equipmentSlotProvider;
      private @Nullable CustomDamageHandler customDamageHandler;

      public void equipmentSlot(EquipmentSlotProvider equipmentSlotProvider) {
         this.equipmentSlotProvider = equipmentSlotProvider;
      }

      public void customDamage(CustomDamageHandler handler) {
         this.customDamageHandler = handler;
      }
   }
}
