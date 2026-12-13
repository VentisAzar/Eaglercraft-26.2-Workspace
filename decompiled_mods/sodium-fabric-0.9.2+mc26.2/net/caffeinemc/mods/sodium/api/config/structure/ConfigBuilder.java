package net.caffeinemc.mods.sodium.api.config.structure;

import net.minecraft.resources.Identifier;

public interface ConfigBuilder {
   ModOptionsBuilder registerModOptions(String var1, String var2, String var3);

   ModOptionsBuilder registerModOptions(String var1);

   ModOptionsBuilder registerOwnModOptions();

   ColorThemeBuilder createColorTheme();

   OptionPageBuilder createOptionPage();

   ExternalPageBuilder createExternalPage();

   OptionGroupBuilder createOptionGroup();

   BooleanOptionBuilder createBooleanOption(Identifier var1);

   IntegerOptionBuilder createIntegerOption(Identifier var1);

   <E extends Enum<E>> EnumOptionBuilder<E> createEnumOption(Identifier var1, Class<E> var2);

   ExternalButtonOptionBuilder createExternalButtonOption(Identifier var1);
}
