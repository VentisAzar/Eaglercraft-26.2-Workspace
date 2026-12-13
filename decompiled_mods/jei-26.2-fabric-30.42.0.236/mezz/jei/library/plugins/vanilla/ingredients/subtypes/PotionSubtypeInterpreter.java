package mezz.jei.library.plugins.vanilla.ingredients.subtypes;

import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import org.jspecify.annotations.Nullable;

public class PotionSubtypeInterpreter implements ISubtypeInterpreter<ItemStack> {
   public static final PotionSubtypeInterpreter INSTANCE = new PotionSubtypeInterpreter();

   private PotionSubtypeInterpreter() {
   }

   public @Nullable Object getSubtypeData(ItemStack ingredient, UidContext context) {
      PotionContents contents = (PotionContents)ingredient.get(DataComponents.POTION_CONTENTS);
      return contents == null ? null : contents.potion().orElse(null);
   }

   public String getStringName(ItemStack itemStack) {
      if (itemStack.getComponentsPatch().isEmpty()) {
         return "";
      }

      PotionContents contents = (PotionContents)itemStack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
      String itemDescriptionId = itemStack.getItem().getDescriptionId();
      String potionEffectId = contents.potion().<String>map(Holder::getRegisteredName).orElse("none");
      return itemDescriptionId + ".effect_id." + potionEffectId;
   }
}
