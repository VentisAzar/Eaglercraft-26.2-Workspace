package com.ishland.c2me.rewrites.chunksystem.common;

import com.ishland.flowsched.scheduler.ItemTicket.TicketType;

public class TicketTypeExtension {
   public static final TicketType VANILLA_LEVEL = new TicketType("c2me:vanilla_level");
   public static final TicketType VANILLA_DEFERRED_LOAD = new TicketType("c2me:vanilla_deferred_load");
   public static final TicketType ONDEMAND_LOAD = new TicketType("c2me:ondemand_load");
   public static final TicketType LIGHT_TICKET = new TicketType("c2me:light_ticket");

   private TicketTypeExtension() {
   }
}
