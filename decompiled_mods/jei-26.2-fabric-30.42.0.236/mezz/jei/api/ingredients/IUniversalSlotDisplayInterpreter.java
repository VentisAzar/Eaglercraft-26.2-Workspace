package mezz.jei.api.ingredients;

import net.minecraft.world.item.crafting.display.SlotDisplay;

@FunctionalInterface
public interface IUniversalSlotDisplayInterpreter<D extends SlotDisplay> {
   void interpret(D var1, ISlotDisplayInterpretationBuilder<?> var2);
}
