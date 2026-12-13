package net.caffeinemc.mods.lithium.mixin.world.explosions.block_raycast;

import it.unimi.dsi.fastutil.HashCommon;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import net.caffeinemc.mods.lithium.common.explosion.DirectMappedExplosionBlockCache;
import net.caffeinemc.mods.lithium.common.explosion.LithiumExplosion;
import net.caffeinemc.mods.lithium.common.util.Pos;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.level.Explosion.BlockInteraction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerExplosion.class)
public abstract class ServerExplosionMixin implements LithiumExplosion {
   @Unique
   private static final HashSet<?> DUMMY_HASHSET = new HashSet(0);
   @Unique
   private static final int DIRECT_CACHE_BITS = 9;
   @Unique
   private static final int DIRECT_CACHE_SIZE = 512;
   @Unique
   private static final int DIRECT_CACHE_MASK = 511;
   @Unique
   private static final ThreadLocal<DirectMappedExplosionBlockCache> BLOCK_CACHE_TL = ThreadLocal.withInitial(() -> new DirectMappedExplosionBlockCache(512));
   @Shadow
   @Final
   private float radius;
   @Shadow
   @Final
   private ServerLevel level;
   @Shadow
   @Final
   private ExplosionDamageCalculator damageCalculator;
   @Shadow
   @Final
   private Vec3 center;
   @Unique
   private final MutableBlockPos cachedPos = new MutableBlockPos();
   @Unique
   private int prevChunkX = Integer.MIN_VALUE;
   @Unique
   private int prevChunkZ = Integer.MIN_VALUE;
   @Unique
   private ChunkAccess prevChunk;
   @Unique
   private LongOpenHashSet explodedAirPositions;
   @Unique
   private long[] directMappedTags;
   @Unique
   private BlockState[] directMappedStates;
   @Unique
   private float[] directMappedResistances;
   @Unique
   private int bottomY;
   @Unique
   private int topY;
   @Unique
   private byte skipAirBlocks;

   @Inject(
      method = "<init>(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/damagesource/DamageSource;Lnet/minecraft/world/level/ExplosionDamageCalculator;Lnet/minecraft/world/phys/Vec3;FZLnet/minecraft/world/level/Explosion$BlockInteraction;)V",
      at = @At("RETURN")
   )
   private void init(
      ServerLevel serverLevel,
      Entity entity,
      DamageSource damageSource,
      ExplosionDamageCalculator explosionDamageCalculator,
      Vec3 vec3,
      float f,
      boolean bl,
      BlockInteraction blockInteraction,
      CallbackInfo ci
   ) {
      this.bottomY = this.level.getMinY();
      this.topY = this.level.getMaxY();
   }

   @Override
   public void lithium$setSkipAir() {
      this.skipAirBlocks = 1;
   }

   @Override
   public boolean lithium$isSkippingAir() {
      return this.skipAirBlocks != 0;
   }

   @Override
   public void lithium$setSkipAirWithoutCounting() {
      if (this.lithium$isSkippingAir()) {
         this.skipAirBlocks = 2;
      }
   }

   @Unique
   private void initCaches() {
      DirectMappedExplosionBlockCache arrays = BLOCK_CACHE_TL.get();
      this.directMappedTags = arrays.directMappedTags();
      Arrays.fill(this.directMappedTags, Long.MIN_VALUE);
      this.directMappedStates = arrays.directMappedStates();
      this.directMappedResistances = arrays.directMappedResistances();
      if (this.skipAirBlocks == 1) {
         this.explodedAirPositions = new LongOpenHashSet();
      }
   }

   @Unique
   private static int posToCacheIndex(long posLong) {
      return (int)HashCommon.mix(posLong) & 511;
   }

   @Unique
   private void cacheBlock(long posLong, BlockState blockState, float totalResistance) {
      int index = posToCacheIndex(posLong);
      this.directMappedTags[index] = posLong;
      this.directMappedResistances[index] = totalResistance;
      this.directMappedStates[index] = blockState;
   }

   @Unique
   private int getCacheHitIndex(long posLong) {
      int index = posToCacheIndex(posLong);
      return this.directMappedTags[index] == posLong ? index : -1;
   }

   @Redirect(method = "calculateExplodedPositions", at = @At(value = "NEW", target = "()Ljava/util/HashSet;", remap = false))
   public HashSet<BlockPos> skipNewHashSet() {
      return (HashSet<BlockPos>)DUMMY_HASHSET;
   }

   @ModifyConstant(method = "calculateExplodedPositions", constant = @Constant(intValue = 16, ordinal = 1))
   public int skipLoop(int prevValue) {
      return 0;
   }

   @Redirect(method = "explode", at = @At(value = "INVOKE", target = "Ljava/util/List;size()I"))
   private int getExplodedPositionCount(List<?> instance) {
      return this.explodedAirPositions != null ? this.explodedAirPositions.size() + instance.size() : instance.size();
   }

   @Inject(method = "calculateExplodedPositions", at = @At("RETURN"))
   public void collectBlocks(CallbackInfoReturnable<List<BlockPos>> cir) {
      this.initCaches();
      LongOpenHashSet touched = new LongOpenHashSet(0);
      RandomSource random = this.level.getRandom();

      for (int rayX = 0; rayX < 16; rayX++) {
         boolean xPlane = rayX == 0 || rayX == 15;
         double vecX = rayX / 15.0F * 2.0F - 1.0F;

         for (int rayY = 0; rayY < 16; rayY++) {
            boolean yPlane = rayY == 0 || rayY == 15;
            double vecY = rayY / 15.0F * 2.0F - 1.0F;
            int zIncrement = !xPlane && !yPlane ? 15 : 1;

            for (int rayZ = 0; rayZ < 16; rayZ += zIncrement) {
               double vecZ = rayZ / 15.0F * 2.0F - 1.0F;
               this.performRayCast(random, vecX, vecY, vecZ, touched);
            }
         }
      }

      List<BlockPos> affectedBlocks = (List<BlockPos>)cir.getReturnValue();
      LongIterator it = touched.iterator();

      while (it.hasNext()) {
         affectedBlocks.add(BlockPos.of(it.nextLong()));
      }
   }

   @Unique
   private void performRayCast(RandomSource random, double vecX, double vecY, double vecZ, LongOpenHashSet touched) {
      double dist = Math.sqrt(vecX * vecX + vecY * vecY + vecZ * vecZ);
      double normX = vecX / dist * 0.3;
      double normY = vecY / dist * 0.3;
      double normZ = vecZ / dist * 0.3;
      float strength = this.radius * (0.7F + random.nextFloat() * 0.6F);
      double stepX = this.center.x();
      double stepY = this.center.y();
      double stepZ = this.center.z();
      int prevX = Integer.MIN_VALUE;
      int prevY = Integer.MIN_VALUE;
      int prevZ = Integer.MIN_VALUE;
      float prevResistance = 0.0F;
      int boundMinY = this.bottomY;
      int boundMaxY = this.topY;

      while (strength > 0.0F) {
         int blockX = Mth.floor(stepX);
         int blockY = Mth.floor(stepY);
         int blockZ = Mth.floor(stepZ);
         float resistance;
         if (prevX == blockX && prevY == blockY && prevZ == blockZ) {
            resistance = prevResistance;
         } else {
            if (blockY < boundMinY || blockY > boundMaxY || blockX < -30000000 || blockZ < -30000000 || blockX >= 30000000 || blockZ >= 30000000) {
               return;
            }

            resistance = this.traverseBlock(strength, blockX, blockY, blockZ, touched);
            prevX = blockX;
            prevY = blockY;
            prevZ = blockZ;
            prevResistance = resistance;
         }

         strength -= resistance;
         strength -= 0.22500001F;
         stepX += normX;
         stepY += normY;
         stepZ += normZ;
      }
   }

   @Unique
   private float traverseBlock(float strength, int blockX, int blockY, int blockZ, LongOpenHashSet touched) {
      long posLong = BlockPos.asLong(blockX, blockY, blockZ);
      int index = this.getCacheHitIndex(posLong);
      if (index >= 0) {
         float cachedResistance = this.directMappedResistances[index];
         this.tryMarkBlockForDestruction(strength, cachedResistance, posLong, this.directMappedStates[index], blockX, blockY, blockZ, touched);
         return cachedResistance;
      }

      BlockPos pos = this.cachedPos.set(blockX, blockY, blockZ);
      int chunkX = Pos.ChunkCoord.fromBlockCoord(blockX);
      int chunkZ = Pos.ChunkCoord.fromBlockCoord(blockZ);
      if (this.prevChunkX != chunkX || this.prevChunkZ != chunkZ) {
         this.prevChunk = this.level.getChunk(chunkX, chunkZ);
         this.prevChunkX = chunkX;
         this.prevChunkZ = chunkZ;
      }

      BlockState blockState;
      float totalResistance;
      Optional<Float> blastResistance;
      label26: {
         ChunkAccess chunk = this.prevChunk;
         blockState = Blocks.AIR.defaultBlockState();
         totalResistance = 0.0F;
         if (chunk != null) {
            LevelChunkSection section = chunk.getSections()[SectionPos.blockToSectionCoord(blockY) - SectionPos.blockToSectionCoord(this.bottomY)];
            if (section != null && !section.hasOnlyAir()) {
               blockState = section.getBlockState(blockX & 15, blockY & 15, blockZ & 15);
               if (blockState.getBlock() != Blocks.AIR) {
                  FluidState fluidState = blockState.getFluidState();
                  blastResistance = this.damageCalculator.getBlockExplosionResistance((Explosion)this, this.level, pos, blockState, fluidState);
                  break label26;
               }
            }
         }

         blastResistance = this.damageCalculator
            .getBlockExplosionResistance((Explosion)this, this.level, pos, Blocks.AIR.defaultBlockState(), Fluids.EMPTY.defaultFluidState());
      }

      if (blastResistance.isPresent()) {
         totalResistance = (blastResistance.get() + 0.3F) * 0.3F;
      }

      this.cacheBlock(posLong, blockState, totalResistance);
      this.tryMarkBlockForDestruction(strength, totalResistance, posLong, blockState, blockX, blockY, blockZ, touched);
      return totalResistance;
   }

   @Unique
   private void tryMarkBlockForDestruction(
      float strength, float totalResistance, long posLong, BlockState blockState, int blockX, int blockY, int blockZ, LongOpenHashSet touched
   ) {
      float reducedStrength = strength - totalResistance;
      if (reducedStrength > 0.0F) {
         if (this.skipAirBlocks != 0 && blockState.isAir()) {
            if (this.explodedAirPositions != null) {
               this.explodedAirPositions.add(posLong);
            }

            return;
         }

         BlockPos pos = this.cachedPos.set(blockX, blockY, blockZ);
         if (this.damageCalculator.shouldBlockExplode((Explosion)this, this.level, pos, blockState, reducedStrength)) {
            touched.add(posLong);
         }
      }
   }
}
