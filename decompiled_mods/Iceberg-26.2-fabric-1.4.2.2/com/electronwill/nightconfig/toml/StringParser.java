package com.electronwill.nightconfig.toml;

import com.electronwill.nightconfig.core.io.CharacterInput;
import com.electronwill.nightconfig.core.io.CharsWrapper;
import com.electronwill.nightconfig.core.io.ParsingException;
import com.electronwill.nightconfig.core.io.Utils;

final class StringParser {
   private static final char[] SINGLE_QUOTE = new char[]{'\''};

   static String parseBasic(CharacterInput input, TomlParser parser) {
      CharsWrapper.Builder builder = parser.createBuilder();
      boolean escape = false;

      char c;
      while ((c = input.readChar()) != '"' || escape) {
         if (escape) {
            builder.write(escape(c, input));
            escape = false;
         } else if (c == '\\') {
            escape = true;
         } else {
            if (c <= 31) {
               if (c != '\n' && c != '\r') {
                  throw new ParsingException("Character \\u" + String.format("%04x", Integer.valueOf(c)) + " must be escaped.");
               }

               throw new ParsingException("Invalid newline in string. Are you missing a \" quote? Use \\n to include a newline in the string.");
            }

            builder.write(c);
         }
      }

      return builder.toString();
   }

   static String parseLiteral(CharacterInput input, TomlParser parser) {
      String str = input.readCharsUntil(SINGLE_QUOTE).toString();
      input.readChar();
      return str;
   }

   static String parseMultiBasic(CharacterInput input, TomlParser parser) {
      CharsWrapper.Builder builder = parser.createBuilder();

      char c;
      while ((c = input.readChar()) != '"' || input.peek() != 34 || input.peek(1) != 34) {
         if (c == '\\') {
            char next = input.readChar();
            if (next != '\n' && (next != '\r' || input.peekChar() != '\n') && (next != '\t' && next != ' ' || !isWhitespace(Toml.readLine(input)))) {
               if (next == '\t' || next == ' ') {
                  throw new ParsingException("Invalid escapement: \\" + next);
               }

               builder.write(escape(next, input));
            } else {
               char nextNonSpace = Toml.readNonSpaceChar(input, true);
               input.pushBack(nextNonSpace);
            }
         } else {
            builder.write(c);
         }
      }

      input.skipPeeks();
      return buildMultilineString(builder);
   }

   static String parseMultiLiteral(CharacterInput input, TomlParser parser) {
      CharsWrapper.Builder builder = parser.createBuilder();

      char c;
      while ((c = input.readChar()) != '\'' || input.peek() != 39 || input.peek(1) != 39) {
         builder.append(c);
      }

      input.skipPeeks();
      return buildMultilineString(builder);
   }

   private static String buildMultilineString(CharsWrapper.Builder builder) {
      if (builder.get(0) == '\n') {
         return builder.toString(1);
      } else {
         return builder.get(0) == '\r' && builder.get(1) == '\n' ? builder.toString(2) : builder.toString();
      }
   }

   private static char escape(char c, CharacterInput input) {
      switch (c) {
         case '"':
         case '\\':
            return c;
         case 'U': {
            CharsWrapper chars = input.readChars(8);
            return (char)Utils.parseInt(chars, 16);
         }
         case 'b':
            return '\b';
         case 'f':
            return '\f';
         case 'n':
            return '\n';
         case 'r':
            return '\r';
         case 't':
            return '\t';
         case 'u': {
            CharsWrapper chars = input.readChars(4);
            return (char)Utils.parseInt(chars, 16);
         }
         default:
            throw new ParsingException("Invalid escapement: \\" + c);
      }
   }

   private static boolean isWhitespace(CharSequence csq) {
      for (int i = 0; i < csq.length(); i++) {
         char c = csq.charAt(i);
         if (c != '\t' && c != ' ') {
            return false;
         }
      }

      return true;
   }

   private StringParser() {
   }
}
