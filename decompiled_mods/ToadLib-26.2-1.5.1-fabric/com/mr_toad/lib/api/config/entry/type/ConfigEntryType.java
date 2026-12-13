package com.mr_toad.lib.api.config.entry.type;

import org.jetbrains.annotations.NotNull;

public record ConfigEntryType<T>(String name) {
   @Override
   public boolean equals(Object obj) {
      if (obj == this) {
         return true;
      } else {
         return obj instanceof ConfigEntryType(String n) ? this.name().equals(n) : false;
      }
   }

   @NotNull
   @Override
   public String toString() {
      return this.name();
   }
}
