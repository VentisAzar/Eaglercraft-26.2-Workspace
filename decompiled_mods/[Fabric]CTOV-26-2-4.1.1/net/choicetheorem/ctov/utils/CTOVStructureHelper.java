package net.choicetheorem.ctov.utils;

import dev.worldgen.lithostitched.api.worldgen.modifier.WorldgenModifier;
import java.util.function.BiConsumer;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.HolderLookup.RegistryLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.StructureSet.StructureSelectionEntry;

public class CTOVStructureHelper {
   public static void addModifier(
      BiConsumer<Identifier, WorldgenModifier> consumer, RegistryLookup<Structure> registry, Reference<StructureSet> outpostSet, String name, int weight
   ) {
      ResourceKey<Structure> key = ResourceKey.create(Registries.STRUCTURE, TextUtils.res(name));
      consumer.accept(
         key.identifier(),
         WorldgenModifier.builder()
            .addStructureSetEntries(outpostSet, new StructureSelectionEntry[]{new StructureSelectionEntry(registry.getOrThrow(key), weight)})
      );
   }
}
