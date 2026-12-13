package net.caffeinemc.mods.sodium.client.gui;

import java.util.stream.Stream;

public class ColorTheme {
   public final int theme;
   public final int themeLighter;
   public final int themeDarker;
   public static final ColorTheme[] PRESETS = Stream.of(-1796955, -5532444, -3283820, -2911004, -1780844).map(ColorTheme::new).toArray(ColorTheme[]::new);

   public ColorTheme(int theme, int themeLighter, int themeDarker) {
      this.theme = theme;
      this.themeLighter = themeLighter;
      this.themeDarker = themeDarker;
   }

   public ColorTheme(int theme) {
      this(theme, Colors.lighten(theme), Colors.darken(theme));
   }
}
