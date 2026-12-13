package net.fabricmc.fabric.api.transfer.v1.item;

import java.util.List;
import net.fabricmc.fabric.api.lookup.v1.block.BlockApiLookup;
import net.fabricmc.fabric.api.lookup.v1.item.ItemApiLookup;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.storage.SlottedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.CombinedSlottedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SidedStorageBlockEntity;
import net.fabricmc.fabric.impl.transfer.item.BundleContentsStorage;
import net.fabricmc.fabric.impl.transfer.item.ComposterWrapper;
import net.fabricmc.fabric.impl.transfer.item.ItemContainerContentsStorage;
import net.fabricmc.fabric.mixin.transfer.CompoundContainerAccessor;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.WorldlyContainerHolder;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import org.jspecify.annotations.Nullable;

public final class ItemStorage {
   public static final BlockApiLookup<Storage<ItemVariant>, @Nullable Direction> SIDED = BlockApiLookup.get(
      Identifier.fromNamespaceAndPath("fabric", "sided_item_storage"), Storage.asClass(), Direction.class
   );
   public static final ItemApiLookup<Storage<ItemVariant>, ContainerItemContext> ITEM = ItemApiLookup.get(
      Identifier.fromNamespaceAndPath("fabric", "item_storage"), Storage.asClass(), ContainerItemContext.class
   );

   private ItemStorage() {
   }

   static {
      SIDED.registerForBlocks((level, pos, state, blockEntity, direction) -> ComposterWrapper.get(level, pos, direction), new Block[]{Blocks.COMPOSTER});
      SIDED.registerFallback(
         (level, pos, state, blockEntity, direction) -> blockEntity instanceof SidedStorageBlockEntity sidedStorageBlockEntity
            ? sidedStorageBlockEntity.getItemStorage(direction)
            : null
      );
      SIDED.registerFallback((level, pos, state, blockEntity, direction) -> {
         Container containerToWrap = null;
         if (state.getBlock() instanceof WorldlyContainerHolder provider) {
            WorldlyContainer first = provider.getContainer(state, level, pos);
            WorldlyContainer second = provider.getContainer(state, level, pos);
            if (first == second && first != null) {
               return ContainerStorage.of(first, direction);
            }
         }

         if (blockEntity instanceof Container container) {
            if (blockEntity instanceof ChestBlockEntity && state.getBlock() instanceof ChestBlock chestBlock) {
               containerToWrap = ChestBlock.getContainer(chestBlock, state, level, pos, true);
               if (containerToWrap instanceof CompoundContainerAccessor accessor) {
                  SlottedStorage<ItemVariant> first = ContainerStorage.of(accessor.fabric_getContainer1(), direction);
                  SlottedStorage<ItemVariant> second = ContainerStorage.of(accessor.fabric_getContainer2(), direction);
                  return new CombinedSlottedStorage<>(List.of(first, second));
               }
            } else {
               containerToWrap = container;
            }
         }

         return containerToWrap != null ? ContainerStorage.of(containerToWrap, direction) : null;
      });
      ITEM.registerForItems((itemStack, context) -> new ItemContainerContentsStorage(context, 27), new ItemLike[]{Items.SHULKER_BOX});
      Items.DYED_SHULKER_BOX
         .forEach(item -> ITEM.registerForItems((itemStack, context) -> new ItemContainerContentsStorage(context, 27), new ItemLike[]{item}));
      ITEM.registerForItems((itemStack, context) -> new BundleContentsStorage(context), new ItemLike[]{Items.BUNDLE});
      Items.DYED_BUNDLE.forEach(item -> ITEM.registerForItems((itemStack, context) -> new BundleContentsStorage(context), new ItemLike[]{item}));
   }
}
