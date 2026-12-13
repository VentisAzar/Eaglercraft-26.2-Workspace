package net.caffeinemc.mods.sodium.client.platform.windows.api;

public class Imm32 {
   public static boolean checkIMEStatus() {
      long hkl = User32.callGetKeyboardLayout(0);
      if (hkl == 0L) {
         return false;
      }

      int langId = (int)(hkl & 65535L);
      return isImeLanguage(langId);
   }

   private static boolean isImeLanguage(int langId) {
      return langId == 2052 || langId == 1028 || langId == 3076 || langId == 4100 || langId == 1041 || langId == 1042;
   }
}
