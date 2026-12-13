package com.frikinjay.almanac.util;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;

public class EntityEquipmentTracker {
   public static final EquipmentSlot[] SLOTS = EquipmentSlot.values();

   private static int bit(EquipmentSlot slot) {
      return 1 << slot.ordinal();
   }

   private static PickedSlotsHolder holder(Mob entity) {
      return (PickedSlotsHolder)entity;
   }

   public static void markSlotAsPicked(Mob entity, EquipmentSlot slot) {
      holder(entity).almanac$setPickedSlots(holder(entity).almanac$getPickedSlots() | bit(slot));
   }

   public static boolean isSlotPicked(Mob entity, EquipmentSlot slot) {
      return (holder(entity).almanac$getPickedSlots() & bit(slot)) != 0;
   }

   public static boolean hasAnyPickedEquipment(Mob entity) {
      return holder(entity).almanac$getPickedSlots() != 0;
   }

   public static void clearSlot(Mob entity, EquipmentSlot slot) {
      holder(entity).almanac$setPickedSlots(holder(entity).almanac$getPickedSlots() & ~bit(slot));
   }

   public static void clearAllSlots(Mob entity) {
      holder(entity).almanac$setPickedSlots(0);
   }
}
