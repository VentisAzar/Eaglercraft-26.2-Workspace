package DistantHorizons.libraries.electronwill.nightconfig.toml;

import DistantHorizons.libraries.electronwill.nightconfig.core.io.CharsWrapper;
import DistantHorizons.libraries.electronwill.nightconfig.core.io.ParsingException;
import DistantHorizons.libraries.electronwill.nightconfig.core.io.Utils;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.Temporal;

final class TemporalParser {
   private static final char[] ALLOWED_DT_SEPARATORS = new char[]{'T', 't', ' '};
   private static final char[] OFFSET_INDICATORS = new char[]{'Z', 'z', '+', '-'};

   static Temporal parse(CharsWrapper chars, TomlVersion version) {
      chars = chars.trimmedView();

      try {
         if (chars.get(2) == ':') {
            return parseTime(chars, version);
         }

         LocalDate date = parseDate(chars);
         if (chars.length() == 10) {
            return date;
         }

         char dateTimeSeparator = chars.get(10);
         if (!Utils.arrayContains(ALLOWED_DT_SEPARATORS, dateTimeSeparator)) {
            throw new ParsingException("Invalid separator between date and time: '" + dateTimeSeparator + "'.");
         }

         CharsWrapper afterDate = chars.subView(11);
         int offsetIndicatorIndex = afterDate.indexOfFirst(OFFSET_INDICATORS);
         if (offsetIndicatorIndex == -1) {
            LocalTime time = parseTime(afterDate, version);
            return LocalDateTime.of(date, time);
         }

         if (afterDate.get(offsetIndicatorIndex) == 'z') {
            afterDate.set(offsetIndicatorIndex, 'Z');
         }

         LocalTime time = parseTime(afterDate.subView(0, offsetIndicatorIndex), version);
         ZoneOffset offset = parseOffset(afterDate.subView(offsetIndicatorIndex).trimmedView());
         return OffsetDateTime.of(date, time, offset);
      } catch (ArrayIndexOutOfBoundsException | DateTimeException ex) {
         throw new ParsingException("Invalid temporal value " + chars, ex);
      }
   }

   private static LocalDate parseDate(CharsWrapper chars) {
      CharsWrapper yearChars = chars.subView(0, 4);
      CharsWrapper monthChars = chars.subView(5, 7);
      CharsWrapper dayChars = chars.subView(8, 10);
      int year = Utils.parseInt(yearChars, 10);
      int month = Utils.parseInt(monthChars, 10);
      int day = Utils.parseInt(dayChars, 10);
      return LocalDate.of(year, month, day);
   }

   private static LocalTime parseTime(CharsWrapper chars, TomlVersion version) {
      CharsWrapper hourChars = chars.subView(0, 2);
      CharsWrapper minuteChars = chars.subView(3, 5);
      int hour = Utils.parseInt(hourChars, 10);
      int minutes = Utils.parseInt(minuteChars, 10);
      int seconds = 0;
      if (chars.length() > 5) {
         CharsWrapper secondChars = chars.subView(6, 8);
         seconds = Utils.parseInt(secondChars, 10);
      } else if (version == TomlVersion.v1_0) {
         throw new ParsingException(
            "Invalid time '" + chars + "': missing seconds. NOTE: this is rejected in TOML v1.0, but accepted in TOML v1.1 (See TomlParser#setTomlVersion)"
         );
      }

      int nanos;
      if (chars.length() > 8) {
         CharsWrapper fractionChars = new CharsWrapper(chars.subView(9));
         if (fractionChars.length() > 9) {
            fractionChars = fractionChars.subView(0, 9);
         }

         int value = Utils.parseInt(fractionChars, 10);
         int coeff = (int)Math.pow(10.0, 9 - fractionChars.length());
         nanos = value * coeff;
      } else {
         nanos = 0;
      }

      return LocalTime.of(hour, minutes, seconds, nanos);
   }

   private static ZoneOffset parseOffset(CharsWrapper chars) {
      if (chars.indexOfFirst(':') == -1 && !chars.contentEquals("Z")) {
         throw new ParsingException("Invalid time offset " + chars);
      } else {
         return ZoneOffset.of(chars.toString());
      }
   }

   private TemporalParser() {
   }
}
