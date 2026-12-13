package mezz.jei.gui.config;

import java.nio.file.Path;
import java.util.Collection;
import java.util.Comparator;
import java.util.Objects;
import java.util.UUID;
import mezz.jei.common.config.legacy.LegacySortingConfigMigrator;
import mezz.jei.gui.ingredients.IListElementInfo;
import net.mezzdev.config.api.IConfigRegistration;
import net.mezzdev.config.api.sorting.ISortingConfig;
import org.jspecify.annotations.Nullable;

public class ModNameSortingConfig {
   private static final String CONFIG_FILE_NAME = "ingredient-list-mod-sort-order.ini";
   private static final boolean ALLOWS_REMOVING_VALUES = false;
   private final ISortingConfig<String> sortingConfig;

   public static ISortingConfig<String> create(IConfigRegistration registration) {
      return registration.createSortingConfig("ingredient-list-mod-sort-order.ini", getDefaultSortOrder(), false);
   }

   public static ISortingConfig<String> create(IConfigRegistration registration, Path jeiConfigDirectory, @Nullable UUID profileId) {
      ISortingConfig<String> sortingConfig = create(registration);
      return LegacySortingConfigMigrator.register(sortingConfig, jeiConfigDirectory, profileId, "ingredient-list-mod-sort-order.ini");
   }

   public ModNameSortingConfig(ISortingConfig<String> sortingConfig) {
      this.sortingConfig = Objects.requireNonNull(sortingConfig);
   }

   public Comparator<IListElementInfo<?>> getComparatorFromMappedValues(Collection<String> modNames) {
      Comparator<String> comparator = this.sortingConfig.getComparator(modNames);
      return Comparator.comparing(IListElementInfo::getModNameForSorting, comparator);
   }

   public Runnable addChangeListener(Runnable listener) {
      return this.sortingConfig.addChangeListener(listener);
   }

   private static Comparator<String> getDefaultSortOrder() {
      Comparator<String> minecraftFirst = Comparator.<String, Boolean>comparing(s -> s.equals("Minecraft")).reversed();
      Comparator<String> naturalOrder = Comparator.naturalOrder();
      return minecraftFirst.thenComparing(naturalOrder);
   }
}
