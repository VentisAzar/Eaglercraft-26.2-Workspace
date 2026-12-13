package team.creative.ambientsounds.condition;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.google.gson.annotations.JsonAdapter;
import it.unimi.dsi.fastutil.doubles.DoubleArrayList;
import it.unimi.dsi.fastutil.doubles.DoubleList;
import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map.Entry;
import team.creative.ambientsounds.environment.AmbientEnvironment;
import team.creative.creativecore.common.util.math.interpolation.LinearInterpolation;
import team.creative.creativecore.common.util.math.vec.Vec1d;
import team.creative.creativecore.common.util.type.list.TupleList;

@JsonAdapter(AmbientTime.Serializer.class)
public abstract class AmbientTime {
   public static final HashMap<String, AmbientTime.AmbientTimePremade> PREMADE = new HashMap<>();
   public static final double ANGLE_TO_TIME = 0.06666666666666667;
   public static final double TIME_TO_ANGLE = 15.0;
   public static final double FADE = 1.0;
   public static final AmbientTime NONE = new AmbientTime() {
      @Override
      public double value(AmbientEnvironment env) {
         return 0.0;
      }

      @Override
      public JsonElement toJson() {
         return new JsonArray();
      }
   };
   public static final AmbientTime.AmbientTimePremade DAY = new AmbientTime.AmbientTimePremade("day", 1.0, 6.0, 18.0);
   public static final AmbientTime.AmbientTimePremade NIGHT = new AmbientTime.AmbientTimePremade(
      "night", 0.0, 1.0, 4.0, 1.0, 5.0, 0.0, 19.0, 0.0, 19.0, 1.0, 24.0, 1.0
   );
   public static final AmbientTime.AmbientTimePremade SUNRISE = new AmbientTime.AmbientTimePremade("sunrise", 1.0, 5.0, 6.0);
   public static final AmbientTime.AmbientTimePremade SUNSET = new AmbientTime.AmbientTimePremade("sunset", 1.0, 18.0, 19.0);
   public static final AmbientTime.AmbientTimePremade NOON = new AmbientTime.AmbientTimePremade("noon", 0.5, 10.5, 13.5);
   public static final AmbientTime.AmbientTimePremade MIDNIGHT = new AmbientTime.AmbientTimePremade(
      "midnight", 0.0, 1.0, 1.0, 1.0, 1.5, 0.0, 22.5, 0.0, 23.0, 1.0, 24.0, 1.0
   );

   public abstract double value(AmbientEnvironment var1);

   public abstract JsonElement toJson();

   public static class AmbientTimeHour extends AmbientTime {
      private final LinearInterpolation<Vec1d> interpolation;
      private final double[] times;

      public AmbientTimeHour(double... times) {
         this.times = times;
         if (times.length % 2 != 0) {
            throw new IllegalArgumentException("Invalid times " + Arrays.toString(times) + " cannot calculate ambient time");
         }

         TupleList<Double, Vec1d> points = new TupleList();
         if (times[times.length - 2] < 24.0) {
            points.add(times[times.length - 2] - 24.0, new Vec1d(times[times.length - 1]));
         }

         for (int i = 0; i < times.length; i += 2) {
            points.add(times[i], new Vec1d(times[i + 1]));
         }

         if (times[0] > 0.0) {
            points.add(times[0] + 24.0, new Vec1d(times[1]));
         }

         this.interpolation = new LinearInterpolation(points);
      }

      @Override
      public double value(AmbientEnvironment env) {
         return ((Vec1d)this.interpolation.valueAt(env.dayTimeHour)).x;
      }

      @Override
      public JsonElement toJson() {
         JsonObject object = new JsonObject();

         for (int i = 0; i < this.times.length; i += 2) {
            object.add(this.times[i] + "", new JsonPrimitive(this.times[i + 1]));
         }

         return object;
      }
   }

   public static class AmbientTimeMulti extends AmbientTime {
      public final AmbientTime.AmbientTimePremade[] times;

      public AmbientTimeMulti(AmbientTime.AmbientTimePremade... times) {
         this.times = times;
      }

      @Override
      public double value(AmbientEnvironment env) {
         double value = 0.0;

         for (int i = 0; i < this.times.length; i++) {
            value = Math.max(value, this.times[i].value(env));
         }

         return value;
      }

      @Override
      public JsonElement toJson() {
         JsonArray array = new JsonArray(this.times.length);

         for (int i = 0; i < this.times.length; i++) {
            array.add(this.times[i].name);
         }

         return array;
      }
   }

   public static class AmbientTimePremade extends AmbientTime.AmbientTimeHour {
      public final String name;

      public AmbientTimePremade(String name, double fade, double begin, double end) {
         super(begin, 0.0, begin + fade, 1.0, end - fade, 1.0, end, 0.0);
         this.name = name;
         PREMADE.put(name, this);
      }

      public AmbientTimePremade(String name, double... times) {
         super(times);
         this.name = name;
         PREMADE.put(name, this);
      }

      @Override
      public JsonElement toJson() {
         return new JsonPrimitive(this.name);
      }
   }

   public static class AmbientTimeSunAngle extends AmbientTime {
      private final LinearInterpolation<Vec1d> interpolation;
      private final double[] times;

      public AmbientTimeSunAngle(double... times) {
         this.times = times;
         if (times.length % 2 != 0) {
            throw new IllegalArgumentException("Invalid times " + Arrays.toString(times) + " cannot calculate ambient time");
         }

         TupleList<Double, Vec1d> points = new TupleList();
         points.add(times[times.length - 2] - 360.0, new Vec1d(times[times.length - 1]));

         for (int i = 0; i < times.length; i += 2) {
            points.add(times[i], new Vec1d(times[i + 1]));
         }

         points.add(times[0] + 360.0, new Vec1d(times[1]));
         this.interpolation = new LinearInterpolation(points);
      }

      @Override
      public double value(AmbientEnvironment env) {
         return ((Vec1d)this.interpolation.valueAt(env.sunAngle)).x;
      }

      @Override
      public JsonElement toJson() {
         JsonObject object = new JsonObject();
         object.add("type", new JsonPrimitive("angle"));

         for (int i = 0; i < this.times.length; i += 2) {
            object.add(this.times[i] + "", new JsonPrimitive(this.times[i + 1]));
         }

         return object;
      }
   }

   public static class Serializer implements JsonDeserializer<AmbientTime>, JsonSerializer<AmbientTime> {
      public JsonElement serialize(AmbientTime src, Type typeOfSrc, JsonSerializationContext context) {
         return src.toJson();
      }

      public AmbientTime deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
         if (json.isJsonPrimitive()) {
            if (!json.getAsJsonPrimitive().isString()) {
               throw new JsonParseException("Invalid json element given " + json);
            } else {
               AmbientTime.AmbientTimePremade premade = AmbientTime.PREMADE.get(json.getAsString());
               if (premade == null) {
                  throw new JsonParseException("Invalid time given " + json);
               } else {
                  return premade;
               }
            }
         } else if (json.isJsonArray()) {
            JsonArray array = json.getAsJsonArray();
            if (array.isEmpty()) {
               return AmbientTime.NONE;
            }

            AmbientTime.AmbientTimePremade[] content = new AmbientTime.AmbientTimePremade[array.size()];

            for (int i = 0; i < content.length; i++) {
               AmbientTime.AmbientTimePremade premade = AmbientTime.AmbientTimePremade.PREMADE.get(array.get(i).getAsString());
               if (premade == null) {
                  throw new JsonParseException("Invalid time given " + array.get(i));
               }

               content[i] = premade;
            }

            return new AmbientTime.AmbientTimeMulti(content);
         } else {
            if (!json.isJsonObject()) {
               throw new JsonParseException("Invalid json element given " + json);
            }

            JsonObject object = json.getAsJsonObject();
            DoubleList list = new DoubleArrayList();

            for (Entry<String, JsonElement> entry : object.entrySet()) {
               try {
                  list.add(Double.parseDouble(entry.getKey()));
                  list.add(entry.getValue().getAsDouble());
               } catch (NumberFormatException var9) {
               }
            }

            return object.has("type") && object.get("type").getAsString().equalsIgnoreCase("angle")
               ? new AmbientTime.AmbientTimeSunAngle(list.toDoubleArray())
               : new AmbientTime.AmbientTimeHour(list.toDoubleArray());
         }
      }
   }
}
