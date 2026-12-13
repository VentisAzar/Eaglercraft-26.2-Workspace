package com.geckolib.loading.definition.animation;

import com.google.gson.JsonDeserializer;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public sealed interface DoubleOrString permits DoubleOrString.DoubleValue, DoubleOrString.StringValue {
   boolean isDouble();

   double doubleValue();

   String stringValue();

   static JsonDeserializer<DoubleOrString> gsonDeserializer() throws JsonParseException {
      return (json, var1, context) -> {
         if (json instanceof JsonPrimitive primitive) {
            return primitive.isString() ? new DoubleOrString.StringValue(primitive.getAsString()) : new DoubleOrString.DoubleValue(primitive.getAsDouble());
         } else {
            throw new JsonParseException("DoubleOrString encountered invalid format, expected either String or double: " + json);
         }
      };
   }

   record DoubleValue(double doubleValue) implements DoubleOrString {
      @Override
      public boolean isDouble() {
         return true;
      }

      @Override
      public String stringValue() {
         throw new IllegalStateException("Attempted to retrieve a String value from a double-type DoubleOrString!");
      }
   }

   record StringValue(String stringValue) implements DoubleOrString {
      @Override
      public boolean isDouble() {
         return false;
      }

      @Override
      public double doubleValue() {
         throw new IllegalStateException("Attempted to retrieve a double value from a String-type DoubleOrString!");
      }
   }
}
