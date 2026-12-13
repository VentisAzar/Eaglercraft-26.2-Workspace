package net.caffeinemc.mods.sodium.client.services;

import java.util.List;
import net.caffeinemc.mods.sodium.client.model.color.ColorProvider;
import net.caffeinemc.mods.sodium.client.render.helper.ListStorage;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jspecify.annotations.Nullable;

public interface PlatformModelAccess {
   PlatformModelAccess INSTANCE = Services.load(PlatformModelAccess.class);

   static PlatformModelAccess getInstance() {
      return INSTANCE;
   }

   List<BakedQuad> getQuads(BlockAndTintGetter var1, BlockPos var2, BlockStateModelPart var3, BlockState var4, Direction var5, RandomSource var6);

   SodiumModelDataContainer getModelDataContainer(Level var1, SectionPos var2);

   @Internal
   SodiumModelData getEmptyModelData();

   List<BlockStateModelPart> collectPartsOf(
      BlockStateModel var1, BlockAndTintGetter var2, BlockPos var3, BlockState var4, RandomSource var5, @Nullable ListStorage var6
   );

   @Nullable ColorProvider<BlockState> createMutableColorProvider();
}
