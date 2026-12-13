package mezz.jei.library.plugins.vanilla.anvil;

import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.ingredients.IIngredientHelper;
import mezz.jei.api.recipe.vanilla.IJeiAnvilRecipe;
import mezz.jei.api.recipe.vanilla.IVanillaRecipeFactory;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.common.platform.IPlatformItemStackHelper;
import mezz.jei.common.platform.Services;
import mezz.jei.common.util.ErrorUtil;
import mezz.jei.common.util.RegistryUtil;
import mezz.jei.library.util.ResourceLocationUtil;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Repairable;
import net.minecraft.world.item.enchantment.ItemEnchantments.Mutable;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.Unmodifiable;

public final class AnvilRecipeMaker {
   private static final Logger LOGGER = LogManager.getLogger();
   private static final ItemStack ENCHANTED_BOOK = new ItemStack(Items.ENCHANTED_BOOK);
   private final IVanillaRecipeFactory vanillaRecipeFactory;
   private final IIngredientManager ingredientManager;
   private final IIngredientHelper<ItemStack> ingredientHelper;
   private final IPlatformItemStackHelper itemStackHelper;
   private final ContextMap contextMap;
   private final AnvilMenu anvilMenu;

   public static List<IJeiAnvilRecipe> getAnvilRecipes(IVanillaRecipeFactory vanillaRecipeFactory, IIngredientManager ingredientManager, ContextMap contextMap) {
      AnvilMenu fakeAnvilMenu = AnvilHelper.getFakeAnvilMenu();
      return getAnvilRecipes(vanillaRecipeFactory, ingredientManager, contextMap, fakeAnvilMenu);
   }

   public static List<IJeiAnvilRecipe> getAnvilRecipes(
      IVanillaRecipeFactory vanillaRecipeFactory, IIngredientManager ingredientManager, ContextMap contextMap, AnvilMenu anvilMenu
   ) {
      AnvilRecipeMaker anvilRecipeMaker = new AnvilRecipeMaker(vanillaRecipeFactory, ingredientManager, contextMap, anvilMenu);
      return anvilRecipeMaker.getAnvilRecipes();
   }

   private AnvilRecipeMaker(IVanillaRecipeFactory vanillaRecipeFactory, IIngredientManager ingredientManager, ContextMap contextMap, AnvilMenu anvilMenu) {
      this.vanillaRecipeFactory = vanillaRecipeFactory;
      this.ingredientManager = ingredientManager;
      this.ingredientHelper = ingredientManager.getIngredientHelper(VanillaTypes.ITEM_STACK);
      this.itemStackHelper = Services.PLATFORM.getItemStackHelper();
      this.contextMap = contextMap;
      this.anvilMenu = anvilMenu;
   }

   public List<IJeiAnvilRecipe> getAnvilRecipes() {
      return Stream.concat(this.getRepairRecipes(), this.getBookEnchantmentRecipes()).toList();
   }

   private Stream<IJeiAnvilRecipe> getBookEnchantmentRecipes() {
      Registry<Enchantment> registry = RegistryUtil.getRegistry(Registries.ENCHANTMENT);
      List<AnvilRecipeMaker.EnchantmentData> enchantmentDatas = registry.listElements().map(AnvilRecipeMaker.EnchantmentData::new).toList();
      return this.ingredientManager
         .getAllItemStacks()
         .stream()
         .filter(ItemStack::isEnchantable)
         .flatMap(ingredient -> this.getBookEnchantmentRecipes(enchantmentDatas, ingredient));
   }

   private Stream<IJeiAnvilRecipe> getBookEnchantmentRecipes(List<AnvilRecipeMaker.EnchantmentData> enchantmentDatas, ItemStack ingredient) {
      List<ItemStack> ingredientSingletonList = List.of(ingredient);
      return enchantmentDatas.stream().filter(data -> data.canEnchant(this.itemStackHelper, ingredient)).mapMulti((data, consumer) -> {
         List<ItemStack> enchantedBooks = data.getEnchantedBooks();
         List<ItemStack> outputs = this.getEnchantedIngredients(ingredient, enchantedBooks);
         if (!outputs.isEmpty()) {
            AnvilRecipe anvilRecipe = new AnvilRecipe(ingredientSingletonList, enchantedBooks, outputs, null);
            consumer.accept(anvilRecipe);
         }
      });
   }

   private List<ItemStack> getEnchantedIngredients(ItemStack ingredient, List<ItemStack> enchantedBooks) {
      return enchantedBooks.stream().map(enchantedBook -> {
         AnvilMenu result = AnvilHelper.setAnvilMenu(this.anvilMenu, ingredient, enchantedBook);
         if (result == null) {
            return ItemStack.EMPTY;
         }

         Slot resultSlot = (Slot)result.slots.get(result.getResultSlot());
         return resultSlot.getItem();
      }).filter(i -> !i.isEmpty()).toList();
   }

   private Stream<IJeiAnvilRecipe> getRepairRecipes() {
      return getRepairableItems()
         .mapMulti(
            (repairData, consumer) -> {
               ItemStack itemStack = repairData.getBaseStack();
               Identifier itemId = this.ingredientHelper.getIdentifier(itemStack);
               String ingredientIdPath = ResourceLocationUtil.sanitizePath(itemId.toString());
               String itemModId = itemId.getNamespace();
               ItemStack damaged = itemStack.copy();
               damaged.setDamageValue(damaged.getMaxDamage() * 3 / 4);
               List<ItemStack> damagedList = List.of(damaged);
               if (repairData.isSelfRepair()) {
                  ItemStack sameItemRepairOutput = getSameItemRepairOutput(damaged, damaged);
                  setAnvilResultRepairCost(sameItemRepairOutput);
                  IJeiAnvilRecipe repairWithSame = this.vanillaRecipeFactory
                     .createAnvilRecipe(
                        damagedList,
                        damagedList,
                        List.of(sameItemRepairOutput),
                        Identifier.fromNamespaceAndPath(itemModId, "anvil.self_repair." + ingredientIdPath)
                     );
                  consumer.accept(repairWithSame);
               }

               List<ItemStack> repairMaterials = repairData.getRepairMaterials(this.contextMap);
               if (!repairMaterials.isEmpty()) {
                  ItemStack damagedFully = itemStack.copy();
                  damagedFully.setDamageValue(damagedFully.getMaxDamage());
                  ItemStack output = getMaterialRepairOutput(damagedFully);
                  setAnvilResultRepairCost(output);
                  IJeiAnvilRecipe repairWithMaterial = this.vanillaRecipeFactory
                     .createAnvilRecipe(
                        List.of(damagedFully),
                        repairMaterials,
                        List.of(output),
                        Identifier.fromNamespaceAndPath(itemModId, "anvil.materials_repair." + ingredientIdPath)
                     );
                  consumer.accept(repairWithMaterial);
               }
            }
         );
   }

   private static Stream<AnvilRecipeMaker.RepairData> getRepairableItems() {
      return RegistryUtil.getRegistry(Registries.ITEM).listElements().mapMulti((item, consumer) -> {
         ItemStack itemStack = new ItemStack(item);
         boolean selfRepair = itemStack.isDamageableItem() && EnchantmentHelper.canStoreEnchantments(itemStack);
         Repairable repairable = (Repairable)item.components().get(DataComponents.REPAIRABLE);
         HolderSet<Item> repairItems = HolderSet.empty();
         if (repairable != null) {
            repairItems = repairable.items();
         }

         if (selfRepair || repairItems.size() > 0) {
            AnvilRecipeMaker.RepairData repairData = new AnvilRecipeMaker.RepairData(itemStack, selfRepair, repairItems);
            consumer.accept(repairData);
         }
      });
   }

   private static ItemStack getSameItemRepairOutput(ItemStack input, ItemStack addition) {
      ItemStack result = input.copy();
      int remaining1 = input.getMaxDamage() - input.getDamageValue();
      int remaining2 = addition.getMaxDamage() - addition.getDamageValue();
      int additional = remaining2 + result.getMaxDamage() * 12 / 100;
      int remaining = remaining1 + additional;
      int resultDamage = Math.max(0, result.getMaxDamage() - remaining);
      result.setDamageValue(resultDamage);
      return result;
   }

   private static ItemStack getMaterialRepairOutput(ItemStack input) {
      ItemStack result = input.copy();
      int repairAmount = Math.min(result.getDamageValue(), result.getMaxDamage() / 4);
      result.setDamageValue(result.getDamageValue() - repairAmount);
      return result;
   }

   private static void setAnvilResultRepairCost(ItemStack stack) {
      int repairCost = (Integer)stack.getOrDefault(DataComponents.REPAIR_COST, 0);
      stack.set(DataComponents.REPAIR_COST, AnvilMenu.calculateIncreasedRepairCost(repairCost));
   }

   private static final class EnchantmentData {
      private final Holder<Enchantment> enchantment;
      private final @Unmodifiable List<ItemStack> enchantedBooks;

      private EnchantmentData(Holder<Enchantment> enchantment) {
         this.enchantment = enchantment;
         this.enchantedBooks = getEnchantedBooks(enchantment);
      }

      public @Unmodifiable List<ItemStack> getEnchantedBooks() {
         return this.enchantedBooks;
      }

      private boolean canEnchant(IPlatformItemStackHelper itemStackHelper, ItemStack ingredient) {
         try {
            return itemStackHelper.canEnchant(this.enchantment, ingredient);
         } catch (RuntimeException e) {
            String stackInfo = ErrorUtil.getItemStackInfo(ingredient);
            AnvilRecipeMaker.LOGGER.error("Failed to check if ingredient can be enchanted: {}", stackInfo, e);
            return false;
         }
      }

      private static List<ItemStack> getEnchantedBooks(Holder<Enchantment> enchantment) {
         return IntStream.rangeClosed(1, ((Enchantment)enchantment.value()).getMaxLevel()).mapToObj(level -> {
            ItemStack bookEnchant = AnvilRecipeMaker.ENCHANTED_BOOK.copy();
            Mutable itemEnchantments = new Mutable(EnchantmentHelper.getEnchantmentsForCrafting(bookEnchant));
            itemEnchantments.set(enchantment, level);
            EnchantmentHelper.setEnchantments(bookEnchant, itemEnchantments.toImmutable());
            return bookEnchant;
         }).toList();
      }
   }

   private static final class RepairData {
      private final ItemStack baseStack;
      private final boolean selfRepair;
      private final HolderSet<Item> repairItems;

      private RepairData(ItemStack baseStack, boolean selfRepair, HolderSet<Item> repairItems) {
         this.baseStack = baseStack;
         this.selfRepair = selfRepair;
         this.repairItems = repairItems;
      }

      public ItemStack getBaseStack() {
         return this.baseStack.copy();
      }

      public boolean isSelfRepair() {
         return this.selfRepair;
      }

      public List<ItemStack> getRepairMaterials(ContextMap contextMap) {
         return this.repairItems.size() == 0 ? List.of() : Ingredient.of(this.repairItems).display().resolveForStacks(contextMap);
      }
   }
}
