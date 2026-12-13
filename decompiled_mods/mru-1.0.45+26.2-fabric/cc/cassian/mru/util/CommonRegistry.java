package cc.cassian.mru.util;

import java.util.function.Function;
import java.util.function.UnaryOperator;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder.Factory;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponentType.Builder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.references.BlockItemId;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public interface CommonRegistry {
   String namespace();

   default Identifier id(String name) {
      return CommonUtils.id(this.namespace(), name);
   }

   default BlockItemId blockItemId(String name) {
      return new BlockItemId(CommonUtils.blockKey(this.namespace(), name), CommonUtils.itemKey(this.namespace(), name));
   }

   default <T extends BlockEntity> BlockEntityType<T> registerBlockEntity(String name, Factory<T> value, Block... block) {
      return (BlockEntityType<T>)Registry.register(
         BuiltInRegistries.BLOCK_ENTITY_TYPE, this.id(name), FabricBlockEntityTypeBuilder.create(value, block).build()
      );
   }

   default <R, T extends R> T register(String name, T object, Registry<R> reg) {
      Registry.register(reg, this.id(name), object);
      return object;
   }

   default <T> DataComponentType<T> registerComponentType(String name, UnaryOperator<Builder<T>> builderOperator) {
      return this.register(name, builderOperator.apply(DataComponentType.builder()).build(), BuiltInRegistries.DATA_COMPONENT_TYPE);
   }

   default <B extends Item> B registerItem(String name, B item) {
      return this.register(name, item, BuiltInRegistries.ITEM);
   }

   default <B extends Block> B registerBlock(String name, B block) {
      return this.register(name, block, BuiltInRegistries.BLOCK);
   }

   default ItemLikeEntry<Block> registerBlockItemEntry(String name, Function<Properties, Block> blockFactory, Properties properties) {
      Identifier id = this.id(name);
      ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, id);
      Block block = blockFactory.apply(properties.setId(blockKey));
      ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id);
      BlockItem blockItem = new BlockItem(block, new net.minecraft.world.item.Item.Properties().setId(itemKey).useBlockDescriptionPrefix());
      Registry.register(BuiltInRegistries.ITEM, itemKey, blockItem);
      return new ItemLikeEntry(id, (Block)Registry.register(BuiltInRegistries.BLOCK, id, block));
   }

   default <B extends Block> ItemLikeEntry<B> registerBlockEntry(String name, B block) {
      return new ItemLikeEntry(this.id(name), (Block)this.register(name, block, BuiltInRegistries.BLOCK));
   }

   default <B extends Block> ItemLikeEntry<B> registerBlockEntry(String name, Function<Properties, B> blockFactory, Properties properties) {
      B block = (B)blockFactory.apply(properties.setId(ResourceKey.create(Registries.BLOCK, this.id(name))));
      return new ItemLikeEntry(this.id(name), (Block)this.register(name, block, BuiltInRegistries.BLOCK));
   }

   default <B extends Item> ItemLikeEntry<B> registerItemEntry(
      String name, Function<net.minecraft.world.item.Item.Properties, B> itemFactory, net.minecraft.world.item.Item.Properties properties
   ) {
      B item = (B)itemFactory.apply(properties.setId(ResourceKey.create(Registries.ITEM, this.id(name))));
      return new ItemLikeEntry(this.id(name), (Item)this.register(name, item, BuiltInRegistries.ITEM));
   }

   default <B extends Item> ItemLikeEntry<B> registerItemEntry(String name, B item) {
      return new ItemLikeEntry(this.id(name), (Item)this.register(name, item, BuiltInRegistries.ITEM));
   }

   default <T extends EntityType<?>> T registerEntity(String name, T entity) {
      return this.register(name, entity, BuiltInRegistries.ENTITY_TYPE);
   }

   default SoundEvent registerSoundEvent(String name, SoundEvent soundEvent) {
      return this.register(name, soundEvent, BuiltInRegistries.SOUND_EVENT);
   }

   default SoundEvent registerSoundEvent(String name) {
      return this.registerSoundEvent(name, SoundEvent.createVariableRangeEvent(this.id(name)));
   }

   default Holder<MobEffect> registerMobEffect(String name, MobEffect effect) {
      return Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, this.id(name), effect);
   }

   default <B extends RecipeSerializer<?>> B registerRecipeSerializer(String name, B supplier) {
      return this.register(name, supplier, BuiltInRegistries.RECIPE_SERIALIZER);
   }

   default <T extends Recipe<?>> RecipeType<T> registerRecipeType(final String name) {
      return (RecipeType<T>)Registry.register(BuiltInRegistries.RECIPE_TYPE, this.id(name), new RecipeType<T>() {
         @Override
         public String toString() {
            return CommonRegistry.this.namespace() + ":" + name;
         }
      });
   }
}
