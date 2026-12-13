package com.electronwill.nightconfig.toml;

import com.electronwill.nightconfig.core.UnmodifiableCommentedConfig;
import com.electronwill.nightconfig.core.UnmodifiableConfig;
import com.electronwill.nightconfig.core.io.CharacterOutput;
import com.electronwill.nightconfig.core.io.WritingException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map.Entry;

final class TableWriter {
   private static final char[] KEY_VALUE_SEPARATOR = new char[]{' ', '=', ' '};
   private static final char[] INLINE_ENTRY_SEPARATOR = ArrayWriter.ELEMENT_SEPARATOR;
   private static final char[] ARRAY_OF_TABLES_NAME_BEGIN = new char[]{'[', '['};
   private static final char[] ARRAY_OF_TABLES_NAME_END = new char[]{']', ']'};
   private static final char[] TABLE_NAME_BEGIN = new char[]{'['};
   private static final char[] TABLE_NAME_END = new char[]{']'};

   static void writeInline(UnmodifiableConfig config, CharacterOutput output, TomlWriter writer) {
      output.write('{');
      Iterator<Entry<String, Object>> iterator = config.valueMap().entrySet().iterator();

      while (iterator.hasNext()) {
         Entry<String, Object> entry = iterator.next();
         String key = entry.getKey();
         Object value = entry.getValue();
         writer.writeKey(key, output);
         output.write(KEY_VALUE_SEPARATOR);
         ValueWriter.write(value, output, writer);
         if (iterator.hasNext()) {
            output.write(INLINE_ENTRY_SEPARATOR);
         }
      }

      output.write('}');
   }

   static void writeNormal(UnmodifiableConfig config, List<String> configPath, CharacterOutput output, TomlWriter writer) {
      UnmodifiableCommentedConfig commentedConfig = UnmodifiableCommentedConfig.fake(config);
      writeNormal(commentedConfig, configPath, output, writer);
   }

   private static void writeNormal(UnmodifiableCommentedConfig config, List<String> configPath, CharacterOutput output, TomlWriter writer) {
      List<com.electronwill.nightconfig.core.UnmodifiableCommentedConfig.Entry> tablesEntries = new ArrayList<>();
      List<com.electronwill.nightconfig.core.UnmodifiableCommentedConfig.Entry> tableArraysEntries = new ArrayList<>();
      writer.increaseIndentLevel();

      for (com.electronwill.nightconfig.core.UnmodifiableCommentedConfig.Entry entry : config.entrySet()) {
         String key = entry.getKey();
         Object value = entry.getValue();
         String comment = entry.getComment();
         if (value instanceof UnmodifiableConfig && !writer.writesInline((UnmodifiableConfig)value)) {
            tablesEntries.add(entry);
         } else {
            if (value instanceof List) {
               List<?> list = (List<?>)value;
               if (!list.isEmpty() && list.get(0) instanceof UnmodifiableConfig) {
                  tableArraysEntries.add(entry);
                  continue;
               }
            }

            writer.writeComment(comment, output);
            writer.writeIndent(output);
            writer.writeKey(key, output);
            output.write(KEY_VALUE_SEPARATOR);
            ValueWriter.write(value, output, writer);
            writer.writeNewline(output);
         }
      }

      writer.writeNewline(output);

      for (com.electronwill.nightconfig.core.UnmodifiableCommentedConfig.Entry entry : tablesEntries) {
         writer.writeComment(entry.getComment(), output);
         configPath.add(entry.getKey());
         writeTableName(configPath, output, writer);
         writer.writeNewline(output);
         writeNormal((UnmodifiableConfig)entry.getValue(), configPath, output, writer);
         configPath.remove(configPath.size() - 1);
      }

      for (com.electronwill.nightconfig.core.UnmodifiableCommentedConfig.Entry entry : tableArraysEntries) {
         writer.writeComment(entry.getComment(), output);
         configPath.add(entry.getKey());

         for (UnmodifiableConfig table : (List)entry.getValue()) {
            writeTableArrayName(configPath, output, writer);
            writer.writeNewline(output);
            writeNormal(table, configPath, output, writer);
         }

         configPath.remove(configPath.size() - 1);
      }

      writer.decreaseIndentLevel();
   }

   private static void writeTableArrayName(List<String> name, CharacterOutput output, TomlWriter writer) {
      writeTableName(name, output, writer, ARRAY_OF_TABLES_NAME_BEGIN, ARRAY_OF_TABLES_NAME_END);
   }

   private static void writeTableName(List<String> name, CharacterOutput output, TomlWriter writer) {
      writeTableName(name, output, writer, TABLE_NAME_BEGIN, TABLE_NAME_END);
   }

   private static void writeTableName(List<String> name, CharacterOutput output, TomlWriter writer, char[] begin, char[] end) {
      if (name.isEmpty()) {
         throw new WritingException("Invalid empty table name.");
      }

      writer.writeIndent(output);
      output.write(begin);
      Iterator<String> it = name.iterator();
      writer.writeKey(it.next(), output);

      while (it.hasNext()) {
         output.write('.');
         writer.writeKey(it.next(), output);
      }

      output.write(end);
   }

   private TableWriter() {
   }
}
