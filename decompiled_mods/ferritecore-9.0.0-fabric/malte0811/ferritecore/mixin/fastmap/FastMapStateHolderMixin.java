package malte0811.ferritecore.mixin.fastmap;

import malte0811.ferritecore.ducks.FastMapStateHolder;
import malte0811.ferritecore.fastmap.FastMap;
import malte0811.ferritecore.impl.FastMapStateHolderImpl;
import malte0811.ferritecore.mixin.config.FerriteConfig;
import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.Property;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = StateHolder.class, priority = 900)
public abstract class FastMapStateHolderMixin<O, S> implements FastMapStateHolder<S> {
   @Shadow
   @Final
   @Mutable
   private Comparable<?>[] propertyValues;
   @Shadow
   @Final
   protected O owner;
   @Unique
   private int ferritecore_globalTableIndex;
   @Unique
   private FastMap<S> ferritecore_globalTable;

   @Shadow
   public abstract boolean isSingletonState();

   @Overwrite
   private <T extends Comparable<T>, V extends T> S setValueInternal(Property<T> property, int propertyIndex, V value) {
      int valueIndex = property.getInternalIndex(value);
      if (valueIndex < 0) {
         throw new IllegalArgumentException("Cannot set property " + property + " to " + value + " on " + this.owner + ", it is not an allowed value");
      } else {
         return this.ferritecore_globalTable.with(this.ferritecore_globalTableIndex, propertyIndex, valueIndex);
      }
   }

   @Overwrite
   void initializeNeighbors(S[][] neighbors) {
      if (!this.isSingletonState()) {
         throw new UnsupportedOperationException("Neighbor arrays are replaced by FerriteCore. This function should only be called for singleton states.");
      }
   }

   @Redirect(
      method = {"getNullableValue", "lambda$getValues$0"},
      at = @At(
         value = "FIELD",
         target = "Lnet/minecraft/world/level/block/state/StateHolder;propertyValues:[Ljava/lang/Comparable;",
         opcode = 180,
         args = "array=get"
      )
   )
   private Comparable<?> redirectPropertyValueAccess(Comparable<?>[] values, int index) {
      return FastMapStateHolderImpl.getPropertyValue(values, this.ferritecore_globalTable, this.ferritecore_globalTableIndex, index);
   }

   @Override
   public void ferritecore_setStateMap(FastMap<S> stateMap, int tableIndex) {
      this.ferritecore_globalTable = stateMap;
      this.ferritecore_globalTableIndex = tableIndex;
      if (FerriteConfig.PROPERTY_MAP.isEnabled()) {
         this.propertyValues = null;
      }
   }
}
