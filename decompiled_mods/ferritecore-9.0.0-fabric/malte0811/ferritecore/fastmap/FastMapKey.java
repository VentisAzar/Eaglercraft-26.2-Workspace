package malte0811.ferritecore.fastmap;

public interface FastMapKey {
   int replaceIn(int var1, int var2);

   int toPartialMapIndex(int var1);

   int getFactorToNext();

   int getIndexIn(int var1);
}
