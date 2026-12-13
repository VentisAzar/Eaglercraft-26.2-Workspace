package net.caffeinemc.mods.sodium.client.render.chunk.translucent_sorting;

import net.caffeinemc.mods.sodium.client.render.chunk.DeferMode;

public enum SortBehavior {
   OFF("OFF", SortBehavior.SortMode.NONE),
   STATIC("S", SortBehavior.SortMode.STATIC),
   DYNAMIC_DEFER_ALWAYS("DF", SortBehavior.PriorityMode.NONE, DeferMode.ALWAYS),
   DYNAMIC_DEFER_NEARBY_ONE_FRAME("N1", SortBehavior.PriorityMode.NEARBY, DeferMode.ONE_FRAME),
   DYNAMIC_DEFER_NEARBY_ZERO_FRAMES("N0", SortBehavior.PriorityMode.NEARBY, DeferMode.ZERO_FRAMES),
   DYNAMIC_DEFER_ALL_ONE_FRAME("A1", SortBehavior.PriorityMode.ALL, DeferMode.ONE_FRAME),
   DYNAMIC_DEFER_ALL_ZERO_FRAMES("A0", SortBehavior.PriorityMode.ALL, DeferMode.ZERO_FRAMES);

   private final String shortName;
   private final SortBehavior.SortMode sortMode;
   private final SortBehavior.PriorityMode priorityMode;
   private final DeferMode deferMode;

   SortBehavior(String shortName, SortBehavior.SortMode sortMode, SortBehavior.PriorityMode priorityMode, DeferMode deferMode) {
      this.shortName = shortName;
      this.sortMode = sortMode;
      this.priorityMode = priorityMode;
      this.deferMode = deferMode;
   }

   SortBehavior(String shortName, SortBehavior.SortMode sortMode) {
      this(shortName, sortMode, null, null);
   }

   SortBehavior(String shortName, SortBehavior.PriorityMode priorityMode, DeferMode deferMode) {
      this(shortName, SortBehavior.SortMode.DYNAMIC, priorityMode, deferMode);
   }

   public String getShortName() {
      return this.shortName;
   }

   public SortBehavior.SortMode getSortMode() {
      return this.sortMode;
   }

   public SortBehavior.PriorityMode getPriorityMode() {
      return this.priorityMode;
   }

   public DeferMode getDeferMode() {
      return this.deferMode;
   }

   public enum PriorityMode {
      NONE,
      NEARBY,
      ALL;
   }

   public enum SortMode {
      NONE,
      STATIC,
      DYNAMIC;
   }
}
