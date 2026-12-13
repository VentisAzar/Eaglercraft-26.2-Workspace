package dev.architectury.event;

public enum EventPriority {
   HIGHEST,
   HIGH,
   NORMAL,
   LOW,
   LOWEST;

   public static final EventPriority DEFAULT = NORMAL;
}
