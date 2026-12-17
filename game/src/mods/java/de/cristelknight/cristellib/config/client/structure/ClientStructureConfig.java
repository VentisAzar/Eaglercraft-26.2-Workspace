package de.cristelknight.cristellib.config.client.structure;

import de.cristelknight.cristellib.StructureConfig;
import java.util.Map;
import net.minecraft.resources.Identifier;

public record ClientStructureConfig(
   StructureConfig structureConfig, Map<Identifier, ClientPlacementConfig> clientPlacementConfigs, Map<Identifier, ClientEDConfig> clientEDConfigs
) {
}
