package DistantHorizons.libraries.electronwill.nightconfig.core.io;

public enum IndentStyle {
   TABS('\t'),
   SPACES_2(' ', ' '),
   SPACES_4(' ', ' ', ' ', ' '),
   SPACES_8(' ', ' ', ' ', ' ', ' ', ' ', ' ', ' '),
   NONE();

   public final char[] chars;

   IndentStyle(char... chars) {
      this.chars = chars;
   }
}
