package net.caffeinemc.mods.sodium.api.config.structure;

import java.util.Collection;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.caffeinemc.mods.sodium.api.config.ConfigState;
import net.caffeinemc.mods.sodium.api.config.option.FlagHook;
import net.minecraft.resources.Identifier;

public interface ModOptionsBuilder {
   ModOptionsBuilder setName(String var1);

   ModOptionsBuilder setVersion(String var1);

   ModOptionsBuilder formatVersion(Function<String, String> var1);

   ModOptionsBuilder setColorTheme(ColorThemeBuilder var1);

   ModOptionsBuilder setIcon(Identifier var1);

   ModOptionsBuilder setNonTintedIcon(Identifier var1);

   ModOptionsBuilder addPage(PageBuilder var1);

   ModOptionsBuilder registerOptionReplacement(Identifier var1, OptionBuilder var2);

   ModOptionsBuilder registerOptionReplacement(Identifier var1, OptionBuilder var2, int var3);

   ModOptionsBuilder registerOptionOverlay(Identifier var1, OptionBuilder var2);

   ModOptionsBuilder registerOptionOverlay(Identifier var1, OptionBuilder var2, int var3);

   ModOptionsBuilder registerFlagHook(BiConsumer<Collection<Identifier>, ConfigState> var1, Identifier... var2);

   ModOptionsBuilder registerFlagHook(FlagHook var1);
}
