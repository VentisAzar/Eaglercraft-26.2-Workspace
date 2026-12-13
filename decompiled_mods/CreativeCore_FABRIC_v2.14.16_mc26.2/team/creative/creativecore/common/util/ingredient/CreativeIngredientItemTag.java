package team.creative.creativecore.common.util.ingredient;

import java.util.Iterator;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;

public class CreativeIngredientItemTag extends CreativeIngredient {
   public TagKey<Item> tag;

   public CreativeIngredientItemTag(TagKey<Item> tag) {
      this.tag = tag;
   }

   public CreativeIngredientItemTag() {
   }

   @Override
   protected void saveExtra(Provider provider, CompoundTag nbt) {
      nbt.putString("tag", this.tag.location().toString());
   }

   @Override
   protected void loadExtra(Provider provider, CompoundTag nbt) {
      this.tag = TagKey.create(Registries.ITEM, Identifier.parse(nbt.getStringOr("tag", "")));
   }

   @Override
   public boolean is(Level level, ItemStack stack) {
      return stack.getItem().builtInRegistryHolder().is(this.tag);
   }

   @Override
   public boolean is(CreativeIngredient info) {
      return info instanceof CreativeIngredientItemTag && ((CreativeIngredientItemTag)info).tag == this.tag;
   }

   @Override
   public ItemStack getExample() {
      Iterator<Holder<Item>> itr = BuiltInRegistries.ITEM.getTagOrEmpty(this.tag).iterator();
      return !itr.hasNext() ? ItemStack.EMPTY : new ItemStack((ItemLike)itr.next().value());
   }

   @Override
   public boolean equals(CreativeIngredient object) {
      return object instanceof CreativeIngredientItemTag && ((CreativeIngredientItemTag)object).tag == this.tag;
   }

   @Override
   public CreativeIngredient copy() {
      return new CreativeIngredientItemTag(this.tag);
   }

   @Override
   public Component description() {
      return Component.literal(this.tag.location().toString());
   }

   @Override
   public Component descriptionDetail() {
      return Component.translatable("minecraft.item_tag").append(": " + ChatFormatting.YELLOW + this.tag.location());
   }
}
