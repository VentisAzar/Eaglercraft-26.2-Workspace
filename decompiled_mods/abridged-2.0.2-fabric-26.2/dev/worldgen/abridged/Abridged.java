package dev.worldgen.abridged;

import dev.worldgen.abridged.config.ConfigState;
import dev.worldgen.abridged.registry.AbridgedRegistrations;
import dev.worldgen.apollib.Apollib;
import dev.worldgen.apollib.config.ApollibConfigHolder;
import dev.worldgen.apollib.registry.ApollibRegistrar;
import java.util.Optional;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Abridged {
   public static final String MOD_ID = "abridged";
   public static final Logger LOGGER = LoggerFactory.getLogger("abridged");
   public static final ApollibConfigHolder<ConfigState> CONFIG = Apollib.createConfigHolder(
      id("abridged"), ApollibConfigHolder.CONFIG_DIRECTORY.resolve("abridged.json"), ConfigState.CODEC, ConfigState.DEFAULT_STATE
   );
   public static final ApollibRegistrar REGISTRAR = Apollib.createRegistrar("abridged");

   public static void init() {
      CONFIG.load();
      AbridgedRegistrations.init();
   }

   public static Identifier id(String name) {
      return Identifier.fromNamespaceAndPath("abridged", name);
   }

   public static int getInt(CompoundTag tag, String name, int fallback) {
      return tag.getInt(name).orElse(0);
   }

   public static String getString(CompoundTag tag, String name) {
      return tag.getString(name).orElse("");
   }

   public static Optional<StructureProcessorList> getProcessor(RegistryAccess registries, Identifier id) {
      return registries.lookupOrThrow(Registries.PROCESSOR_LIST).getOptional(id);
   }
}
