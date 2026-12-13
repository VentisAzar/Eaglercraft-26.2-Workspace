package com.terraformersmc.cinderscapes.init;

import net.fabricmc.fabric.api.object.builder.v1.block.type.WoodTypeBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.properties.WoodType;

public class CinderscapesWoodTypes {
   public static final WoodType SCORCHED = WoodTypeBuilder.copyOf(WoodType.CRIMSON)
      .register(Identifier.fromNamespaceAndPath("cinderscapes", "scorched"), CinderscapesBlockSetTypes.SCORCHED);
   public static final WoodType UMBRAL = WoodTypeBuilder.copyOf(WoodType.CRIMSON)
      .register(Identifier.fromNamespaceAndPath("cinderscapes", "umbral"), CinderscapesBlockSetTypes.UMBRAL);
}
