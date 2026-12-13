package net.caffeinemc.mods.sodium.client.gui.prompt;

import net.caffeinemc.mods.sodium.client.gui.Dimensioned;
import org.jspecify.annotations.Nullable;

public interface ScreenPromptable extends Dimensioned {
   void setPrompt(@Nullable ScreenPrompt var1);

   @Nullable ScreenPrompt getPrompt();
}
