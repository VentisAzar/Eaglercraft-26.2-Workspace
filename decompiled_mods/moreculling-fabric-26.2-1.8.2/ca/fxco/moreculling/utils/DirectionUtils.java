package ca.fxco.moreculling.utils;

import java.util.Arrays;
import java.util.Map;
import net.minecraft.client.resources.model.cuboid.ItemTransform;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;

public class DirectionUtils {
   public static final Direction[] DIRECTIONS = Direction.values();
   public static final Direction[] DIRECTIONS_AND_NULL = Arrays.copyOf(DIRECTIONS, 7);
   public static final Direction[] SOUTH_ARRAY = new Direction[]{Direction.SOUTH};
   public static final Direction[] NORTH_ARRAY = new Direction[]{Direction.NORTH};
   public static final Direction[] SOUTH_NORTH_ARRAY = new Direction[]{Direction.SOUTH, Direction.NORTH};
   private static final Map<Direction, Direction[]> DIRECTIONS_EXCLUDING_DIRECTION_MAP = Map.of(
      Direction.DOWN,
      new Direction[]{Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST},
      Direction.UP,
      new Direction[]{Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST},
      Direction.NORTH,
      new Direction[]{Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST, Direction.EAST},
      Direction.SOUTH,
      new Direction[]{Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST, Direction.EAST},
      Direction.WEST,
      new Direction[]{Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST},
      Direction.EAST,
      new Direction[]{Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST}
   );

   public static Direction[] getAllDirectionsExcluding(Direction excluding) {
      return DIRECTIONS_EXCLUDING_DIRECTION_MAP.get(excluding);
   }

   public static Direction changeDirectionUsingTransformation(Direction dir, ItemTransform transform) {
      float yRot = transform.rotation().y();
      if (yRot == 0.0F) {
         return dir.getOpposite();
      } else if (yRot == 90.0F) {
         return dir.getCounterClockWise();
      } else {
         return yRot == 270.0F ? dir.getClockWise() : dir;
      }
   }

   public static Direction magicalRotation(Direction face, int rotation) {
      return switch (rotation) {
         case 90 -> face.getClockWise(Axis.Z);
         case 180 -> face != Direction.NORTH && face != Direction.SOUTH ? face.getOpposite() : face;
         case 270 -> face.getCounterClockWise(Axis.Z);
         default -> face;
      };
   }

   public static Direction shiftDirection(Direction facing, Direction face, int rotation) {
      return switch (facing) {
         case UP -> {
            switch (face) {
               case UP:
                  yield Direction.NORTH;
               case DOWN:
                  yield Direction.SOUTH;
               case SOUTH:
                  yield magicalRotation(Direction.DOWN, rotation);
               case NORTH:
                  yield magicalRotation(Direction.UP, rotation);
               default:
                  yield magicalRotation(face, rotation).getOpposite();
            }
         }
         case DOWN -> {
            switch (face) {
               case UP:
                  yield Direction.SOUTH;
               case DOWN:
                  yield Direction.NORTH;
               case SOUTH:
                  yield magicalRotation(Direction.UP, rotation);
               case NORTH:
                  yield magicalRotation(Direction.DOWN, rotation);
               default:
                  yield magicalRotation(face, rotation).getOpposite();
            }
         }
         case SOUTH -> face != Direction.DOWN && face != Direction.UP ? magicalRotation(face, rotation).getOpposite() : magicalRotation(face, rotation);
         case NORTH -> magicalRotation(face, rotation);
         case EAST -> {
            switch (face) {
               case UP:
               case DOWN:
                  yield magicalRotation(face, rotation);
               case SOUTH:
                  yield magicalRotation(Direction.EAST, rotation);
               case NORTH:
                  yield magicalRotation(Direction.WEST, rotation);
               case EAST:
                  yield Direction.NORTH;
               case WEST:
                  yield Direction.SOUTH;
               default:
                  throw new MatchException(null, null);
            }
         }
         case WEST -> {
            switch (face) {
               case UP:
               case DOWN:
                  yield magicalRotation(face, rotation);
               case SOUTH:
                  yield magicalRotation(Direction.WEST, rotation);
               case NORTH:
                  yield magicalRotation(Direction.EAST, rotation);
               case EAST:
                  yield Direction.SOUTH;
               case WEST:
                  yield Direction.NORTH;
               default:
                  throw new MatchException(null, null);
            }
         }
         default -> throw new MatchException(null, null);
      };
   }
}
