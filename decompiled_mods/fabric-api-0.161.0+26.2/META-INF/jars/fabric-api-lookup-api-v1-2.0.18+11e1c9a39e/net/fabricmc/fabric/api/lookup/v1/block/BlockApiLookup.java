package net.fabricmc.fabric.api.lookup.v1.block;

import java.util.function.BiFunction;
import net.fabricmc.fabric.impl.lookup.block.BlockApiLookupImpl;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.ApiStatus.NonExtendable;
import org.jspecify.annotations.Nullable;

@NonExtendable
public interface BlockApiLookup<A, C> {
   static <A, C> BlockApiLookup<A, C> get(Identifier lookupId, Class<A> apiClass, Class<C> contextClass) {
      return BlockApiLookupImpl.get(lookupId, apiClass, contextClass);
   }

   default @Nullable A find(Level level, BlockPos pos, C context) {
      return this.find(level, pos, null, null, context);
   }

   @Nullable A find(Level var1, BlockPos var2, @Nullable BlockState var3, @Nullable BlockEntity var4, C var5);

   void registerSelf(BlockEntityType<?>... var1);

   void registerForBlocks(BlockApiLookup.BlockApiProvider<A, C> var1, Block... var2);

   default <T extends BlockEntity> void registerForBlockEntity(BiFunction<? super T, C, @Nullable A> provider, BlockEntityType<T> blockEntityType) {
      this.registerForBlockEntities((blockEntity, context) -> provider.apply((T)blockEntity, context), blockEntityType);
   }

   void registerForBlockEntities(BlockApiLookup.BlockEntityApiProvider<A, C> var1, BlockEntityType<?>... var2);

   void registerFallback(BlockApiLookup.BlockApiProvider<A, C> var1);

   Identifier getId();

   Class<A> apiClass();

   Class<C> contextClass();

   BlockApiLookup.@Nullable BlockApiProvider<A, C> getProvider(Block var1);

   @FunctionalInterface
   interface BlockApiProvider<A, C> {
      @Nullable A find(Level var1, BlockPos var2, BlockState var3, @Nullable BlockEntity var4, C var5);
   }

   @FunctionalInterface
   interface BlockEntityApiProvider<A, C> {
      @Nullable A find(BlockEntity var1, C var2);
   }
}
