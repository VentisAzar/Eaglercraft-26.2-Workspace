package com.geckolib.animatable.client;

import com.geckolib.animatable.GeoItem;
import com.geckolib.renderer.GeoArmorRenderer;
import com.geckolib.renderer.GeoItemRenderer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public interface GeoRenderProvider {
   GeoRenderProvider DEFAULT = new GeoRenderProvider() {};

   static GeoRenderProvider of(ItemStack itemStack) {
      return of(itemStack.getItem());
   }

   static GeoRenderProvider of(Item item) {
      return item instanceof GeoItem geoItem ? (GeoRenderProvider)geoItem.getRenderProvider() : DEFAULT;
   }

   default @Nullable GeoItemRenderer<?> getGeoItemRenderer() {
      return null;
   }

   default @Nullable GeoArmorRenderer<?, ?> getGeoArmorRenderer(ItemStack itemStack, EquipmentSlot equipmentSlot) {
      return null;
   }
}
