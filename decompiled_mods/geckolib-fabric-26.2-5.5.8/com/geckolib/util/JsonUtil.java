package com.geckolib.util;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.datafixers.util.Either;
import it.unimi.dsi.fastutil.ints.Int2ObjectFunction;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.lang.reflect.Array;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public final class JsonUtil {
   public static double worldToModelUnits(double value) {
      return value * 16.0;
   }

   public static double modelToWorldUnits(double value) {
      return value / 16.0;
   }

   public static <L, R> @Nullable Either<@Nullable L, @Nullable R> getEither(
      JsonObject obj,
      Predicate<JsonObject> leftPredicate,
      Predicate<JsonObject> rightPredicate,
      Function<JsonObject, @Nullable L> leftFactory,
      Function<JsonObject, @Nullable R> rightFactory
   ) {
      return getEither(obj, null, leftPredicate, rightPredicate, leftFactory, rightFactory);
   }

   public static <L, R> @Nullable Either<@Nullable L, @Nullable R> getEither(
      JsonObject obj,
      @Nullable Predicate<JsonObject> nullPredicate,
      Predicate<JsonObject> leftPredicate,
      Predicate<JsonObject> rightPredicate,
      Function<JsonObject, @Nullable L> leftFactory,
      Function<JsonObject, @Nullable R> rightFactory
   ) {
      if (nullPredicate != null && nullPredicate.test(obj)) {
         return null;
      } else if (leftPredicate.test(obj)) {
         return Either.left(leftFactory.apply(obj));
      } else if (rightPredicate.test(obj)) {
         return Either.right(rightFactory.apply(obj));
      } else {
         throw new JsonParseException("Invalid Json object, contained value was neither of the two possible formats!");
      }
   }

   public static @Nullable Vec3 jsonToVec3(@Nullable JsonElement element) {
      if (element == null) {
         return null;
      }

      if (element.isJsonArray()) {
         return arrayToVec(jsonArrayToDoubleArray(element.getAsJsonArray()));
      }

      if (element.isJsonObject()) {
         JsonObject object = element.getAsJsonObject();
         if (object.has("x") && object.has("y") && object.has("z")) {
            return new Vec3(GsonHelper.getAsDouble(object, "x"), GsonHelper.getAsDouble(object, "y"), GsonHelper.getAsDouble(object, "z"));
         } else {
            throw new IllegalStateException("Json object input must have x, y, and z properties to parse into a Vec3: " + element);
         }
      } else {
         throw new IllegalStateException("Json input must be an array or object to parse into a Vec3: " + element);
      }
   }

   public static double[] jsonArrayToDoubleArray(@Nullable JsonArray array) throws JsonParseException {
      if (array == null) {
         return new double[3];
      }

      double[] output = new double[array.size()];

      for (int i = 0; i < array.size(); i++) {
         output[i] = array.get(i).getAsDouble();
      }

      return output;
   }

   public static <T> T @Nullable [] jsonArrayToObjectArray(@Nullable JsonArray array, JsonDeserializationContext context, Class<T> objectClass) {
      if (array == null) {
         return null;
      }

      T[] objArray = (T[])Array.newInstance(objectClass, array.size());

      for (int i = 0; i < array.size(); i++) {
         objArray[i] = (T)context.deserialize(array.get(i), objectClass);
      }

      return objArray;
   }

   public static <T> T @Nullable [] jsonArrayToObjectArray(
      @Nullable JsonArray array, Int2ObjectFunction<T[]> arrayFactory, Function<JsonElement, @Nullable T> mappingFunction
   ) {
      if (array == null) {
         return null;
      }

      T[] objArray = (T[])arrayFactory.apply(array.size());

      for (int i = 0; i < array.size(); i++) {
         T object = mappingFunction.apply(array.get(i));
         if (object != null) {
            objArray[i] = object;
         }
      }

      return objArray;
   }

   public static <T> List<T> jsonArrayToList(@Nullable JsonArray array, Function<JsonElement, T> elementTransformer) {
      if (array == null) {
         return new ObjectArrayList();
      }

      List<T> list = new ObjectArrayList(array.size());

      for (JsonElement element : array) {
         list.add(elementTransformer.apply(element));
      }

      return list;
   }

   public static <T> @Nullable Map<String, T> jsonObjToMap(@Nullable JsonObject obj, JsonDeserializationContext context, Class<T> objectType) {
      if (obj == null) {
         return null;
      }

      Map<String, T> map = new Object2ObjectOpenHashMap(obj.size());

      for (Entry<String, JsonElement> entry : obj.entrySet()) {
         map.put(entry.getKey(), (T)context.deserialize(entry.getValue(), objectType));
      }

      return map;
   }

   public static <T> @Nullable Map<String, T> jsonObjToPrimitiveMap(
      @Nullable JsonObject obj, JsonDeserializationContext context, Function<JsonElement, T> mappingFunction
   ) {
      if (obj == null) {
         return null;
      }

      Map<String, T> map = new Object2ObjectOpenHashMap(obj.size());

      for (Entry<String, JsonElement> entry : obj.entrySet()) {
         map.put(entry.getKey(), mappingFunction.apply(entry.getValue()));
      }

      return map;
   }

   public static @Nullable Long getOptionalLong(JsonObject obj, String elementName) {
      return obj.has(elementName) ? GsonHelper.getAsLong(obj, elementName) : null;
   }

   public static @Nullable Boolean getOptionalBoolean(JsonObject obj, String elementName) {
      return obj.has(elementName) ? GsonHelper.getAsBoolean(obj, elementName) : null;
   }

   public static @Nullable Float getOptionalFloat(JsonObject obj, String elementName) {
      return obj.has(elementName) ? GsonHelper.getAsFloat(obj, elementName) : null;
   }

   public static @Nullable Double getOptionalDouble(JsonObject obj, String elementName) {
      return obj.has(elementName) ? GsonHelper.getAsDouble(obj, elementName) : null;
   }

   public static @Nullable Integer getOptionalInteger(JsonObject obj, String elementName) {
      return obj.has(elementName) ? GsonHelper.getAsInt(obj, elementName) : null;
   }

   public static Vec3 arrayToVec(double[] array) {
      double x;
      double y;
      double z;
      if (array.length == 1) {
         x = y = z = array[0];
      } else {
         x = array[0];
         y = array[1];
         z = array[2];
      }

      return x == 0.0 && y == 0.0 && z == 0.0 ? Vec3.ZERO : new Vec3(x, y, z);
   }

   private JsonUtil() {
   }
}
