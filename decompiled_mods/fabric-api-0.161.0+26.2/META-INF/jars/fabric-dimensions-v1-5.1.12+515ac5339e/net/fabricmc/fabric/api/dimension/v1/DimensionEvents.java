package net.fabricmc.fabric.api.dimension.v1;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.world.attribute.EnvironmentAttributeMap.Builder;
import net.minecraft.world.level.dimension.DimensionType;

public class DimensionEvents {
   public static final Event<DimensionEvents.ModifyAttributes> MODIFY_ATTRIBUTES = EventFactory.createArrayBacked(
      DimensionEvents.ModifyAttributes.class, listeners -> (dimension, attributes, registries) -> {
         for (DimensionEvents.ModifyAttributes listener : listeners) {
            listener.modifyDimensionAttributes(dimension, attributes, registries);
         }
      }
   );

   @FunctionalInterface
   public interface ModifyAttributes {
      void modifyDimensionAttributes(Holder<DimensionType> var1, Builder var2, Provider var3);
   }
}
