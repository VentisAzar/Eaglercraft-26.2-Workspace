package com.mr_toad.lib.api.config.entry.primitive;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mr_toad.lib.api.config.entry.ConfigEntry;
import com.mr_toad.lib.api.config.entry.type.ConfigEntryType;
import com.mr_toad.lib.api.config.error.ConfigException;
import com.mr_toad.lib.core.ToadLib;
import org.jetbrains.annotations.Nullable;

public abstract class NumericEntry<S extends Number, N extends NumericEntry<S, N>> extends ConfigEntry<S, N> {
   private float step = 1.0F;
   private boolean fatal = false;
   private Pair<S, S> range;

   protected NumericEntry(String name, S defaultValue, Codec<S> codec, ConfigEntryType<S> type) {
      super(name, defaultValue, codec, type);
   }

   public abstract boolean inBounds(S var1, S var2, S var3);

   public abstract S safeMin();

   public abstract S safeMax();

   public void setValue(S value) {
      if (this.checkBounds(value, this.range)) {
         if (this.fatal) {
            throw new ConfigException("New target of '" + this.name + "' not in bounds!");
         }

         ToadLib.LOGGER.error(ToadLib.CONFIG, "New target of '{}' not in bounds!", this.name);
         this.resetValue();
      } else {
         super.setValue(value);
      }
   }

   public N makeFatal() {
      this.fatal = true;
      return (N)this;
   }

   public N range(S min, S max) {
      if (min.equals(max)) {
         throw new ConfigException("Min and max cannot be equal! " + this.name);
      } else if (min.doubleValue() > max.doubleValue()) {
         throw new ConfigException("Illegal min/max combination! " + this.name);
      } else {
         this.range = Pair.of(min, max);
         if (this.checkBounds(this.defaultValue, this.range)) {
            throw new ConfigException("Default target of '" + this.name + "' not in bounds!");
         } else {
            return (N)this;
         }
      }
   }

   public N setStep(float step) {
      this.step = step;
      return (N)this;
   }

   public boolean checkBounds(S v, @Nullable Pair<S, S> range) {
      return range == null ? false : !this.inBounds(v, (S)range.getFirst(), (S)range.getSecond());
   }

   public S getMax() {
      return (S)(this.range == null ? this.safeMax() : this.range.getSecond());
   }

   public S getMin() {
      return (S)(this.range == null ? this.safeMin() : this.range.getFirst());
   }

   public float getStep() {
      return this.step;
   }
}
