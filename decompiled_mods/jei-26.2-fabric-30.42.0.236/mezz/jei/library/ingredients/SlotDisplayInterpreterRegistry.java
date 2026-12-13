package mezz.jei.library.ingredients;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.ISlotDisplayInterpretationBuilder;
import mezz.jei.api.ingredients.ISlotDisplayInterpreter;
import mezz.jei.api.ingredients.IUniversalSlotDisplayInterpreter;
import mezz.jei.library.load.registration.SlotDisplayInterpreterRegistration;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay.Type;

public final class SlotDisplayInterpreterRegistry {
   private final Map<Type<?>, IUniversalSlotDisplayInterpreter<?>> universalInterpreters = new HashMap<>();
   private final Map<SlotDisplayInterpreterRegistry.Key, ISlotDisplayInterpreter<?, ?>> interpreters = new HashMap<>();

   public SlotDisplayInterpreterRegistry(
      Collection<SlotDisplayInterpreterRegistration.RegisteredUniversalSlotDisplayInterpreter<?>> registeredUniversalInterpreters,
      Collection<SlotDisplayInterpreterRegistration.RegisteredSlotDisplayInterpreter<?, ?>> registeredInterpreters
   ) {
      registeredUniversalInterpreters.forEach(this::addUniversal);
      registeredInterpreters.forEach(this::add);
   }

   private <D extends SlotDisplay> void addUniversal(SlotDisplayInterpreterRegistration.RegisteredUniversalSlotDisplayInterpreter<D> registered) {
      this.universalInterpreters.put(registered.slotDisplayType(), registered.interpreter());
   }

   private <D extends SlotDisplay, T> void add(SlotDisplayInterpreterRegistration.RegisteredSlotDisplayInterpreter<D, T> registered) {
      SlotDisplayInterpreterRegistry.Key key = new SlotDisplayInterpreterRegistry.Key(registered.slotDisplayType(), registered.ingredientType());
      this.interpreters.put(key, registered.interpreter());
   }

   <T> void interpret(
      IIngredientType<T> ingredientType,
      SlotDisplay slotDisplay,
      ISlotDisplayInterpreter.IContext<T> context,
      ISlotDisplayInterpretationBuilder<T> interpretationBuilder
   ) {
      IUniversalSlotDisplayInterpreter<?> universalInterpreter = this.universalInterpreters.get(slotDisplay.type());
      if (universalInterpreter != null) {
         interpretUniversalUnchecked(universalInterpreter, slotDisplay, interpretationBuilder);
      }

      SlotDisplayInterpreterRegistry.Key key = new SlotDisplayInterpreterRegistry.Key(slotDisplay.type(), ingredientType);
      ISlotDisplayInterpreter<?, ?> interpreter = this.interpreters.get(key);
      if (interpreter != null) {
         interpretUnchecked(interpreter, slotDisplay, context, interpretationBuilder);
      }
   }

   private static void interpretUniversalUnchecked(
      IUniversalSlotDisplayInterpreter<?> interpreter, SlotDisplay slotDisplay, ISlotDisplayInterpretationBuilder<?> interpretationBuilder
   ) {
      IUniversalSlotDisplayInterpreter<SlotDisplay> castInterpreter = (IUniversalSlotDisplayInterpreter<SlotDisplay>)interpreter;
      castInterpreter.interpret(slotDisplay, interpretationBuilder);
   }

   private static <T> void interpretUnchecked(
      ISlotDisplayInterpreter<?, ?> interpreter,
      SlotDisplay slotDisplay,
      ISlotDisplayInterpreter.IContext<T> context,
      ISlotDisplayInterpretationBuilder<T> interpretationBuilder
   ) {
      ISlotDisplayInterpreter<SlotDisplay, T> castInterpreter = (ISlotDisplayInterpreter<SlotDisplay, T>)interpreter;
      castInterpreter.interpret(slotDisplay, context, interpretationBuilder);
   }

   private record Key(Type<?> slotDisplayType, IIngredientType<?> ingredientType) {
   }
}
