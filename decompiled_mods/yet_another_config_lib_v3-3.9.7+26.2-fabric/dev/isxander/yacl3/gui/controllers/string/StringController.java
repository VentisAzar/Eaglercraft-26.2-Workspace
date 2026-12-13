package dev.isxander.yacl3.gui.controllers.string;

import dev.isxander.yacl3.api.Option;

public record StringController(Option<String> option) implements IStringController<String> {
   @Override
   public String getString() {
      return this.option().pendingValue();
   }

   @Override
   public void setFromString(String value) {
      this.option().requestSet(value);
   }
}
