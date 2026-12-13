package com.terraformersmc.cinderscapes.init;

import net.fabricmc.fabric.api.object.builder.v1.block.type.BlockSetTypeBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.properties.BlockSetType;

public class CinderscapesBlockSetTypes {
   public static final BlockSetType SCORCHED = BlockSetTypeBuilder.copyOf(BlockSetType.CRIMSON)
      .register(Identifier.fromNamespaceAndPath("cinderscapes", "scorched"));
   public static final BlockSetType UMBRAL = BlockSetTypeBuilder.copyOf(BlockSetType.CRIMSON)
      .register(Identifier.fromNamespaceAndPath("cinderscapes", "umbral"));
}
