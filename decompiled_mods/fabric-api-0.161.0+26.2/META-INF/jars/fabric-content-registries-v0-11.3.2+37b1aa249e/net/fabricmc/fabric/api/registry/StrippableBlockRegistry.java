package net.fabricmc.fabric.api.registry;

import net.fabricmc.fabric.impl.content.registry.StrippableBlockRegistryImpl;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import org.jspecify.annotations.Nullable;

public final class StrippableBlockRegistry {
   private StrippableBlockRegistry() {
   }

   public static void register(Block input, Block stripped) {
      StrippableBlockRegistry.StrippingTransformer transformer;
      if (input.defaultBlockState().hasProperty(BlockStateProperties.AXIS) && stripped.defaultBlockState().hasProperty(BlockStateProperties.AXIS)) {
         transformer = StrippableBlockRegistry.StrippingTransformer.VANILLA;
      } else {
         transformer = StrippableBlockRegistry.StrippingTransformer.DEFAULT_STATE;
      }

      StrippableBlockRegistryImpl.register(input, stripped, transformer);
   }

   public static void registerCopyState(Block input, Block stripped) {
      StrippableBlockRegistryImpl.register(input, stripped, StrippableBlockRegistry.StrippingTransformer.COPY);
   }

   public static void register(Block input, Block stripped, StrippableBlockRegistry.StrippingTransformer transformer) {
      StrippableBlockRegistryImpl.register(input, stripped, transformer);
   }

   public static @Nullable BlockState getStrippedBlockState(BlockState blockState) {
      return StrippableBlockRegistryImpl.getStrippedBlockState(blockState);
   }

   public interface StrippingTransformer {
      StrippableBlockRegistry.StrippingTransformer DEFAULT_STATE = (strippedBlock, originalState) -> strippedBlock.defaultBlockState();
      StrippableBlockRegistry.StrippingTransformer VANILLA = (strippedBlock, originalState) -> (BlockState)strippedBlock.defaultBlockState()
         .trySetValue(BlockStateProperties.AXIS, (Axis)originalState.getValueOrElse(BlockStateProperties.AXIS, Axis.Y));
      StrippableBlockRegistry.StrippingTransformer COPY = Block::withPropertiesOf;

      @Nullable BlockState getStrippedBlockState(Block var1, BlockState var2);

      static StrippableBlockRegistry.StrippingTransformer copyOf(Property<?>... properties) {
         if (properties.length == 0) {
            return DEFAULT_STATE;
         } else {
            return properties.length == 1 && properties[0] == BlockStateProperties.AXIS ? VANILLA : (strippedBlock, originalState) -> {
               BlockState state = strippedBlock.defaultBlockState();

               for (Property property : properties) {
                  if (originalState.hasProperty(property)) {
                     state = (BlockState)state.trySetValue(property, originalState.getValue(property));
                  }
               }

               return state;
            };
         }
      }
   }
}
