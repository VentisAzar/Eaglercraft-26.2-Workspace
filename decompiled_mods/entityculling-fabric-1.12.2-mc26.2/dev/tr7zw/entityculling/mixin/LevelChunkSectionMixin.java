package dev.tr7zw.entityculling.mixin;

import dev.tr7zw.entityculling.EntityCullingModBase;
import dev.tr7zw.entityculling.access.ChunkSectionAccess;
import dev.tr7zw.entityculling.util.ECUtil;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LevelChunkSection.class)
public class LevelChunkSectionMixin implements ChunkSectionAccess {
   @Unique
   private volatile Object entityCulling$providerData;
   @Unique
   private volatile boolean entityCulling$Dirty = true;

   @Override
   public void ec$setProviderData(Object data) {
      this.entityCulling$providerData = data;
   }

   @Override
   public <T> T ec$getProviderData(Class<T> clazz) {
      return clazz.isInstance(this.entityCulling$providerData) ? clazz.cast(this.entityCulling$providerData) : null;
   }

   @Override
   public boolean ec$isDirty() {
      return this.entityCulling$Dirty;
   }

   @Override
   public void ec$setDirty(boolean dirty) {
      this.entityCulling$Dirty = dirty;
   }

   @Override
   public PalettedContainer<BlockState> entityCulling$getStates() {
      return this.getStates();
   }

   @Shadow
   private PalettedContainer<BlockState> getStates() {
      throw new AssertionError();
   }

   @Inject(
      method = "setBlockState(IIILnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/world/level/block/state/BlockState;",
      at = @At("RETURN"),
      require = 0
   )
   public void setBlockState(int sectionX, int sectionY, int sectionZ, BlockState state, CallbackInfoReturnable<BlockState> ci) {
      this.onSetBlockState(sectionX, sectionY, sectionZ, state);
   }

   @Inject(
      method = "setBlockState(IIILnet/minecraft/world/level/block/state/BlockState;Z)Lnet/minecraft/world/level/block/state/BlockState;",
      at = @At("RETURN"),
      require = 0
   )
   public void setBlockStateLegacy(int sectionX, int sectionY, int sectionZ, BlockState state, boolean checkThreading, CallbackInfoReturnable<BlockState> ci) {
      this.onSetBlockState(sectionX, sectionY, sectionZ, state);
   }

   @Inject(method = "recalcBlockCounts", at = @At("HEAD"))
   public void recalcBlockCounts(CallbackInfo ci) {
      this.entityCulling$Dirty = true;
      if (EntityCullingModBase.instance != null) {
         EntityCullingModBase.instance.getDataProvider().recalcBlockCounts(this);
      }
   }

   @Unique
   private void onSetBlockState(int sectionX, int sectionY, int sectionZ, BlockState state) {
      if (EntityCullingModBase.instance != null) {
         EntityCullingModBase.instance.getDataProvider().onChange(this, sectionX, sectionY, sectionZ, ECUtil.isOpaqueFullCube(state));
      }
   }
}
