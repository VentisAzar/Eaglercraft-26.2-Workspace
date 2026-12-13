package com.geckolib.model;

import com.geckolib.animatable.GeoAnimatable;
import java.util.Objects;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;

public class DefaultedItemGeoModel<T extends GeoAnimatable> extends DefaultedGeoModel<T> {
   public <B extends Item & GeoAnimatable> DefaultedItemGeoModel(Item item) {
      this(Objects.requireNonNull(BuiltInRegistries.ITEM.getKey(item)));
   }

   public DefaultedItemGeoModel(Identifier assetSubpath) {
      super(assetSubpath);
   }

   @Override
   protected String subtype() {
      return "item";
   }

   public DefaultedItemGeoModel<T> withAltModel(Identifier altPath) {
      return (DefaultedItemGeoModel<T>)super.withAltModel(altPath);
   }

   public DefaultedItemGeoModel<T> withAltAnimations(Identifier altPath) {
      return (DefaultedItemGeoModel<T>)super.withAltAnimations(altPath);
   }

   public DefaultedItemGeoModel<T> withAltTexture(Identifier altPath) {
      return (DefaultedItemGeoModel<T>)super.withAltTexture(altPath);
   }
}
