package com.terraformersmc.cinderscapes.util;

import java.util.function.Function;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

public interface StateShapeSupplier extends Function<BlockState, VoxelShape> {
}
