package mezz.jei.library.load.registration;

import java.util.ArrayList;
import java.util.List;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.ISlotDisplayInterpreter;
import mezz.jei.api.ingredients.IUniversalSlotDisplayInterpreter;
import mezz.jei.api.registration.ISlotDisplayInterpreterRegistration;
import mezz.jei.common.util.ErrorUtil;
import mezz.jei.library.ingredients.SlotDisplayInterpreterRegistry;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay.Type;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SlotDisplayInterpreterRegistration implements ISlotDisplayInterpreterRegistration {
   private static final Logger LOGGER = LogManager.getLogger();
   private final List<SlotDisplayInterpreterRegistration.RegisteredUniversalSlotDisplayInterpreter<?>> universalInterpreters = new ArrayList<>();
   private final List<SlotDisplayInterpreterRegistration.RegisteredSlotDisplayInterpreter<?, ?>> interpreters = new ArrayList<>();

   @Override
   public <D extends SlotDisplay> void registerUniversal(Type<D> slotDisplayType, IUniversalSlotDisplayInterpreter<D> interpreter) {
      ErrorUtil.checkNotNull(slotDisplayType, "slotDisplayType");
      ErrorUtil.checkNotNull(interpreter, "interpreter");
      boolean duplicate = this.universalInterpreters.stream().anyMatch(registered -> registered.slotDisplayType().equals(slotDisplayType));
      if (duplicate) {
         LOGGER.error("A universal slot display interpreter is already registered for {}", slotDisplayType, new IllegalArgumentException());
      } else {
         this.universalInterpreters.add(new SlotDisplayInterpreterRegistration.RegisteredUniversalSlotDisplayInterpreter<>(slotDisplayType, interpreter));
      }
   }

   @Override
   public <D extends SlotDisplay, T> void register(Type<D> slotDisplayType, IIngredientType<T> ingredientType, ISlotDisplayInterpreter<D, T> interpreter) {
      ErrorUtil.checkNotNull(slotDisplayType, "slotDisplayType");
      ErrorUtil.checkNotNull(ingredientType, "ingredientType");
      ErrorUtil.checkNotNull(interpreter, "interpreter");
      boolean duplicate = this.interpreters
         .stream()
         .anyMatch(registered -> registered.slotDisplayType().equals(slotDisplayType) && registered.ingredientType().equals(ingredientType));
      if (duplicate) {
         LOGGER.error(
            "A slot display interpreter is already registered for {} and {}", slotDisplayType, ingredientType.getUid(), new IllegalArgumentException()
         );
      } else {
         this.interpreters.add(new SlotDisplayInterpreterRegistration.RegisteredSlotDisplayInterpreter<>(slotDisplayType, ingredientType, interpreter));
      }
   }

   public SlotDisplayInterpreterRegistry createRegistry() {
      return new SlotDisplayInterpreterRegistry(this.universalInterpreters, this.interpreters);
   }

   public record RegisteredSlotDisplayInterpreter<D extends SlotDisplay, T>(
      Type<D> slotDisplayType, IIngredientType<T> ingredientType, ISlotDisplayInterpreter<D, T> interpreter
   ) {
   }

   public record RegisteredUniversalSlotDisplayInterpreter<D extends SlotDisplay>(Type<D> slotDisplayType, IUniversalSlotDisplayInterpreter<D> interpreter) {
   }
}
