package com.ishland.flowsched.util;

public class Assertions {
   public static void assertTrue(boolean value, String message) {
      if (!value) {
         AssertionError error = new AssertionError(message);
         error.printStackTrace();
         throw error;
      }
   }

   public static void assertTrue(boolean state, String format, Object... args) {
      if (!state) {
         AssertionError error = new AssertionError(String.format(format, args));
         error.printStackTrace();
         throw error;
      }
   }

   public static void assertTrue(boolean value) {
      if (!value) {
         AssertionError error = new AssertionError();
         error.printStackTrace();
         throw error;
      }
   }
}
