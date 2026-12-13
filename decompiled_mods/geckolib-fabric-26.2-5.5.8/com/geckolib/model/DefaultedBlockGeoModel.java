package com.geckolib.model;

import com.geckolib.animatable.GeoAnimatable;
import java.util.Objects;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class DefaultedBlockGeoModel<T extends GeoAnimatable> extends DefaultedGeoModel<T> {
   public <B extends BlockEntity & GeoAnimatable> DefaultedBlockGeoModel(BlockEntityType<B> blockEntityType) {
      this(Objects.requireNonNull(BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(blockEntityType)));
   }

   public DefaultedBlockGeoModel(Identifier assetSubpath) {
      super(assetSubpath);
   }

   @Override
   protected String subtype() {
      return "block";
   }

   public DefaultedBlockGeoModel<T> withAltModel(Identifier altPath) {
      return (DefaultedBlockGeoModel<T>)super.withAltModel(altPath);
   }

   public DefaultedBlockGeoModel<T> withAltAnimations(Identifier altPath) {
      return (DefaultedBlockGeoModel<T>)super.withAltAnimations(altPath);
   }

   public DefaultedBlockGeoModel<T> withAltTexture(Identifier altPath) {
      return (DefaultedBlockGeoModel<T>)super.withAltTexture(altPath);
   }
}
