package dev.worldgen.abridged.registry;

import dev.worldgen.abridged.Abridged;
import dev.worldgen.abridged.worldgen.stateprovider.GradientStateProvider;
import dev.worldgen.abridged.worldgen.structure.BridgePiece;
import dev.worldgen.abridged.worldgen.structure.BridgeStructure;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public class AbridgedRegistrations {
   public static void init() {
      register(BuiltInRegistries.STRUCTURE_TYPE, "bridge", BridgeStructure.TYPE);
      register(BuiltInRegistries.STRUCTURE_PIECE, "bridge", BridgePiece.TYPE);
      register(BuiltInRegistries.BLOCKSTATE_PROVIDER_TYPE, "gradient", GradientStateProvider.TYPE);
      Abridged.REGISTRAR.registerAll();
   }

   public static <T> void register(Registry<? super T> registry, String string, T value) {
      Abridged.REGISTRAR.register(registry, string, value);
   }
}
