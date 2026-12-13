package com.electronwill.nightconfig.toml;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.io.CharacterInput;
import com.electronwill.nightconfig.core.io.CharsWrapper;
import com.electronwill.nightconfig.core.io.ParsingException;
import com.electronwill.nightconfig.core.io.CharsWrapper.Builder;
import java.util.ArrayList;
import java.util.List;

final class TableParser {
   private static final char[] KEY_END = new char[]{'\t', ' ', '=', '.', '\n', '\r', ']', ':'};

   static CommentedConfig parseInline(CharacterInput input, TomlParser parser) {
      CommentedConfig config = (CommentedConfig)TomlFormat.instance().createConfig();

      char after;
      do {
         char keyFirst = Toml.readNonSpaceChar(input, false);
         if (keyFirst == '}') {
            return config;
         }

         String key = parseKey(input, keyFirst, parser);
         char sep = Toml.readNonSpaceChar(input, false);
         checkInvalidSeparator(sep, key, parser);
         Object value = ValueParser.parse(input, parser);
         Object previous = parser.getParsingMode().put(config.valueMap(), key, value);
         checkDuplicateKey(key, previous, true);
         after = Toml.readNonSpaceChar(input, false);
         if (after == '}') {
            return config;
         }
      } while (after == ',');

      throw new ParsingException("Invalid entry separator '" + after + "' in inline table.");
   }

   static <T extends CommentedConfig> T parseNormal(CharacterInput input, TomlParser parser, T config) {
      while (true) {
         List<CharsWrapper> commentsList = new ArrayList<>(2);
         int keyFirst = Toml.readUseful(input, commentsList);
         if (keyFirst == -1 || keyFirst == 91) {
            parser.setComment(commentsList);
            return config;
         }

         List<String> key = parseDottedKey(input, (char)keyFirst, parser);
         Object value = ValueParser.parse(input, parser);
         Object previous = parser.getParsingMode().put(config, key, value);
         checkDuplicateKey(key, previous, parser.configWasEmpty());
         int after = Toml.readNonSpace(input, false);
         if (after == -1) {
            return config;
         }

         if (after == 35) {
            CharsWrapper comment = Toml.readLine(input);
            commentsList.add(comment);
         } else if (after != 10 && after != 13) {
            throw new ParsingException("Invalid character '" + (char)after + "' after table entry \"" + key + "\" = " + value);
         }

         parser.setComment(commentsList);
         config.setComment(key, parser.consumeComment());
      }
   }

   private static void checkDuplicateKey(Object key, Object previousValue, boolean emptyConfig) {
      if (previousValue != null && emptyConfig) {
         throw new ParsingException("Invalid TOML data: entry \"" + key + "\" defined twice in its table.");
      }
   }

   private static void checkInvalidSeparator(char sep, String key, TomlParser parser) {
      if (!Toml.isKeyValueSeparator(sep, parser.isLenientWithSeparators())) {
         throw new ParsingException("Invalid separator '" + sep + "'after key \"" + key + "\" in some table.");
      }
   }

   static CommentedConfig parseNormal(CharacterInput input, TomlParser parser) {
      return parseNormal(input, parser, (CommentedConfig)TomlFormat.instance().createConfig());
   }

   static List<String> parseTableName(CharacterInput input, TomlParser parser, boolean array) {
      List<String> list = parser.createList();

      char separator;
      do {
         char firstChar = Toml.readNonSpaceChar(input, false);
         if (firstChar == ']') {
            throw new ParsingException("Tables names must not be empty.");
         }

         String key = parseKey(input, firstChar, parser);
         list.add(key);
         separator = Toml.readNonSpaceChar(input, false);
         if (separator == ']') {
            if (array) {
               char after = input.readChar();
               if (after != ']') {
                  throw new ParsingException("Invalid declaration of an element of an array of tables: it ends by ]" + after + " but should end by ]]");
               }
            }

            char after = Toml.readNonSpaceChar(input, false);
            if (after == '#') {
               CharsWrapper comment = Toml.readLine(input);
               parser.setComment(comment);
            } else if (after != '\n' && after != '\r') {
               throw new ParsingException("Invalid character '" + after + "' after a table declaration.");
            }

            return list;
         }
      } while (separator == '.');

      throw new ParsingException("Invalid separator '" + separator + "' in table name.");
   }

   static List<String> parseDottedKey(CharacterInput input, char firstChar, TomlParser parser) {
      List<String> list = parser.createList();
      char first = firstChar;

      while (true) {
         String part = parseKey(input, first, parser);
         list.add(part);
         char sep = Toml.readNonSpaceChar(input, false);
         if (Toml.isKeyValueSeparator(sep, parser.isLenientWithSeparators())) {
            return list;
         }

         if (sep != '.') {
            throw new ParsingException("Invalid character '" + sep + "' after key " + list);
         }

         first = Toml.readNonSpaceChar(input, false);
      }
   }

   static String parseKey(CharacterInput input, char firstChar, TomlParser parser) {
      if (firstChar == '"') {
         return StringParser.parseBasic(input, parser);
      } else if (firstChar == '\'') {
         return StringParser.parseLiteral(input, parser);
      } else {
         CharsWrapper restOfKey = input.readCharsUntil(KEY_END);
         String bareKey = new Builder(restOfKey.length() + 1).append(firstChar).append(restOfKey).toString();
         if (bareKey.isEmpty()) {
            throw new ParsingException("Empty bare keys aren't allowed.");
         } else if (!Toml.isValidBareKey(bareKey, parser.isLenientWithBareKeys())) {
            throw new ParsingException("Invalid bare key: " + bareKey);
         } else {
            return bareKey;
         }
      }
   }

   private TableParser() {
   }
}
