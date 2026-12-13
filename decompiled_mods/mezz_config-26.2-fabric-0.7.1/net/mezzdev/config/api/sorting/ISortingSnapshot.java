package net.mezzdev.config.api.sorting;

import java.util.Comparator;
import java.util.List;
import org.jetbrains.annotations.Unmodifiable;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface ISortingSnapshot<T> {
   @Unmodifiable List<T> getSortedValues();

   boolean isVisible(T var1);

   Comparator<T> getComparator();
}
