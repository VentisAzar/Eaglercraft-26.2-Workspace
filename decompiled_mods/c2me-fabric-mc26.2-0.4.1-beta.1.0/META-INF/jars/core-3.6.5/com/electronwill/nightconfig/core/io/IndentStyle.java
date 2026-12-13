package com.electronwill.nightconfig.core.io;

public enum IndentStyle {
   TABS('\t'),
   SPACES_2(' ', ' '),
   SPACES_4(' ', ' ', ' ', ' '),
   SPACES_8(' ', ' ', ' ', ' ', ' ', ' ', ' ', ' ');

   public final char[] chars;

   IndentStyle(char... chars) {
      this.chars = chars;
   }
}
