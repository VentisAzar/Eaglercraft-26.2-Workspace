package net.mezzdev.config.api.schema.builder;

import java.util.List;
import net.mezzdev.config.api.value.builder.IConfigValueBuilder;
import net.mezzdev.config.api.value.color.PackedColor;
import net.mezzdev.config.api.value.serializer.ConfigListOrdering;
import net.mezzdev.config.api.value.serializer.IConfigValueSerializer;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface IConfigCategoryBuilder extends IConfigEditorCategoryBuilder {
   IConfigValueBuilder<Boolean> addBoolean(String var1, boolean var2);

   IConfigValueBuilder<List<Boolean>> addBooleanList(String var1, List<Boolean> var2);

   IConfigValueBuilder<String> addString(String var1, String var2);

   IConfigValueBuilder<List<String>> addStringList(String var1, List<String> var2);

   IConfigValueBuilder<Integer> addInteger(String var1, int var2);

   IConfigValueBuilder<Integer> addInteger(String var1, int var2, int var3, int var4);

   IConfigValueBuilder<List<Integer>> addIntegerList(String var1, List<Integer> var2);

   IConfigValueBuilder<List<Integer>> addIntegerList(String var1, List<Integer> var2, int var3, int var4);

   IConfigValueBuilder<PackedColor> addColor(String var1, PackedColor var2);

   IConfigValueBuilder<List<PackedColor>> addColorList(String var1, List<PackedColor> var2);

   IConfigValueBuilder<Long> addLong(String var1, long var2);

   IConfigValueBuilder<Long> addLong(String var1, long var2, long var4, long var6);

   IConfigValueBuilder<List<Long>> addLongList(String var1, List<Long> var2);

   IConfigValueBuilder<List<Long>> addLongList(String var1, List<Long> var2, long var3, long var5);

   IConfigValueBuilder<Double> addDouble(String var1, double var2);

   IConfigValueBuilder<Double> addDouble(String var1, double var2, double var4, double var6);

   IConfigValueBuilder<List<Double>> addDoubleList(String var1, List<Double> var2);

   IConfigValueBuilder<List<Double>> addDoubleList(String var1, List<Double> var2, double var3, double var5);

   <T extends Enum<T>> IConfigValueBuilder<T> addEnum(String var1, T var2);

   <T extends Enum<T>> IConfigValueBuilder<T> addEnum(String var1, T var2, List<T> var3);

   <T extends Enum<T>> IConfigValueBuilder<List<T>> addEnumList(String var1, List<T> var2, Class<T> var3);

   <T extends Enum<T>> IConfigValueBuilder<List<T>> addEnumList(String var1, List<T> var2, List<T> var3);

   <T> IConfigValueBuilder<T> addValue(String var1, T var2, IConfigValueSerializer<T> var3);

   <T> IConfigValueBuilder<List<T>> addList(String var1, List<T> var2, IConfigValueSerializer<T> var3);

   <T> IConfigValueBuilder<List<T>> addList(String var1, List<T> var2, IConfigValueSerializer<T> var3, ConfigListOrdering var4);
}
