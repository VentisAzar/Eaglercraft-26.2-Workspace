package com.geckolib.platform;

import com.geckolib.service.GeckoLibClient;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.resources.model.EquipmentClientInfo.LayerType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;

public class GeckoLibClientFabric implements GeckoLibClient {
   @Override
   public <S extends HumanoidRenderState> Model<?> getArmorModelForItem(
      S renderState, ItemStack stack, EquipmentSlot slot, LayerType type, HumanoidModel<S> defaultModel
   ) {
      return defaultModel;
   }

   @Override
   public int getDyedItemColor(ItemStack itemStack, int defaultColor) {
      return DyedItemColor.getOrDefault(itemStack, defaultColor);
   }
}
