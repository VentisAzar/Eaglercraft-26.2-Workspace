package dev.isxander.controlify.bindings;

import dev.isxander.controlify.Controlify;
import dev.isxander.controlify.api.bind.InputBinding;
import dev.isxander.controlify.bindings.input.Input;
import dev.isxander.controlify.bindings.output.AnalogueOutput;
import dev.isxander.controlify.bindings.output.DigitalOutput;
import dev.isxander.controlify.bindings.output.GuiPressOutput;
import dev.isxander.controlify.bindings.output.JustPressedOutput;
import dev.isxander.controlify.bindings.output.JustReleasedOutput;
import dev.isxander.controlify.bindings.output.JustTappedOutput;
import dev.isxander.controlify.bindings.output.SimpleAnalogueOutput;
import dev.isxander.controlify.bindings.output.SimpleDigitalOutput;
import dev.isxander.controlify.config.settings.profile.InputSettings;
import dev.isxander.controlify.controller.input.ControllerStateView;
import dev.isxander.controlify.controller.input.InputComponent;
import dev.isxander.controlify.utils.ResizableRingBuffer;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.OptionalInt;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

public class InputBindingImpl implements InputBinding {
   private final Identifier id;
   private final Component name;
   private final Component description;
   private final Component category;
   private final boolean isRadialCandidate;
   private Input fallbackBoundInput;
   private final Supplier<Input> defaultBindSupplier;
   private final Set<BindContext> contexts;
   @Nullable
   private final InputComponent inputComponent;
   private final Identifier controllerType;
   private final ResizableRingBuffer<Float> stateHistory;
   private final Set<InputBindingImpl.StateAccessImpl> borrowedAccesses;
   private boolean suppressed;
   private final AnalogueOutput analogueNow;
   private final AnalogueOutput analoguePrev;
   private final DigitalOutput digitalNow;
   private final DigitalOutput digitalThen;
   private final DigitalOutput justPressed;
   private final DigitalOutput justReleased;
   private final DigitalOutput justTapped;
   private final GuiPressOutput guiPressOutput;
   private final Map<Identifier, DigitalOutput> digitalOutputs;
   private final Map<Identifier, AnalogueOutput> analogueOutputs;
   private int fakePressState = -1;

   public InputBindingImpl(
      @Nullable InputComponent inputComponent,
      Identifier controllerType,
      Identifier id,
      Component name,
      Component description,
      Component category,
      Supplier<Input> defaultBindSupplier,
      Set<BindContext> contexts,
      boolean isRadialCandidate
   ) {
      this.inputComponent = inputComponent;
      this.controllerType = controllerType;
      this.id = id;
      this.name = name;
      this.description = description;
      this.category = category;
      this.isRadialCandidate = isRadialCandidate;
      this.stateHistory = new ResizableRingBuffer<>(2, () -> 0.0F);
      this.fallbackBoundInput = defaultBindSupplier.get();
      this.defaultBindSupplier = defaultBindSupplier;
      this.contexts = contexts;
      this.borrowedAccesses = new HashSet<>();
      this.digitalOutputs = new HashMap<>();
      this.analogueOutputs = new HashMap<>();
      this.analogueNow = this.addAnalogueOutput(ANALOGUE_NOW, new SimpleAnalogueOutput(this, 0));
      this.analoguePrev = this.addAnalogueOutput(ANALOGUE_PREV, new SimpleAnalogueOutput(this, 1));
      this.digitalNow = this.addDigitalOutput(DIGITAL_NOW, new SimpleDigitalOutput(this, 0));
      this.digitalThen = this.addDigitalOutput(DIGITAL_PREV, new SimpleDigitalOutput(this, 1));
      this.justPressed = this.addDigitalOutput(JUST_PRESSED, new JustPressedOutput(this));
      this.justReleased = this.addDigitalOutput(JUST_RELEASED, new JustReleasedOutput(this));
      this.justTapped = this.addDigitalOutput(JUST_TAPPED, new JustTappedOutput(this));
      this.guiPressOutput = this.addDigitalOutput(GUI_PRESSED, new GuiPressOutput(this));
   }

   @Override
   public Identifier id() {
      return this.id;
   }

   @Override
   public Component name() {
      return this.name;
   }

   @Override
   public Component description() {
      return this.description;
   }

   @Override
   public Component category() {
      return this.category;
   }

   @Override
   public Component inputGlyph() {
      return Controlify.instance().inputFontMapper().getComponentFromInputs(this.controllerType, this.boundInput().getRelevantInputs());
   }

   @Deprecated(forRemoval = true)
   @Override
   public boolean isRadialCandidate() {
      return this.isRadialCandidate;
   }

   @Override
   public StateAccess createStateAccess(int historyRequired) {
      return this.createStateAccess(historyRequired, null);
   }

   @Override
   public StateAccess createStateAccess(int historyRequired, Consumer<StateAccess> pushEvent) {
      if (historyRequired > this.stateHistory.size()) {
         this.stateHistory.setSize(historyRequired);
      }

      InputBindingImpl.StateAccessImpl access = new InputBindingImpl.StateAccessImpl(historyRequired, pushEvent);
      this.borrowedAccesses.add(access);
      return access;
   }

   @Override
   public void returnStateAccess(StateAccess stateAccess) {
      if (stateAccess instanceof InputBindingImpl.StateAccessImpl accessImpl) {
         boolean removed = this.borrowedAccesses.remove(accessImpl);
         accessImpl.retire();
         if (removed) {
            OptionalInt newMaxSize = this.borrowedAccesses.stream().mapToInt(InputBindingImpl.StateAccessImpl::maxHistory).max();
            newMaxSize.ifPresent(this.stateHistory::setSize);
         }
      } else {
         throw new IllegalStateException("Unknown implementation of state access");
      }
   }

   @Override
   public void pushState(ControllerStateView state) {
      if (!this.contexts.isEmpty()) {
         Set<BindContext> thisTickContexts = Controlify.instance().thisTickBindContexts();
         this.suppressed = this.contexts.stream().noneMatch(thisTickContexts::contains);
      } else {
         this.suppressed = false;
      }

      float analogue = this.boundInput().state(state);
      switch (this.fakePressState) {
         case 0:
            analogue = 0.0F;
            break;
         case 1:
         case 2:
            analogue = 1.0F;
            break;
         case 3:
            analogue = 0.0F;
      }

      if (this.fakePressState >= 0) {
         if (this.fakePressState == 3) {
            this.fakePressState = -1;
         } else {
            this.fakePressState++;
         }
      }

      this.stateHistory.push(analogue);
      this.borrowedAccesses.forEach(InputBindingImpl.StateAccessImpl::onPush);
   }

   @Override
   public void fakePress() {
      this.fakePressState = 0;
   }

   @Override
   public void setBoundInput(Input input) {
      if (this.inputComponent != null) {
         InputSettings settings = this.inputComponent.settings();
         if (!settings.keepDefaultBindings && input.equals(this.defaultInput())) {
            settings.bindings.bindings.remove(this.id);
         } else {
            settings.bindings.bindings.put(this.id, input);
         }
      } else {
         this.fallbackBoundInput = input;
      }

      Controlify.instance().config().markDirty();
   }

   @Override
   public Input boundInput() {
      if (this.inputComponent != null) {
         Input configInput = this.inputComponent.settings().bindings.bindings.get(this.id);
         return configInput != null ? configInput : this.defaultInput();
      } else {
         return this.fallbackBoundInput;
      }
   }

   @Override
   public Input defaultInput() {
      return this.defaultBindSupplier.get();
   }

   @Override
   public Set<BindContext> contexts() {
      return this.contexts;
   }

   @Override
   public float analogueNow() {
      return this.analogueNow.get();
   }

   @Override
   public float analoguePrev() {
      return this.analoguePrev.get();
   }

   @Override
   public boolean digitalNow() {
      return this.digitalNow.get();
   }

   @Override
   public boolean digitalPrev() {
      return this.digitalThen.get();
   }

   @Override
   public boolean justPressed() {
      return this.justPressed.get();
   }

   @Override
   public boolean justReleased() {
      return this.justReleased.get();
   }

   @Override
   public boolean justTapped() {
      return this.justTapped.get();
   }

   @Override
   public GuiPressOutput guiPressed() {
      return this.guiPressOutput;
   }

   @Override
   public <T extends DigitalOutput> T addDigitalOutput(Identifier id, T output) {
      this.digitalOutputs.put(id, output);
      return output;
   }

   @Override
   public <T extends DigitalOutput> T getDigitalOutput(Identifier id) {
      return (T)this.digitalOutputs.get(id);
   }

   @Override
   public <T extends AnalogueOutput> T addAnalogueOutput(Identifier id, T output) {
      this.analogueOutputs.put(id, output);
      return output;
   }

   @Override
   public <T extends AnalogueOutput> T getAnalogueOutput(Identifier id) {
      return (T)this.analogueOutputs.get(id);
   }

   private class StateAccessImpl implements StateAccess {
      private final int maxHistory;
      private boolean valid;
      @Nullable
      private final Consumer<StateAccess> pushListener;

      public StateAccessImpl(int maxHistory, @Nullable Consumer<StateAccess> pushListener) {
         this.maxHistory = maxHistory;
         this.valid = true;
         this.pushListener = pushListener;
      }

      @Override
      public float analogue(int history) {
         if (!this.valid) {
            throw new IllegalStateException("Tried to access state from returned access!");
         } else if (history > this.maxHistory) {
            throw new IllegalStateException("Overflowing history!");
         } else {
            return InputBindingImpl.this.stateHistory.tail(history);
         }
      }

      @Override
      public boolean digital(int history) {
         float threshold = InputBindingImpl.this.inputComponent != null ? InputBindingImpl.this.inputComponent.settings().buttonActivationThreshold : 0.5F;
         return this.analogue(history) > threshold;
      }

      @Override
      public boolean isSuppressed() {
         return InputBindingImpl.this.suppressed;
      }

      @Override
      public boolean isValid() {
         return this.valid;
      }

      @Override
      public int maxHistory() {
         return this.maxHistory;
      }

      public void onPush() {
         if (this.pushListener != null) {
            this.pushListener.accept(this);
         }
      }

      public void retire() {
         this.valid = false;
      }
   }
}
