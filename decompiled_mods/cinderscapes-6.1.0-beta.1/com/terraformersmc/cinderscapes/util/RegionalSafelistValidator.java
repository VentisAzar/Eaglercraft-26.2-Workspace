package com.terraformersmc.cinderscapes.util;

import com.terraformersmc.terraform.shapes.api.Shape;
import com.terraformersmc.terraform.shapes.api.validator.Validator;
import java.util.Arrays;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.state.BlockState;

public class RegionalSafelistValidator implements Validator {
   private final List<BlockState> safeStates;
   private final LevelSimulatedReader level;
   private final Direction dir;

   public RegionalSafelistValidator(LevelSimulatedReader level, Direction dir, List<BlockState> safeStates) {
      this.safeStates = safeStates;
      this.level = level;
      this.dir = dir;
   }

   public RegionalSafelistValidator(LevelSimulatedReader level, Direction dir, BlockState... safeStates) {
      this(level, dir, Arrays.asList(safeStates));
   }

   public boolean validate(Shape shape) {
      return shape.stream()
         .allMatch(
            position -> {
               double height = shape.max().getY() - shape.min().getY();
               double width = shape.max().getZ() - shape.min().getZ();
               double depth = shape.max().getX() - shape.min().getX();

               return switch (this.dir) {
                  case UP -> this.level
                     .isStateAtPosition(
                        position.toBlockPos(),
                        state -> position.getY() > shape.min().getY() + height / 4.0 ? state.isAir() : this.safeStates.contains(state) || state.isAir()
                     );
                  case DOWN -> this.level
                     .isStateAtPosition(
                        position.toBlockPos(),
                        state -> position.getY() < shape.min().getY() + height * 3.0 / 4.0 ? state.isAir() : this.safeStates.contains(state) || state.isAir()
                     );
                  case SOUTH -> this.level
                     .isStateAtPosition(
                        position.toBlockPos(),
                        state -> position.getZ() > shape.min().getZ() + width / 4.0 ? state.isAir() : this.safeStates.contains(state) || state.isAir()
                     );
                  case NORTH -> this.level
                     .isStateAtPosition(
                        position.toBlockPos(),
                        state -> position.getZ() < shape.min().getZ() + width * 3.0 / 4.0 ? state.isAir() : this.safeStates.contains(state) || state.isAir()
                     );
                  case EAST -> this.level
                     .isStateAtPosition(
                        position.toBlockPos(),
                        state -> position.getX() > shape.min().getX() + depth / 4.0 ? state.isAir() : this.safeStates.contains(state) || state.isAir()
                     );
                  case WEST -> this.level
                     .isStateAtPosition(
                        position.toBlockPos(),
                        state -> position.getX() < shape.min().getX() + depth * 3.0 / 4.0 ? state.isAir() : this.safeStates.contains(state) || state.isAir()
                     );
                  default -> throw new MatchException(null, null);
               };
            }
         );
   }
}
