package com.geckolib.model;

import com.geckolib.animatable.GeoAnimatable;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

public class DefaultedEntityGeoModel<T extends GeoAnimatable> extends DefaultedGeoModel<T> {
   public <E extends Entity & GeoAnimatable> DefaultedEntityGeoModel(EntityType<E> entityType) {
      this(BuiltInRegistries.ENTITY_TYPE.getKey(entityType));
   }

   public DefaultedEntityGeoModel(Identifier assetSubpath) {
      super(assetSubpath);
   }

   @Override
   protected String subtype() {
      return "entity";
   }

   public DefaultedEntityGeoModel<T> withAltModel(Identifier altPath) {
      return (DefaultedEntityGeoModel<T>)super.withAltModel(altPath);
   }

   public DefaultedEntityGeoModel<T> withAltAnimations(Identifier altPath) {
      return (DefaultedEntityGeoModel<T>)super.withAltAnimations(altPath);
   }

   public DefaultedEntityGeoModel<T> withAltTexture(Identifier altPath) {
      return (DefaultedEntityGeoModel<T>)super.withAltTexture(altPath);
   }
}
