package com.ishland.flowsched.scheduler;

import com.ishland.flowsched.util.Assertions;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicIntegerFieldUpdater;
import java.util.concurrent.atomic.AtomicReferenceFieldUpdater;

public class ItemTicket {
   private static final AtomicReferenceFieldUpdater<ItemTicket, Runnable> CALLBACK_UPDATER = AtomicReferenceFieldUpdater.newUpdater(
      ItemTicket.class, Runnable.class, "callback"
   );
   private static final AtomicIntegerFieldUpdater<ItemTicket> CONSUMPTION_UPDATER = AtomicIntegerFieldUpdater.newUpdater(ItemTicket.class, "consumptions");
   private final int hashCode;
   private final ItemTicket.TicketType type;
   private final Object source;
   private volatile Runnable callback = null;
   private volatile int consumptions;

   public ItemTicket(ItemTicket.TicketType type, Object source, Runnable callback) {
      this(type, source, callback, 1);
   }

   public ItemTicket(ItemTicket.TicketType type, Object source, Runnable callback, int consumptions) {
      this.type = Objects.requireNonNull(type);
      this.source = Objects.requireNonNull(source);
      this.callback = callback;
      this.consumptions = consumptions;
      Assertions.assertTrue(this.consumptions > 0);
      this.hashCode = this.hashCode0();
   }

   public Object getSource() {
      return this.source;
   }

   public ItemTicket.TicketType getType() {
      return this.type;
   }

   public void consumeCallback() {
      int counter = CONSUMPTION_UPDATER.decrementAndGet(this);
      Assertions.assertTrue(counter >= 0, "Counter underflow");
      if (counter == 0) {
         Runnable callback = CALLBACK_UPDATER.getAndSet(this, null);
         if (callback != null) {
            try {
               callback.run();
            } catch (Throwable t) {
               t.printStackTrace();
            }
         }
      }
   }

   @Override
   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else if (o != null && this.getClass() == o.getClass()) {
         ItemTicket that = (ItemTicket)o;
         return this.type == that.type && Objects.equals(this.source, that.source);
      } else {
         return false;
      }
   }

   private int hashCode0() {
      int result = 1;
      result = 31 * result + this.type.hashCode();
      return 31 * result + this.source.hashCode();
   }

   @Override
   public int hashCode() {
      return this.hashCode;
   }

   public static class TicketType {
      public static ItemTicket.TicketType DEPENDENCY = new ItemTicket.TicketType("flowsched:dependency");
      public static ItemTicket.TicketType EXTERNAL = new ItemTicket.TicketType("flowsched:external");
      private final String description;

      public TicketType(String description) {
         this.description = description;
      }

      public String getDescription() {
         return this.description;
      }
   }
}
