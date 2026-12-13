package com.ishland.c2me.base.common.scheduler;

import com.ishland.flowsched.executor.LockToken;
import java.util.Objects;

public final class LockTokenImpl implements LockToken {
   private final int ownerTag;
   private final long pos;
   private final LockTokenImpl.Usage usage;

   public LockTokenImpl(int ownerTag, long pos, LockTokenImpl.Usage usage) {
      this.ownerTag = ownerTag;
      this.pos = pos;
      this.usage = usage;
   }

   public int ownerTag() {
      return this.ownerTag;
   }

   public long pos() {
      return this.pos;
   }

   public LockTokenImpl.Usage usage() {
      return this.usage;
   }

   @Override
   public boolean equals(Object obj) {
      if (obj == this) {
         return true;
      } else if (obj != null && obj.getClass() == this.getClass()) {
         LockTokenImpl that = (LockTokenImpl)obj;
         return this.ownerTag == that.ownerTag && this.pos == that.pos && Objects.equals(this.usage, that.usage);
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      int result = 1;
      result = 31 * result + Integer.hashCode(this.ownerTag);
      result = 31 * result + this.usage.hashCode();
      return 31 * result + Long.hashCode(this.pos);
   }

   @Override
   public String toString() {
      return "LockTokenImpl[ownerTag=" + this.ownerTag + ", pos=" + this.pos + ", usage=" + this.usage + "]";
   }

   public enum Usage {
      WORLDGEN,
      LIGHTING;
   }
}
