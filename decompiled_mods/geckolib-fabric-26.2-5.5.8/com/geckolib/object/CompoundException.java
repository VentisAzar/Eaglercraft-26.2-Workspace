package com.geckolib.object;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import java.util.StringJoiner;

public class CompoundException extends RuntimeException {
   private final List<String> messages = new ObjectArrayList();

   public CompoundException(String message) {
      this.messages.add(message);
   }

   public CompoundException(String message, Throwable cause) {
      super(cause);
      this.messages.add(message);
   }

   public CompoundException withMessage(String message) {
      this.messages.add(message);
      return this;
   }

   @Override
   public void printStackTrace() {
      super.printStackTrace();
   }

   @Override
   public String getLocalizedMessage() {
      StringJoiner joiner = new StringJoiner("\n");
      int count = this.messages.size() - 1;

      for (int i = count; i >= 0; i--) {
         joiner.add((i == count ? "" : "\t".repeat(Math.max(0, count - i)) + "-> ") + this.messages.get(i));
      }

      return joiner.toString();
   }

   @Override
   public String toString() {
      String name = "Geckolib.CompoundException";
      String message = this.getLocalizedMessage();
      return !message.isEmpty() ? "Geckolib.CompoundException: " + message : "Geckolib.CompoundException";
   }
}
