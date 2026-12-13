package com.seibel.distanthorizons.common.wrappers.block;

import com.seibel.distanthorizons.common.wrappers.McObjectConverter;
import com.seibel.distanthorizons.core.enums.EDhDirection;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.locks.ReentrantLock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class QuadWrapper {
   private static final Minecraft MC = Minecraft.getInstance();
   private static final RandomSource RANDOM = RandomSource.create();
   private static final ReentrantLock GETTER_LOCK = new ReentrantLock();

   @Nullable
   public static List<BakedQuad> getUnculledQuads(BlockState blockState) throws Exception {
      return getQuadsForDirection(blockState, null);
   }

   @Nullable
   public static List<BakedQuad> getQuadsForDirection(BlockState blockState, @Nullable EDhDirection dhDirection) throws Exception {
      return getQuadsForDirection(blockState, dhDirection, null);
   }

   @Nullable
   public static List<BakedQuad> getQuadsForDirection(
      BlockState blockState, @Nullable EDhDirection dhDirection, @Nullable Set<BakedQuad> quadsWithoutAmbientOcclusion
   ) throws Exception {
      GETTER_LOCK.lock();

      try {
         Direction direction = McObjectConverter.convert(dhDirection);
         List<BlockStateModelPart> blockModelPartList = new ArrayList<>();
         MC.getModelManager().getBlockStateModelSet().get(blockState).collectParts(RANDOM, blockModelPartList);
         List<BakedQuad> quads = new ArrayList<>();

         for (int i = 0; i < blockModelPartList.size(); i++) {
            List<BakedQuad> partQuads = blockModelPartList.get(i).getQuads(direction);
            quads.addAll(partQuads);
            if (quadsWithoutAmbientOcclusion != null && !blockModelPartList.get(i).useAmbientOcclusion()) {
               quadsWithoutAmbientOcclusion.addAll(partQuads);
            }
         }

         return quads;
      } finally {
         GETTER_LOCK.unlock();
      }
   }
}
