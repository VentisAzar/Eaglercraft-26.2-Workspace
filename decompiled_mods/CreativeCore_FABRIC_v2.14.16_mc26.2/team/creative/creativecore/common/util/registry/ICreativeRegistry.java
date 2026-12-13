package team.creative.creativecore.common.util.registry;

public interface ICreativeRegistry<T> {
   T get(String var1);

   String name(T var1);

   Iterable<String> names();

   Iterable<T> values();

   default String next(String id) {
      String first = null;
      boolean found = false;

      for (String key : this.names()) {
         if (found) {
            return key;
         }

         if (first == null) {
            first = key;
         }

         if (key.equals(id)) {
            found = true;
         }
      }

      return first;
   }
}
