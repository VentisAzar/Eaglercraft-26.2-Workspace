package team.creative.creativecore.common.test;

import it.unimi.dsi.fastutil.objects.Object2LongArrayMap;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.Object2LongMap.Entry;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class CreativeTestHelper {
   private int checks;
   private Object2LongMap<String> timings = new Object2LongArrayMap();

   public <T> T trackTime(String time, Supplier<T> supplier) {
      long start = System.nanoTime();
      T result = supplier.get();
      long duration = System.nanoTime() - start;
      this.timings.computeLong(time, (key, present) -> present == null ? duration : present + duration);
      return result;
   }

   public void incrementCount() {
      this.checks++;
   }

   public void assertTrue(boolean value, String failMessage, Object... args) throws CreativeTestException {
      this.checks++;
      if (!value) {
         throw new CreativeTestException(String.format(failMessage, args));
      }
   }

   public void assertFalse(boolean value, String failMessage, Object... args) throws CreativeTestException {
      this.checks++;
      if (value) {
         throw new CreativeTestException(String.format(failMessage, args));
      }
   }

   public List<String> results() {
      List<String> results = new ArrayList<>();
      if (!this.timings.isEmpty()) {
         String text = "timings: ";
         ObjectIterator var3 = this.timings.object2LongEntrySet().iterator();

         while (var3.hasNext()) {
            Entry<String> entry = (Entry<String>)var3.next();
            long miliseconds = entry.getLongValue() / 1000000L;
            if (miliseconds > 0L) {
               text = text + (String)entry.getKey() + ": " + miliseconds + "ms ";
            } else {
               text = text + (String)entry.getKey() + ": " + entry.getLongValue() + "ns ";
            }
         }

         results.add(text);
      }

      results.add("checks: " + this.checks);
      return results;
   }
}
