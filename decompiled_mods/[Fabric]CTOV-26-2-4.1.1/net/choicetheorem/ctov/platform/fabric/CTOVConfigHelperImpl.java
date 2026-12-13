package net.choicetheorem.ctov.platform.fabric;

import java.util.List;
import me.shedaniel.autoconfig.AutoConfig;
import net.choicetheorem.ctov.registry.fabric.CTOVConfigFabric;
import org.jetbrains.annotations.NotNull;

public class CTOVConfigHelperImpl {
   private static final CTOVConfigFabric CONFIG = (CTOVConfigFabric)AutoConfig.getConfigHolder(CTOVConfigFabric.class).getConfig();

   private CTOVConfigHelperImpl() {
   }

   public static boolean generateSmallVillage() {
      return CONFIG.structures.generateSmallVillage;
   }

   public static boolean generateMediumVillage() {
      return CONFIG.structures.generateMediumVillage;
   }

   public static boolean generateLargeVillage() {
      return CONFIG.structures.generateLargeVillage;
   }

   public static boolean generatePillagerOutpost() {
      return CONFIG.structures.generatePillagerOutpost;
   }

   public static int smallVillageWeight() {
      return CONFIG.weights.smallVillageWeight;
   }

   public static int mediumVillageWeight() {
      return CONFIG.weights.mediumVillageWeight;
   }

   public static int largeVillageWeight() {
      return CONFIG.weights.largeVillageWeight;
   }

   public static int outpostWeight() {
      return CONFIG.weights.OutpostWeight;
   }

   @NotNull
   public static List<? extends String> enabledVillages() {
      return CONFIG.structures.enabledVillage;
   }

   @NotNull
   public static List<? extends String> enabledPillagerOutposts() {
      return CONFIG.structures.enabledPillageroutpost;
   }
}
