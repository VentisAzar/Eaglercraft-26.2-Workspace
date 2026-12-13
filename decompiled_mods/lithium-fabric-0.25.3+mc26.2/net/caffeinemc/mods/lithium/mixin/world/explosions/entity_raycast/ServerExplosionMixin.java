package net.caffeinemc.mods.lithium.mixin.world.explosions.entity_raycast;

import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import java.util.function.BiFunction;
import net.caffeinemc.mods.lithium.common.explosion.DirectMappedPos2AABBsCache;
import net.caffeinemc.mods.lithium.common.explosion.ExplosionEntityRays;
import net.caffeinemc.mods.lithium.common.util.ArrayConstants;
import net.caffeinemc.mods.lithium.common.util.Pos;
import net.caffeinemc.mods.lithium.common.world.explosions.ClipContextAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerExplosion.class)
public class ServerExplosionMixin {
   @Unique
   private static final BlockHitResult MISS = BlockHitResult.miss(null, null, null);
   @Unique
   private static final BlockHitResult DUMMY_HIT = new BlockHitResult(Vec3.ZERO, Direction.NORTH, BlockPos.ZERO, false);

   @Inject(method = "getSeenPercent", at = @At("HEAD"))
   private static void createMutableContext(
      Vec3 to,
      Entity entity,
      CallbackInfoReturnable<Float> cir,
      @Share("blockHitFactory") LocalRef<BiFunction<ClipContext, BlockPos, BlockHitResult>> hitFactoryRef
   ) {
      hitFactoryRef.set(blockHitFactory(entity));
   }

   @Redirect(method = "getSeenPercent", at = @At(value = "NEW", target = "net/minecraft/world/level/ClipContext"))
   private static ClipContext reuseClipContext(Vec3 from, Vec3 to, Block block, Fluid fluid, Entity entity, @Share("context") LocalRef<ClipContext> contextRef) {
      ClipContext clipContext = (ClipContext)contextRef.get();
      if (clipContext == null) {
         clipContext = new ClipContext(from, to, block, fluid, entity);
         contextRef.set(clipContext);
      } else {
         ((ClipContextAccess)clipContext).lithium$setFrom(from);
      }

      return clipContext;
   }

   @Redirect(
      method = "getSeenPercent",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/Level;clip(Lnet/minecraft/world/level/ClipContext;)Lnet/minecraft/world/phys/BlockHitResult;"
      )
   )
   private static BlockHitResult simplifyRaycast(
      Level level, ClipContext clipContext, @Share("blockHitFactory") LocalRef<BiFunction<ClipContext, BlockPos, BlockHitResult>> hitFactoryRef
   ) {
      return (BlockHitResult)BlockGetter.traverseBlocks(clipContext.getFrom(), clipContext.getTo(), clipContext, (BiFunction)hitFactoryRef.get(), ctx -> MISS);
   }

   @Unique
   private static BiFunction<ClipContext, BlockPos, BlockHitResult> blockHitFactory(final Entity entity) {
      return new BiFunction<ClipContext, BlockPos, BlockHitResult>() {
         final Level level = entity.level();
         final DirectMappedPos2AABBsCache cache = DirectMappedPos2AABBsCache.BLOCK_CACHE_TL.get();
         int chunkX;
         int chunkZ;
         ChunkAccess chunk;

         {
            this.cache.invalidate();
            this.chunkX = Integer.MIN_VALUE;
            this.chunkZ = Integer.MIN_VALUE;
            this.chunk = null;
         }

         public BlockHitResult apply(ClipContext clipContext, BlockPos blockPos) {
            long posLong = blockPos.asLong();
            AABB[] aabbs = this.cache.getEntry(posLong);
            if (aabbs == null) {
               BlockState state = this.getBlock(this.level, blockPos);
               VoxelShape collisionShape1 = state.getCollisionShape(this.level, blockPos, ((ClipContextAccess)clipContext).lithium$getCollisionContext());
               if (collisionShape1.isEmpty()) {
                  aabbs = ArrayConstants.EMPTY_AABBS;
               } else {
                  aabbs = collisionShape1.toAabbs().toArray(AABB[]::new);
               }

               this.cache.cacheEntry(aabbs, posLong);
            }

            boolean wasHit = aabbs.length > 0 && ExplosionEntityRays.doesRayHitOffsetAABBVolumes(aabbs, blockPos, clipContext.getFrom(), clipContext.getTo());
            return wasHit ? ServerExplosionMixin.DUMMY_HIT : null;
         }

         private BlockState getBlock(LevelReader world, BlockPos blockPos) {
            if (world.isOutsideBuildHeight(blockPos.getY())) {
               return Blocks.VOID_AIR.defaultBlockState();
            }

            int chunkX = Pos.ChunkCoord.fromBlockCoord(blockPos.getX());
            int chunkZ = Pos.ChunkCoord.fromBlockCoord(blockPos.getZ());
            if (this.chunkX != chunkX || this.chunkZ != chunkZ) {
               this.chunk = world.getChunk(chunkX, chunkZ);
               this.chunkX = chunkX;
               this.chunkZ = chunkZ;
            }

            ChunkAccess chunk = this.chunk;
            if (chunk != null) {
               LevelChunkSection section = chunk.getSections()[Pos.SectionYIndex.fromBlockCoord(chunk, blockPos.getY())];
               if (section != null && !section.hasOnlyAir()) {
                  return section.getBlockState(blockPos.getX() & 15, blockPos.getY() & 15, blockPos.getZ() & 15);
               }
            }

            return Blocks.AIR.defaultBlockState();
         }
      };
   }
}
