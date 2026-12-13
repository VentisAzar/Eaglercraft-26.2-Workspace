package dev.isxander.controlify.server;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

public enum ServerPolicies {
   REACH_AROUND("reachAround", true),
   DISABLE_FLY_DRIFTING("disableFlyDrifting", false),
   ANALOGUE_MOVEMENT("analogueMovement", true);

   private static final Map<String, ServerPolicies> BY_ID = Arrays.stream(values()).collect(Collectors.toMap(ServerPolicies::getId, e -> (ServerPolicies)e));
   private final String id;
   private ServerPolicy value;
   private final boolean unsetValue;

   ServerPolicies(String id, boolean unsetValue) {
      this.id = id;
      this.value = ServerPolicy.UNSET;
      this.unsetValue = unsetValue;
   }

   public boolean get() {
      return switch (this.value) {
         case ALLOWED -> true;
         case DISALLOWED -> false;
         case UNSET -> this.unsetValue;
      };
   }

   public boolean getUnsetValue() {
      return this.unsetValue;
   }

   public boolean isUnset() {
      return this.value == ServerPolicy.UNSET;
   }

   public ServerPolicy getPolicy() {
      return this.value;
   }

   public void set(ServerPolicy value) {
      this.value = value;
   }

   public String getId() {
      return this.id;
   }

   public static ServerPolicies getById(String id) {
      return BY_ID.get(id);
   }

   public static void unsetAll() {
      for (ServerPolicies policy : values()) {
         policy.set(ServerPolicy.UNSET);
      }
   }
}
