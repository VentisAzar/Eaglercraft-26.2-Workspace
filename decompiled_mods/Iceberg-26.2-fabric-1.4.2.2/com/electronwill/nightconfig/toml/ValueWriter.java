package com.electronwill.nightconfig.toml;

import com.electronwill.nightconfig.core.Config;
import com.electronwill.nightconfig.core.NullObject;
import com.electronwill.nightconfig.core.io.CharacterOutput;
import com.electronwill.nightconfig.core.io.WritingException;
import java.time.temporal.Temporal;
import java.util.Iterator;
import java.util.List;

final class ValueWriter {
   private static void writeString(String string, CharacterOutput output, TomlWriter writer) {
      if (writer.writesLiteral(string)) {
         StringWriter.writeLiteral(string, output);
      } else {
         StringWriter.writeBasic(string, output);
      }
   }

   static void write(Object value, CharacterOutput output, TomlWriter writer) {
      if (value instanceof Config) {
         TableWriter.writeInline((Config)value, output, writer);
      } else if (value instanceof List) {
         List<?> list = (List<?>)value;
         if (!list.isEmpty() && list.get(0) instanceof Config) {
            Iterator<?> iterator = list.iterator();

            while (iterator.hasNext()) {
               Object table = iterator.next();
               TableWriter.writeInline((Config)table, output, writer);
               if (iterator.hasNext()) {
                  output.write(ArrayWriter.ELEMENT_SEPARATOR);
               }
            }
         } else {
            ArrayWriter.write((List<?>)value, output, writer);
         }
      } else if (value instanceof CharSequence) {
         writeString(value.toString(), output, writer);
      } else if (value instanceof Enum) {
         writeString(((Enum)value).name(), output, writer);
      } else if (value instanceof Temporal) {
         TemporalWriter.write((Temporal)value, output);
      } else if (!(value instanceof Float) && !(value instanceof Double)) {
         if (!(value instanceof Number) && !(value instanceof Boolean)) {
            if (value != null && value != NullObject.NULL_OBJECT) {
               throw new WritingException("Unsupported value type: " + value.getClass());
            }

            throw new WritingException("TOML doesn't support null values");
         }

         output.write(value.toString());
      } else {
         double d = ((Number)value).doubleValue();
         if (Double.isNaN(d)) {
            output.write("nan");
         } else if (d == Double.POSITIVE_INFINITY) {
            output.write("+inf");
         } else if (d == Double.NEGATIVE_INFINITY) {
            output.write("-inf");
         } else {
            output.write(value.toString());
         }
      }
   }

   private ValueWriter() {
   }
}
