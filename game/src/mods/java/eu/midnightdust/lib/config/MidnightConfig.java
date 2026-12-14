package eu.midnightdust.lib.config;

import com.google.gson.ExclusionStrategy;
import com.google.gson.FieldAttributes;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import eu.midnightdust.lib.util.PlatformFunctions;
import java.awt.Color;
import java.io.IOException;
import java.lang.annotation.ElementType;
import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.AbstractMap.SimpleEntry;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.Nullable;

public abstract class MidnightConfig {
   private static final Pattern INTEGER_ONLY = Pattern.compile("(-?[0-9]*)");
   private static final Pattern DECIMAL_ONLY = Pattern.compile("-?(\\d+\\.?\\d*|\\d*\\.?\\d+|\\.)");
   private static final Pattern HEXADECIMAL_ONLY = Pattern.compile("(-?[#0-9a-fA-F]*)");
   private static final Gson gson = new GsonBuilder()
      .excludeFieldsWithModifiers(new int[]{128})
      .excludeFieldsWithModifiers(new int[]{2})
      .excludeFieldsWithModifiers(new int[]{16})
      .addSerializationExclusionStrategy(new ExclusionStrategy() {
         public boolean shouldSkipClass(Class<?> clazz) {
            return false;
         }

         public boolean shouldSkipField(FieldAttributes fieldAttributes) {
            return fieldAttributes.getAnnotation(MidnightConfig.Entry.class) == null;
         }
      })
      .registerTypeAdapter(Identifier.class, new TypeAdapter<Identifier>() {
         public void write(JsonWriter out, Identifier id) throws IOException {
            out.value(id.toString());
         }

         public Identifier read(JsonReader in) throws IOException {
            return Identifier.parse(in.nextString());
         }
      })
      .setPrettyPrinting()
      .create();
   protected static final Map<String, EntryInfo> entries = Collections.synchronizedMap(new LinkedHashMap<>());
   public static final Map<String, MidnightConfig> configInstances = new HashMap<>();
   protected String modid;
   protected boolean reloadScreen = false;
   public Class<? extends MidnightConfig> configClass;

   protected static <T extends MidnightConfig> T createInstance(String modid, Class<T> configClass) {
      try {
         T instance = (T)configClass.getDeclaredConstructor().newInstance();
         instance.modid = modid;
         instance.configClass = configClass;
         configInstances.put(modid, instance);
         return instance;
      } catch (Exception e) {
         throw new RuntimeException(e);
      }
   }

   public static <T extends MidnightConfig> T register(String modid, Class<T> config) {
      T instance = createInstance(modid, config);

      for (Field field : config.getFields()) {
         if ((field.isAnnotationPresent(MidnightConfig.Entry.class) || field.isAnnotationPresent(MidnightConfig.Comment.class))
            && !field.isAnnotationPresent(MidnightConfig.Server.class)
            && !field.isAnnotationPresent(MidnightConfig.Hidden.class)
            && PlatformFunctions.isClientEnv()) {
            instance.addClientEntry(field, new EntryInfo(field, modid));
         }
      }

      instance.loadValuesFromJson();
      return instance;
   }

   @Deprecated
   public static void init(String modid, Class<? extends MidnightConfig> config) {
      register(modid, config);
   }

   protected void addClientEntry(Field field, EntryInfo info) {
      MidnightConfig.Entry e = info.entry;
      if (e != null && info.dataType != null) {
         if (info.dataType == int.class) {
            textField(info, Integer::parseInt, INTEGER_ONLY, (int)e.min(), (int)e.max(), true);
         } else if (info.dataType == float.class) {
            textField(info, Float::parseFloat, DECIMAL_ONLY, (float)e.min(), (float)e.max(), false);
         } else if (info.dataType == double.class) {
            textField(info, Double::parseDouble, DECIMAL_ONLY, e.min(), e.max(), false);
         } else if (info.dataType == String.class || info.dataType == Identifier.class) {
            textField(info, String::length, null, Math.min(e.min(), 0.0), Math.max(e.max(), 1.0), true);
         } else if (info.dataType == boolean.class) {
            Function<Object, Component> func = value -> Component.translatable((Boolean)value ? "gui.yes" : "gui.no")
               .withStyle((Boolean)value ? ChatFormatting.GREEN : ChatFormatting.RED);
            info.function = new SimpleEntry<net.minecraft.client.gui.components.Button.OnPress, Function<Object, Component>>(button -> {
               info.setValue(!(Boolean)info.value);
               button.setMessage(func.apply(info.value));
            }, func);
         } else if (info.dataType.isEnum()) {
            List<?> values = Arrays.asList(field.getType().getEnumConstants());
            Function<Object, Component> func = value -> this.getEnumTranslatableText(value, info);
            info.function = new SimpleEntry<net.minecraft.client.gui.components.Button.OnPress, Function<Object, Component>>(button -> {
               int index = values.indexOf(info.value) + 1;
               info.setValue(values.get(index >= values.size() ? 0 : index));
               button.setMessage(func.apply(info.value));
            }, func);
         }

         try {
            info.defaultValue = field.get(null);
         } catch (IllegalAccessException var6) {
         }
      }

      entries.put(this.modid + ":" + field.getName(), info);
   }

   public static Class<?> getUnderlyingType(Field field) {
      Class<?> rawType = field.getType();
      if (field.getType() == List.class) {
         rawType = (Class<?>)((ParameterizedType)field.getGenericType()).getActualTypeArguments()[0];
      }

      try {
         return (Class<?>)rawType.getField("TYPE").get(null);
      } catch (NoSuchFieldException | IllegalAccessException ignored) {
         return rawType;
      }
   }

   protected static void textField(EntryInfo info, Function<String, Number> f, Pattern pattern, double min, double max, boolean cast) {
      boolean isNumber = pattern != null;
      info.function = (BiFunction<EditBox, Button, Predicate<String>>)(t, b) -> s -> {
         s = s.trim();
         if ((s.isEmpty() || !isNumber || pattern.matcher(s).matches()) && (info.dataType != Identifier.class || !Identifier.read(s).isError())) {
            Number value = 0;
            boolean inLimits = false;
            info.error = null;
            if ((!isNumber || !s.isEmpty()) && !s.equals("-") && !s.equals(".")) {
               try {
                  value = f.apply(s);
               } catch (NumberFormatException e) {
                  return false;
               }

               inLimits = value.doubleValue() >= min && value.doubleValue() <= max;
               info.error = inLimits
                  ? null
                  : Component.literal(
                        value.doubleValue() < min
                           ? "§cMinimum " + (isNumber ? "value" : "length") + (cast ? " is " + (int)min : " is " + min)
                           : "§cMaximum " + (isNumber ? "value" : "length") + (cast ? " is " + (int)max : " is " + max)
                     )
                     .withStyle(ChatFormatting.RED);
               t.setTooltip(info.getTooltip(true));
            }

            info.tempValue = s;
            t.setTextColor(inLimits ? -1 : -34953);
            info.inLimits = inLimits;
            b.active = entries.values().stream().allMatch(e -> e.inLimits);
            if (inLimits) {
               if (info.dataType == Identifier.class) {
                  info.setValue(Identifier.tryParse(s));
               } else {
                  info.setValue(isNumber ? value : s);
               }
            }

            if (info.entry.isColor()) {
               if (!s.contains("#")) {
                  s = "#" + s;
               }

               if (!HEXADECIMAL_ONLY.matcher(s).matches()) {
                  return false;
               }

               try {
                  info.actionButton.setMessage(Component.literal("⬛").setStyle(Style.EMPTY.withColor(Color.decode(info.tempValue).getRGB())));
               } catch (Exception var15) {
               }
            }

            return true;
         } else {
            return false;
         }
      };
   }

   protected Component getEnumTranslatableText(Object value, EntryInfo info) {
      if (value instanceof StringRepresentable option) {
         return Component.translatable(option.getSerializedName());
      } else {
         assert info.dataType != null;
         String translationKey = "%s.midnightconfig.enum.%s.%s".formatted(this.modid, info.dataType.getSimpleName(), info.toTemporaryValue());
         return Language.getInstance().has(translationKey) ? Component.translatable(translationKey) : Component.literal(info.toTemporaryValue());
      }
   }

   public void loadValuesFromJson() {
      try {
         gson.fromJson(Files.newBufferedReader(this.getJsonFilePath()), this.configClass);
      } catch (Exception e) {
         write(this.modid);
      }

      entries.values().forEach(info -> {
         if (info.field != null && info.entry != null) {
            try {
               info.value = info.field.get(null) == null ? info.defaultValue : info.field.get(null);
               info.tempValue = info.toTemporaryValue();
            } catch (IllegalAccessException var2x) {
            }
         }
      });
      entries.values().forEach(info -> {
         if (info.field != null && info.entry != null && Minecraft.getInstance() != null) {
            Minecraft.getInstance().submit(info::updateConditions);
         }
      });
   }

   public static void write(String modid) {
      configInstances.get(modid).writeChanges(modid);
   }

   @Deprecated
   public void writeChanges(String modid) {
      this.writeChanges();
   }

   public void writeChanges() {
      try {
         Path path;
         if (!Files.exists(path = this.getJsonFilePath())) {
            Files.createFile(path);
         }

         Files.write(path, gson.toJson(this).getBytes());
      } catch (Exception e) {
         e.fillInStackTrace();
      }
   }

   public Path getJsonFilePath() {
      return PlatformFunctions.getConfigDirectory().resolve(this.modid + ".json");
   }

   @Nullable
   public static Object getDefaultValue(String modid, String entry) {
      String key = modid + ":" + entry;
      return entries.containsKey(key) ? entries.get(key).defaultValue : null;
   }

   public void onTabInit(String tabName, MidnightConfigListWidget list, MidnightConfigScreen screen) {
   }

   public static MidnightConfigScreen getScreen(Screen parent, String modid) {
      return configInstances.get(modid).getScreen(parent);
   }

   public MidnightConfigScreen getScreen(Screen parent) {
      return new MidnightConfigScreen(parent, this.modid);
   }

   @Retention(RetentionPolicy.RUNTIME)
   @Target(ElementType.FIELD)
   public @interface Client {
   }

   @Retention(RetentionPolicy.RUNTIME)
   @Target(ElementType.FIELD)
   public @interface Comment {
      boolean centered() default false;

      String category() default "default";

      String name() default "";

      String url() default "";

      @Deprecated
      String requiredMod() default "";
   }

   @Retention(RetentionPolicy.RUNTIME)
   @Repeatable(MidnightConfig.Conditions.class)
   @Target(ElementType.FIELD)
   public @interface Condition {
      String requiredModId() default "";

      String requiredOption() default "";

      String[] requiredValue() default {"true"};

      boolean visibleButLocked() default false;
   }

   @Retention(RetentionPolicy.RUNTIME)
   @Target(ElementType.FIELD)
   public @interface Conditions {
      MidnightConfig.Condition[] value();
   }

   @Retention(RetentionPolicy.RUNTIME)
   @Target(ElementType.FIELD)
   public @interface Entry {
      int width() default 400;

      double min() default Double.MIN_NORMAL;

      double max() default Double.MAX_VALUE;

      String name() default "";

      int selectionMode() default -1;

      int fileChooserType() default 0;

      String[] fileExtensions() default {"*"};

      int idMode() default -1;

      boolean isColor() default false;

      boolean isSlider() default false;

      int precision() default 100;

      String category() default "default";

      @Deprecated
      String requiredMod() default "";
   }

   @Retention(RetentionPolicy.RUNTIME)
   @Target(ElementType.FIELD)
   public @interface Hidden {
   }

   @Retention(RetentionPolicy.RUNTIME)
   @Target(ElementType.FIELD)
   public @interface Server {
   }
}
