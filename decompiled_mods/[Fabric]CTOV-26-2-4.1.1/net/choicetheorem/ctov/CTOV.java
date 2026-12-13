package net.choicetheorem.ctov;

import dev.worldgen.lithostitched.api.event.AddWorldgenModifiersEvent;
import net.choicetheorem.ctov.platform.CTOVConfigHelper;
import net.choicetheorem.ctov.utils.CTOVStructureHelper;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.HolderLookup.RegistryLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.levelgen.structure.BuiltinStructureSets;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;

public class CTOV {
   public static final String MOD_ID = "ctov";

   public static void init() {
   }

   public static void registerstructure(MinecraftServer server) {
      registerStructures(server);
   }

   public static void registerStructures(MinecraftServer server) {
      AddWorldgenModifiersEvent.EVENT.register((AddWorldgenModifiersEvent)(registries, consumer) -> {
         Reference<StructureSet> outpostSet = registries.lookupOrThrow(Registries.STRUCTURE_SET).getOrThrow(BuiltinStructureSets.PILLAGER_OUTPOSTS);
         Reference<StructureSet> villageSet = registries.lookupOrThrow(Registries.STRUCTURE_SET).getOrThrow(BuiltinStructureSets.VILLAGES);
         RegistryLookup<Structure> registry = registries.lookupOrThrow(Registries.STRUCTURE);
         if (CTOVConfigHelper.generatePillagerOutpost()) {
            for (String variant : CTOVConfigHelper.enabledPillagerOutposts()) {
               CTOVStructureHelper.addModifier(consumer, registry, outpostSet, "pillager_outpost_" + variant, CTOVConfigHelper.outpostWeight());
            }
         }

         if (CTOVConfigHelper.generateSmallVillage()) {
            for (String variant : CTOVConfigHelper.enabledVillages()) {
               CTOVStructureHelper.addModifier(consumer, registry, villageSet, "small/village_" + variant, CTOVConfigHelper.smallVillageWeight());
            }
         }

         if (CTOVConfigHelper.generateMediumVillage()) {
            for (String variant : CTOVConfigHelper.enabledVillages()) {
               CTOVStructureHelper.addModifier(consumer, registry, villageSet, "medium/village_" + variant, CTOVConfigHelper.mediumVillageWeight());
            }
         }

         if (CTOVConfigHelper.generateLargeVillage()) {
            for (String variant : CTOVConfigHelper.enabledVillages()) {
               CTOVStructureHelper.addModifier(consumer, registry, villageSet, "large/village_" + variant, CTOVConfigHelper.largeVillageWeight());
            }
         }
      });
   }
}
