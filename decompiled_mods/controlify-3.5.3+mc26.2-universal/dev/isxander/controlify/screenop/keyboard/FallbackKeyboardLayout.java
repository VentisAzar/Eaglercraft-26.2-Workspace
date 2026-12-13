package dev.isxander.controlify.screenop.keyboard;

import dev.isxander.controlify.api.bind.InputBindingSupplier;
import dev.isxander.controlify.bindings.ControlifyBindings;
import dev.isxander.controlify.utils.CUtil;
import java.util.List;
import java.util.Optional;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

public final class FallbackKeyboardLayout {
   public static final Identifier ID = CUtil.rl("fallback");
   public static final KeyboardLayout QWERTY = KeyboardLayout.of(
      13.0F,
      List.of(
         k("§", "±"),
         k("q"),
         k("w"),
         k("e"),
         k("r"),
         k("t"),
         k("y"),
         k("u"),
         k("i"),
         k("o"),
         k("p"),
         k(KeyboardLayout.KeyFunction.SpecialFunc.Action.BACKSPACE, 2.0F, ControlifyBindings.GUI_ABSTRACT_ACTION_1)
      ),
      List.of(
         k(KeyboardLayout.KeyFunction.SpecialFunc.Action.TAB, 1.0F, null),
         k("a"),
         k("s"),
         k("d"),
         k("f"),
         k("g"),
         k("h"),
         k("j"),
         k("k"),
         k("l"),
         k("'", "\""),
         k(KeyboardLayout.KeyFunction.SpecialFunc.Action.ENTER, 2.0F, ControlifyBindings.GUI_ABSTRACT_ACTION_2)
      ),
      List.of(
         k(KeyboardLayout.KeyFunction.SpecialFunc.Action.SHIFT, 2.0F, ControlifyBindings.GUI_ABSTRACT_ACTION_3),
         k("z"),
         k("x"),
         k("c"),
         k("v"),
         k("b"),
         k("n"),
         k("m"),
         k(",", "."),
         k("/", "\\"),
         k(KeyboardLayout.KeyFunction.SpecialFunc.Action.LEFT_ARROW, 1.0F, null),
         k(KeyboardLayout.KeyFunction.SpecialFunc.Action.RIGHT_ARROW, 1.0F, null)
      ),
      List.of(
         k(KeyboardLayout.KeyFunction.SpecialFunc.Action.UP_ARROW, 1.0F, null),
         k(" ", 11.0F),
         k(KeyboardLayout.KeyFunction.SpecialFunc.Action.DOWN_ARROW, 1.0F, null)
      )
   );

   private static KeyboardLayout.Key k(KeyboardLayout.KeyFunction.SpecialFunc.Action action, float width, @Nullable InputBindingSupplier shortcutBinding) {
      return new KeyboardLayout.Key(new KeyboardLayout.KeyFunction.SpecialFunc(action), width, Optional.ofNullable(shortcutBinding));
   }

   private static KeyboardLayout.Key k(String string) {
      return new KeyboardLayout.Key(new KeyboardLayout.KeyFunction.StringFunc(string));
   }

   private static KeyboardLayout.Key k(String regular, String shifted) {
      return new KeyboardLayout.Key(new KeyboardLayout.KeyFunction.StringFunc(regular), new KeyboardLayout.KeyFunction.StringFunc(shifted));
   }

   private static KeyboardLayout.Key k(String string, float width) {
      return new KeyboardLayout.Key(new KeyboardLayout.KeyFunction.StringFunc(string), width);
   }
}
