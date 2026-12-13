package dev.isxander.controlify.api.bind;

import dev.isxander.controlify.bindings.BindContext;
import dev.isxander.controlify.bindings.StateAccess;
import dev.isxander.controlify.bindings.input.EmptyInput;
import dev.isxander.controlify.bindings.input.Input;
import dev.isxander.controlify.bindings.output.AnalogueOutput;
import dev.isxander.controlify.bindings.output.DigitalOutput;
import dev.isxander.controlify.bindings.output.GuiPressOutput;
import dev.isxander.controlify.controller.input.ControllerStateView;
import dev.isxander.controlify.utils.CUtil;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.ApiStatus.Internal;

public interface InputBinding {
   Identifier ANALOGUE_NOW = CUtil.rl("analogue_now");
   Identifier ANALOGUE_PREV = CUtil.rl("analogue_prev");
   Identifier DIGITAL_NOW = CUtil.rl("digital_now");
   Identifier DIGITAL_PREV = CUtil.rl("digital_prev");
   Identifier JUST_PRESSED = CUtil.rl("just_pressed");
   Identifier JUST_RELEASED = CUtil.rl("just_released");
   Identifier JUST_TAPPED = CUtil.rl("just_tapped");
   Identifier GUI_PRESSED = CUtil.rl("gui_pressed");
   Identifier KEY_EMULATION = CUtil.rl("key_emulation");

   Identifier id();

   Component name();

   Component description();

   Component category();

   Component inputGlyph();

   @Deprecated
   default Component inputIcon() {
      return this.inputGlyph();
   }

   @Deprecated(forRemoval = true)
   boolean isRadialCandidate();

   StateAccess createStateAccess(int historyRequired);

   StateAccess createStateAccess(int historyRequired, Consumer<StateAccess> pushEvent);

   void returnStateAccess(StateAccess stateAccess);

   @Internal
   void pushState(ControllerStateView state);

   void fakePress();

   void setBoundInput(Input input);

   Input boundInput();

   Input defaultInput();

   default boolean isUnbound() {
      return EmptyInput.equals(this.boundInput());
   }

   Set<BindContext> contexts();

   float analogueNow();

   float analoguePrev();

   boolean digitalNow();

   boolean digitalPrev();

   boolean justPressed();

   boolean justReleased();

   boolean justTapped();

   GuiPressOutput guiPressed();

   <T extends DigitalOutput> T getDigitalOutput(Identifier id);

   <T extends DigitalOutput> T addDigitalOutput(Identifier id, T output);

   <T extends AnalogueOutput> T getAnalogueOutput(Identifier id);

   <T extends AnalogueOutput> T addAnalogueOutput(Identifier id, T output);
}
