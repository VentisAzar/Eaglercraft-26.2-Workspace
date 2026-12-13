package com.crispytwig.naturalist.world.item;

import com.crispytwig.naturalist.Naturalist;
import com.crispytwig.naturalist.registry.NaturalistRegistry;
import com.crispytwig.naturalist.registry.NaturalistSoundEvents;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ProblemReporter.ScopedCollector;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntitySpawnRequest;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.TagValueOutput;
import org.jetbrains.annotations.NotNull;

public class KnapsackItem extends Item {
   public KnapsackItem(Properties properties) {
      super(properties);
   }

   private static CompoundTag entityTag(ItemStack stack) {
      return ((CustomData)stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag();
   }

   public static boolean isFilled(ItemStack stack) {
      return entityTag(stack).contains("id");
   }

   private static void giveOrDrop(Player player, ItemStack stack) {
      if (!player.getInventory().add(stack) && !stack.isEmpty()) {
         ItemEntity item = new ItemEntity(player.level(), player.getX(), player.getY(), player.getZ(), stack);
         item.setNoPickUpDelay();
         item.setTarget(player.getUUID());
         player.level().addFreshEntity(item);
      }
   }

   public static boolean isCapturable(@NotNull LivingEntity target) {
      if (!(target instanceof Mob) || !target.isAlive() || target.isPassenger()) {
         return false;
      } else {
         return target instanceof AgeableMob ageable ? ageable.getAge() < 0 : target.isBaby();
      }
   }

   @NotNull
   public InteractionResult interactLivingEntity(@NotNull ItemStack stack, @NotNull Player player, @NotNull LivingEntity target, @NotNull InteractionHand hand) {
      if (isFilled(stack) || !isCapturable(target)) {
         return InteractionResult.PASS;
      }

      if (player.level().isClientSide()) {
         return InteractionResult.SUCCESS;
      }

      Mob mob = (Mob)target;
      ScopedCollector reporter = new ScopedCollector(mob.problemPath(), Naturalist.LOGGER);

      CompoundTag entityTag;
      try {
         TagValueOutput output = TagValueOutput.createWithContext(reporter, mob.registryAccess());
         mob.save(output);
         entityTag = output.buildResult();
      } catch (Throwable var11) {
         try {
            reporter.close();
         } catch (Throwable var10) {
            var11.addSuppressed(var10);
         }

         throw var11;
      }

      reporter.close();
      ItemStack filled = new ItemStack((ItemLike)NaturalistRegistry.KNAPSACK.get());
      filled.set(DataComponents.CUSTOM_DATA, CustomData.of(entityTag));
      BugNetItem.swing(player.level(), player);
      BugNetItem.playCaughtEffects(player.level(), mob);
      mob.discard();
      player.swing(hand);
      player.level().playSound(null, player.getX(), player.getY(), player.getZ(), NaturalistSoundEvents.KNAPSACK_PICKUP.get(), SoundSource.NEUTRAL, 0.6F, 1.0F);
      if (stack.getCount() <= 1) {
         player.setItemInHand(hand, filled);
      } else {
         stack.shrink(1);
         giveOrDrop(player, filled);
      }

      return InteractionResult.SUCCESS;
   }

   @NotNull
   public InteractionResult useOn(@NotNull UseOnContext context) {
      Level level = context.getLevel();
      ItemStack stack = context.getItemInHand();
      CompoundTag tag = entityTag(stack);
      if (!tag.contains("id")) {
         return InteractionResult.PASS;
      }

      if (level instanceof ServerLevel serverLevel) {
         BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
         Entity entity = EntityType.loadEntityRecursive(tag, serverLevel, new EntitySpawnRequest(EntitySpawnReason.LOAD, false), e -> {
            e.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, e.getYRot(), e.getXRot());
            return e;
         });
         if (entity != null) {
            serverLevel.addFreshEntity(entity);
         }

         level.playSound(null, pos, NaturalistSoundEvents.KNAPSACK_PLACE.get(), SoundSource.NEUTRAL, 0.6F, 1.0F);
         Player player = context.getPlayer();
         ItemStack empty = new ItemStack((ItemLike)NaturalistRegistry.KNAPSACK.get());
         if (player != null) {
            if (stack.getCount() <= 1) {
               player.setItemInHand(context.getHand(), empty);
            } else {
               stack.shrink(1);
               giveOrDrop(player, empty);
            }
         } else {
            stack.shrink(1);
         }
      }

      return InteractionResult.SUCCESS;
   }

   public void appendHoverText(
      @NotNull ItemStack stack,
      @NotNull TooltipContext context,
      @NotNull TooltipDisplay display,
      @NotNull Consumer<Component> tooltip,
      @NotNull TooltipFlag flag
   ) {
      CompoundTag tag = entityTag(stack);
      if (tag.contains("id")) {
         Component label = null;
         if (context.registries() != null) {
            label = (Component)tag.read("CustomName", ComponentSerialization.CODEC, context.registries().createSerializationContext(NbtOps.INSTANCE))
               .orElse(null);
         }

         if (label == null) {
            label = tag.getString("id")
               .map(Identifier::tryParse)
               .flatMap(BuiltInRegistries.ENTITY_TYPE::getOptional)
               .<Component>map(EntityType::getDescription)
               .orElse(null);
         }

         if (label != null) {
            tooltip.accept(label.copy().withStyle(ChatFormatting.GRAY));
         }
      }
   }
}
