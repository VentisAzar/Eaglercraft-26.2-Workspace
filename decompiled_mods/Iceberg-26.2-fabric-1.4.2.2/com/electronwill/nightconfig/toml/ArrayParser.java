package com.electronwill.nightconfig.toml;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.io.CharacterInput;
import com.electronwill.nightconfig.core.io.ParsingException;
import java.util.List;

final class ArrayParser {
   static List<?> parse(CharacterInput input, TomlParser parser, CommentedConfig parentConfig) {
      List<Object> list = parser.createList();

      char after;
      do {
         char firstChar = Toml.readUsefulChar(input);
         if (firstChar == ']') {
            return list;
         }

         if (firstChar == ',') {
            char nextChar = Toml.readUsefulChar(input);
            if (nextChar == ']') {
               return list;
            }

            throw new ParsingException("Unexpected character in array: '" + nextChar + "' - Expected end of array because of the leading comma.");
         }

         Object value = ValueParser.parse(input, firstChar, parser, parentConfig);
         list.add(value);
         after = Toml.readUsefulChar(input);
         if (after == ']') {
            return list;
         }
      } while (after == ',');

      throw new ParsingException("Invalid separator '" + after + "' in array.");
   }

   private ArrayParser() {
   }
}
