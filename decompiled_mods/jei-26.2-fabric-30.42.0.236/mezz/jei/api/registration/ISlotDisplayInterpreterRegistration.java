package mezz.jei.api.registration;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.ISlotDisplayInterpreter;
import mezz.jei.api.ingredients.IUniversalSlotDisplayInterpreter;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay.Type;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface ISlotDisplayInterpreterRegistration {
   <D extends SlotDisplay> void registerUniversal(Type<D> var1, IUniversalSlotDisplayInterpreter<D> var2);

   default <D extends SlotDisplay> void register(Type<D> slotDisplayType, ISlotDisplayInterpreter<D, ItemStack> interpreter) {
      this.register(slotDisplayType, VanillaTypes.ITEM_STACK, interpreter);
   }

   <D extends SlotDisplay, T> void register(Type<D> var1, IIngredientType<T> var2, ISlotDisplayInterpreter<D, T> var3);
}
