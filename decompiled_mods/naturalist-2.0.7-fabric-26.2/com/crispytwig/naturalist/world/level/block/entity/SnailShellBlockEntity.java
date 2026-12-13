package com.crispytwig.naturalist.world.level.block.entity;

import com.crispytwig.naturalist.registry.NaturalistBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SnailShellBlockEntity extends BlockEntity {
   private ItemStack flower = ItemStack.EMPTY;

   public SnailShellBlockEntity(BlockPos pos, BlockState state) {
      super(NaturalistBlockEntities.SNAIL_SHELL.get(), pos, state);
   }

   public ItemStack getFlower() {
      return this.flower;
   }

   public void setFlower(ItemStack stack) {
      this.flower = stack;
      this.setChanged();
      if (this.level != null) {
         this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
      }
   }

   protected void saveAdditional(@NotNull ValueOutput output) {
      super.saveAdditional(output);
      if (!this.flower.isEmpty()) {
         output.store("Flower", ItemStack.CODEC, this.flower);
      }
   }

   protected void loadAdditional(@NotNull ValueInput input) {
      super.loadAdditional(input);
      this.flower = input.read("Flower", ItemStack.CODEC).orElse(ItemStack.EMPTY);
   }

   @NotNull
   public CompoundTag getUpdateTag(@NotNull Provider registries) {
      return this.saveCustomOnly(registries);
   }

   @Nullable
   public Packet<ClientGamePacketListener> getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }
}
