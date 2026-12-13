package com.electronwill.nightconfig.toml;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.Config;
import com.electronwill.nightconfig.core.ConfigFormat;
import com.electronwill.nightconfig.core.io.CharacterInput;
import com.electronwill.nightconfig.core.io.CharsWrapper;
import com.electronwill.nightconfig.core.io.ConfigParser;
import com.electronwill.nightconfig.core.io.ParsingException;
import com.electronwill.nightconfig.core.io.ParsingMode;
import com.electronwill.nightconfig.core.io.ReaderInput;
import java.io.Reader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public final class TomlParser implements ConfigParser<CommentedConfig> {
   private int initialStringBuilderCapacity = 16;
   private int initialListCapacity = 10;
   private boolean lenientBareKeys = false;
   private boolean lenientSeparators = false;
   private boolean configWasEmpty = false;
   private ParsingMode parsingMode;
   private String currentComment;

   public CommentedConfig parse(Reader reader) {
      this.configWasEmpty = true;
      return this.parse(new ReaderInput(reader), TomlFormat.instance().createConfig(), ParsingMode.MERGE);
   }

   @Override
   public void parse(Reader reader, Config destination, ParsingMode parsingMode) {
      if (parsingMode == ParsingMode.REPLACE) {
         this.configWasEmpty = true;
      }

      this.parse(new ReaderInput(reader), destination, parsingMode);
   }

   private <T extends Config> T parse(CharacterInput input, T destination, ParsingMode parsingMode) {
      this.parsingMode = parsingMode;
      parsingMode.prepareParsing(destination);
      CommentedConfig commentedConfig = CommentedConfig.fake(destination);
      CommentedConfig rootTable = TableParser.parseNormal(input, this, commentedConfig);

      int next;
      while ((next = input.peek()) != -1) {
         boolean isArray = next == 91;
         if (isArray) {
            input.skipPeeks();
         }

         List<String> path = TableParser.parseTableName(input, this, isArray);
         int lastIndex = path.size() - 1;
         String lastKey = path.get(lastIndex);
         List<String> parentPath = path.subList(0, lastIndex);
         CommentedConfig parentConfig = this.getSubTable(rootTable, parentPath);
         Map<String, Object> parentMap = parentConfig != null ? parentConfig.valueMap() : null;
         if (this.hasPendingComment()) {
            String comment = this.consumeComment();
            if (parentConfig != null) {
               List<String> lastPath = Collections.singletonList(lastKey);
               parentConfig.setComment(lastPath, comment);
            }
         }

         if (isArray) {
            if (parentMap == null) {
               throw new ParsingException("Cannot create entry " + path + " because of an invalid parent that isn't a table.");
            }

            CommentedConfig table = TableParser.parseNormal(input, this, parentConfig.createSubConfig());
            List<CommentedConfig> arrayOfTables = (List<CommentedConfig>)parentMap.get(lastKey);
            if (arrayOfTables == null) {
               arrayOfTables = this.createList();
               parentMap.put(lastKey, arrayOfTables);
            }

            arrayOfTables.add(table);
         } else {
            if (parentMap == null) {
               throw new ParsingException("Cannot create entry " + path + " because of an invalid parent that isn't a table.");
            }

            Object alreadyDeclared = parentMap.get(lastKey);
            if (alreadyDeclared == null) {
               CommentedConfig table = TableParser.parseNormal(input, this, parentConfig.createSubConfig());
               parentMap.put(lastKey, table);
            } else if (alreadyDeclared instanceof Config) {
               Config table = (Config)alreadyDeclared;
               this.checkContainsOnlySubtables(table, path);
               CommentedConfig commentedTable = CommentedConfig.fake(table);
               TableParser.parseNormal(input, this, commentedTable);
            } else if (this.configWasEmpty) {
               throw new ParsingException("Entry " + path + " has been defined twice.");
            }
         }
      }

      return destination;
   }

   private CommentedConfig getSubTable(CommentedConfig parentTable, List<String> path) {
      if (path.isEmpty()) {
         return parentTable;
      }

      CommentedConfig currentConfig = parentTable;

      for (String key : path) {
         Object value = currentConfig.valueMap().get(key);
         if (value == null) {
            CommentedConfig sub = parentTable.createSubConfig();
            currentConfig.valueMap().put(key, sub);
            currentConfig = sub;
         } else if (!(value instanceof Config)) {
            if (!(value instanceof List)) {
               return null;
            }

            List<?> list = (List<?>)value;
            if (list.isEmpty() || !(list.get(0) instanceof Config)) {
               return null;
            }

            int lastIndex = list.size() - 1;
            currentConfig = CommentedConfig.fake((Config)list.get(lastIndex));
         } else {
            currentConfig = CommentedConfig.fake((Config)value);
         }
      }

      return currentConfig;
   }

   private void checkContainsOnlySubtables(Config table, List<String> path) {
      for (Object value : table.valueMap().values()) {
         if (!(value instanceof Config)) {
            throw new ParsingException("Table with path " + path + " has been declared twice.");
         }
      }
   }

   public boolean isLenientWithSeparators() {
      return this.lenientSeparators;
   }

   public TomlParser setLenientWithSeparators(boolean lenientSeparators) {
      this.lenientSeparators = lenientSeparators;
      return this;
   }

   public boolean isLenientWithBareKeys() {
      return this.lenientBareKeys;
   }

   public TomlParser setLenientWithBareKeys(boolean lenientBareKeys) {
      this.lenientBareKeys = lenientBareKeys;
      return this;
   }

   public TomlParser setInitialStringBuilderCapacity(int initialStringBuilderCapacity) {
      this.initialStringBuilderCapacity = initialStringBuilderCapacity;
      return this;
   }

   public TomlParser setInitialListCapacity(int initialListCapacity) {
      this.initialListCapacity = initialListCapacity;
      return this;
   }

   @Override
   public ConfigFormat<CommentedConfig> getFormat() {
      return TomlFormat.instance();
   }

   boolean configWasEmpty() {
      return this.configWasEmpty;
   }

   ParsingMode getParsingMode() {
      return this.parsingMode;
   }

   <T> List<T> createList() {
      return new ArrayList<>(this.initialListCapacity);
   }

   CharsWrapper.Builder createBuilder() {
      return new CharsWrapper.Builder(this.initialStringBuilderCapacity);
   }

   boolean hasPendingComment() {
      return this.currentComment != null;
   }

   String consumeComment() {
      String comment = this.currentComment;
      this.currentComment = null;
      return comment;
   }

   void setComment(CharsWrapper comment) {
      if (comment != null) {
         if (this.currentComment == null) {
            this.currentComment = comment.toString();
         } else {
            this.currentComment = this.currentComment + '\n' + comment.toString();
         }
      }
   }

   void setComment(List<CharsWrapper> commentsList) {
      CharsWrapper.Builder builder = new CharsWrapper.Builder(32);
      if (!commentsList.isEmpty()) {
         Iterator<CharsWrapper> it = commentsList.iterator();
         builder.append(it.next());

         while (it.hasNext()) {
            builder.append('\n');
            builder.append(it.next());
         }

         this.setComment(builder.build());
      }
   }
}
