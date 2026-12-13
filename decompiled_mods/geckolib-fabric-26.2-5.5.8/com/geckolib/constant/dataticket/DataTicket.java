package com.geckolib.constant.dataticket;

import com.google.common.reflect.TypeToken;
import it.unimi.dsi.fastutil.Pair;
import java.lang.reflect.Type;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

public class DataTicket<D> {
   static final Map<Pair<Type, String>, DataTicket<?>> IDENTITY_CACHE = new ConcurrentHashMap<>();
   private final String id;
   private final Type dataType;

   DataTicket(String id, Type dataType) {
      this.id = id;
      this.dataType = dataType;
   }

   public static <D> DataTicket<D> create(String id, Class<? extends D> objectType) {
      return create(id, TypeToken.of(objectType));
   }

   public static <D> DataTicket<D> create(String id, TypeToken<D> token) {
      return (DataTicket<D>)IDENTITY_CACHE.computeIfAbsent(Pair.of(token.getType(), id), var2 -> new DataTicket(id, token.getType()));
   }

   public String id() {
      return this.id;
   }

   public Type dataType() {
      return this.dataType;
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.id, this.dataType);
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else {
         return !(obj instanceof DataTicket<?> other) ? false : this.dataType == other.dataType && this.id.equals(other.id);
      }
   }

   @Override
   public String toString() {
      return "DataTicket{" + this.id + ": " + this.dataType.getTypeName() + "}";
   }
}
