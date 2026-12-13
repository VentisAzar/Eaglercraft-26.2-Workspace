package eu.midnightdust.lib.config;

import eu.midnightdust.lib.util.PlatformFunctions;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.tabs.Tab;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;

public class EntryInfo {
   public MidnightConfig.Entry entry;
   public MidnightConfig.Comment comment;
   public MidnightConfig.Condition[] conditions;
   public final Field field;
   public final Class<?> dataType;
   public final String modid;
   public final String fieldName;
   public final String translationKey;
   int listIndex;
   Object defaultValue;
   Object value;
   Object function;
   String tempValue;
   boolean inLimits = true;
   Component error;
   AbstractWidget actionButton;
   Tab tab;
   boolean conditionsMet = true;

   public EntryInfo(Field field, String modid) {
      this.field = field;
      this.modid = modid;
      if (field != null) {
         this.fieldName = field.getName();
         this.dataType = MidnightConfig.getUnderlyingType(field);
         this.entry = field.getAnnotation(MidnightConfig.Entry.class);
         this.comment = field.getAnnotation(MidnightConfig.Comment.class);
         this.conditions = field.getAnnotationsByType(MidnightConfig.Condition.class);
      } else {
         this.fieldName = "";
         this.dataType = null;
      }

      if (this.entry != null && !this.entry.name().isEmpty()) {
         this.translationKey = this.entry.name();
      } else if (this.comment != null && !this.comment.name().isEmpty()) {
         this.translationKey = this.comment.name();
      } else {
         this.translationKey = modid + ".midnightconfig." + this.fieldName;
      }
   }

   public void setValue(Object value) {
      if (this.field.getType() != List.class) {
         this.value = value;
         this.tempValue = value.toString();
      } else {
         this.writeList(this.listIndex, value);
         this.tempValue = this.toTemporaryValue();
      }
   }

   public String toTemporaryValue() {
      if (this.field.getType() != List.class) {
         return this.value.toString();
      }

      try {
         return ((List)this.value).get(this.listIndex).toString();
      } catch (Exception ignored) {
         return "";
      }
   }

   public void updateFieldValue() {
      try {
         if (this.field.get(null) != this.value) {
            MidnightConfig.entries.values().forEach(EntryInfo::updateConditions);
         }

         if (this.entry != null) {
            this.field.set(null, this.value);
         }
      } catch (IllegalAccessException var2) {
      }
   }

   public void updateConditions() {
      boolean prevConditionState = this.conditionsMet;
      if (this.conditions.length > 0) {
         this.conditionsMet = true;
      }

      for (MidnightConfig.Condition condition : this.conditions) {
         if (!condition.requiredModId().isEmpty() && !PlatformFunctions.isModLoaded(condition.requiredModId())) {
            this.conditionsMet = false;
         }

         String requiredOption = condition.requiredOption().contains(":") ? condition.requiredOption() : this.modid + ":" + condition.requiredOption();
         Optional.ofNullable(MidnightConfig.entries.get(requiredOption))
            .ifPresent(info -> this.conditionsMet = this.conditionsMet & List.of(condition.requiredValue()).contains(info.tempValue));
         if (!this.conditionsMet) {
            break;
         }
      }

      if (prevConditionState != this.conditionsMet) {
         MidnightConfig.configInstances.get(this.modid).reloadScreen = true;
      }
   }

   public <T> void writeList(int index, T value) {
      List<T> list = (List<T>)this.value;
      if (index >= list.size()) {
         list.add(value);
      } else {
         list.set(index, value);
      }
   }

   public Tooltip getTooltip(boolean isButton) {
      String key = this.translationKey + (!isButton ? ".label" : "") + ".tooltip";
      return Tooltip.create(
         (Component)(isButton && this.error != null ? this.error : (Language.getInstance().has(key) ? Component.translatable(key) : Component.empty()))
      );
   }
}
