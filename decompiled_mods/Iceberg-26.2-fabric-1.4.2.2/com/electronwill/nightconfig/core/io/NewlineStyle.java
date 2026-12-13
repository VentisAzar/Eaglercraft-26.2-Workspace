package com.electronwill.nightconfig.core.io;

public enum NewlineStyle {
   UNIX('\n'),
   WINDOWS('\r', '\n');

   public final char[] chars;

   NewlineStyle(char... chars) {
      this.chars = chars;
   }

   public static NewlineStyle system() {
      String systemNewline = System.getProperty("line.separator");
      return systemNewline.equals("\r\n") ? WINDOWS : UNIX;
   }
}
