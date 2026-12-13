package net.caffeinemc.mods.lithium.common.entity;

import it.unimi.dsi.fastutil.objects.Object2ByteOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2ByteOpenHashMap;
import it.unimi.dsi.fastutil.objects.ReferenceReferenceImmutablePair;
import java.util.function.BiPredicate;
import java.util.function.Supplier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import org.jetbrains.annotations.Nullable;

public class EntityClassGroup {
   private static final byte ABSENT_VALUE = 3;
   private final BiPredicate<Class<?>, Supplier<EntityType<?>>> classAndTypeFitEvaluator;
   private volatile Reference2ByteOpenHashMap<Class<?>> class2GroupContains;
   @Nullable
   private volatile Object2ByteOpenHashMap<ReferenceReferenceImmutablePair<Class<?>, EntityType<?>>> containedClassAndTypePairs;

   public EntityClassGroup(BiPredicate<Class<?>, Supplier<EntityType<?>>> classAndTypeFitEvaluator) {
      this.classAndTypeFitEvaluator = classAndTypeFitEvaluator;
      this.clear();
   }

   public void clear() {
      Reference2ByteOpenHashMap<Class<?>> newMap = new Reference2ByteOpenHashMap();
      newMap.defaultReturnValue((byte)3);
      this.class2GroupContains = newMap;
      this.containedClassAndTypePairs = null;
   }

   public boolean contains(Entity entity) {
      return this.contains(entity.getClass(), entity.getType());
   }

   public boolean contains(Class<?> entityClass, EntityType<?> entityType) {
      byte contains = this.class2GroupContains.getByte(entityClass);
      return contains < 2 ? contains == 1 : this.checkDetailedContains(entityClass, entityType, contains);
   }

   private boolean checkDetailedContains(Class<?> entityClass, EntityType<?> entityType, byte contains) {
      if (contains == 3) {
         return this.testAndAddClass(entityClass, entityType);
      }

      Object2ByteOpenHashMap<ReferenceReferenceImmutablePair<Class<?>, EntityType<?>>> map = this.containedClassAndTypePairs;
      if (map != null) {
         contains = map.getByte(ReferenceReferenceImmutablePair.of(entityClass, entityType));
         if (contains != 3) {
            return contains == 1;
         }
      }

      return this.testAndAddClass(entityClass, entityType);
   }

   boolean testAndAddClass(Class<?> entityClass, EntityType<?> entityType) {
      synchronized (this) {
         byte containsInfo = this.class2GroupContains.getByte(entityClass);
         Object2ByteOpenHashMap<ReferenceReferenceImmutablePair<Class<?>, EntityType<?>>> pairMap = this.containedClassAndTypePairs;
         if (containsInfo != 0 && containsInfo != 1) {
            if (containsInfo == 2 && pairMap != null) {
               containsInfo = pairMap.getByte(ReferenceReferenceImmutablePair.of(entityClass, entityType));
               if (containsInfo == 0 || containsInfo == 1) {
                  return containsInfo == 1;
               }
            }

            boolean[] accessedEntityType = new boolean[1];
            Supplier<EntityType<?>> entityTypeSupplier = () -> {
               accessedEntityType[0] = true;
               return entityType;
            };
            boolean contains = this.classAndTypeFitEvaluator.test(entityClass, entityTypeSupplier);
            containsInfo = (byte)(contains ? 1 : 0);
            if (accessedEntityType[0]) {
               Object2ByteOpenHashMap<ReferenceReferenceImmutablePair<Class<?>, EntityType<?>>> newPairMap = this.containedClassAndTypePairs;
               newPairMap = newPairMap == null ? new Object2ByteOpenHashMap() : newPairMap.clone();
               newPairMap.defaultReturnValue((byte)3);
               newPairMap.put(ReferenceReferenceImmutablePair.of(entityClass, entityType), containsInfo);
               this.containedClassAndTypePairs = newPairMap;
               containsInfo = (byte)2;
            }

            byte previousContainsInfo = this.class2GroupContains.getByte(entityClass);
            if (previousContainsInfo != 3 && previousContainsInfo != containsInfo) {
               throw new IllegalStateException(
                  "Entity class group class fit evaluator must be a pure function! Class fit for "
                     + entityClass
                     + " changed from "
                     + previousContainsInfo
                     + " to "
                     + containsInfo
                     + " when evaluating for "
                     + entityType
                     + "!"
               );
            }

            if (previousContainsInfo == 3) {
               Reference2ByteOpenHashMap<Class<?>> newMap = this.class2GroupContains.clone();
               newMap.defaultReturnValue((byte)3);
               newMap.put(entityClass, containsInfo);
               this.class2GroupContains = newMap;
            }

            return contains;
         } else {
            return containsInfo == 1;
         }
      }
   }
}
