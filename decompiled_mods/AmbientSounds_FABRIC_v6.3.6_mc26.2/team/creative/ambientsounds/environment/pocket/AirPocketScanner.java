package team.creative.ambientsounds.environment.pocket;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map.Entry;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import team.creative.ambientsounds.AmbientSounds;
import team.creative.ambientsounds.block.AmbientBlockGroup;
import team.creative.ambientsounds.engine.AmbientEngine;
import team.creative.creativecore.common.util.type.map.HashMapDouble;
import team.creative.creativecore.common.util.type.set.QuadBitSet;

public class AirPocketScanner extends Thread {
   public final AmbientEngine engine;
   public final Level level;
   public final BlockPos origin;
   private List<HashMap<AirPocketScanner.BlockPosInspection, AirPocketScanner.BlockPosInspection>> toScan = new ArrayList<>();
   private final HashMapDouble<BlockState> foundCount = new HashMapDouble();
   private QuadBitSet sky = new QuadBitSet();
   private QuadBitSet skyTested = new QuadBitSet();
   private int skyCounter = 0;
   private MutableBlockPos mutable = new MutableBlockPos();
   private double distributionCounter;
   private int totalSize = 0;
   private int currentDistance = 0;
   private int lightValueCounter = 0;
   private int blockLightValueCounter = 0;
   private int skyLightValueCounter = 0;
   private int faceCounter = 0;
   private int air;
   private Consumer<AirPocket> consumer;

   public AirPocketScanner(AmbientEngine engine, Level level, BlockPos origin, Consumer<AirPocket> consumer) {
      this.origin = origin;
      this.engine = engine;
      this.level = level;
      this.consumer = consumer;
      this.start();
   }

   @Override
   public void run() {
      HashMap<AirPocketScanner.BlockPosInspection, AirPocketScanner.BlockPosInspection> first = new HashMap<>();
      AirPocketScanner.BlockPosInspection ins = new AirPocketScanner.BlockPosInspection(this.origin);
      first.put(ins, ins);
      this.toScan.add(first);
      int steps = 0;

      while (this.currentDistance < this.toScan.size()) {
         for (AirPocketScanner.BlockPosInspection pos : this.toScan.get(this.currentDistance).keySet()) {
            this.scan(this.level, this.currentDistance, pos);
            if (++steps > AmbientSounds.CONFIG.scanStepAmount) {
               steps = 0;

               try {
                  sleep(1L);
               } catch (InterruptedException var10) {
               }
            }
         }

         this.currentDistance++;
      }

      HashMap<String, BlockDistribution> distribution = new HashMap<>();

      for (Entry<String, AmbientBlockGroup> entry : this.engine.blockGroups.entrySet()) {
         BlockDistribution dist = new BlockDistribution();

         for (Entry<BlockState, Double> state : this.foundCount.entrySet()) {
            if (entry.getValue().is(state.getKey())) {
               dist.add(state.getValue());
            }
         }

         dist.calculatePercentage(this.distributionCounter);
         distribution.put(entry.getKey(), dist);
      }

      this.consumer
         .accept(
            new AirPocket(
               this.engine,
               distribution,
               (double)this.lightValueCounter / this.faceCounter,
               (double)this.blockLightValueCounter / this.faceCounter,
               (double)this.skyLightValueCounter / this.faceCounter,
               (double)this.air / this.engine.maxAirPocketCount,
               this.skyCounter
            )
         );
   }

   protected HashMap<AirPocketScanner.BlockPosInspection, AirPocketScanner.BlockPosInspection> getOrCreate(int distance) {
      if (distance >= this.toScan.size()) {
         HashMap<AirPocketScanner.BlockPosInspection, AirPocketScanner.BlockPosInspection> set = new HashMap<>();
         this.toScan.add(set);
         return set;
      } else {
         return this.toScan.get(distance);
      }
   }

   protected void findState(BlockState state, int distance) {
      double factor = this.engine.airWeightFactor(distance);
      this.distributionCounter += factor;
      this.foundCount.put(state, factor);
   }

   protected boolean hearThrough(LevelReader level, BlockState state, BlockPos pos) {
      return state.isAir() || !state.isCollisionShapeFullBlock(level, pos) && !this.engine.considerSolid.is(state);
   }

   protected void scan(Level level, int distance, AirPocketScanner.BlockPosInspection pos) {
      BlockState state = level.getBlockState(pos);
      if (!this.skyTested.get(pos.getX(), pos.getZ()) && pos.isUp()) {
         this.skyTested.set(pos.getX(), pos.getZ());
         if (this.canSeeSkyConsiderSolids(level, pos)) {
            this.sky.set(pos.getX(), pos.getZ());
            if (distance < this.engine.skyDistance) {
               this.skyCounter = (int)(this.skyCounter + (this.engine.skyDistance - distance));
            }

            if (distance < this.engine.airSkyDistance) {
               this.air = (int)(this.air + (1 - distance / this.engine.airSkyDistance) * this.engine.airSkyWeight);
            }
         }
      }

      if (this.hearThrough(level, state, pos)) {
         if (!state.isAir()) {
            this.findState(state, distance);
         }

         if (distance < this.engine.airDistance) {
            this.air++;
         }

         distance++;
         if (this.sky.get(pos.getX(), pos.getZ())
            && this.sky.get(pos.getX() - 1, pos.getZ())
            && this.sky.get(pos.getX(), pos.getZ() - 1)
            && this.sky.get(pos.getX() + 1, pos.getZ())
            && this.sky.get(pos.getX(), pos.getZ() + 1)) {
            return;
         }

         for (int i = 0; i < Direction.values().length; i++) {
            if (this.totalSize > this.engine.airPocketCount) {
               return;
            }

            Direction direction = Direction.values()[i];
            Axis axis = direction.getAxis();
            if (direction.getAxisDirection() == AxisDirection.POSITIVE ? pos.get(axis) + 1 > this.origin.get(axis) : pos.get(axis) - 1 < this.origin.get(axis)) {
               HashMap<AirPocketScanner.BlockPosInspection, AirPocketScanner.BlockPosInspection> map = this.getOrCreate(distance);
               BlockPos newPos = pos.relative(direction);
               AirPocketScanner.BlockPosInspection ins = map.get(newPos);
               if (ins != null) {
                  ins.add(direction.getOpposite());
               } else {
                  ins = new AirPocketScanner.BlockPosInspection(newPos, direction.getOpposite());
                  map.put(ins, ins);
               }

               this.totalSize++;
            }
         }
      } else {
         for (Direction direction : pos) {
            BlockPos other = pos.relative(direction);
            int blockLight = level.getBrightness(LightLayer.BLOCK, other);
            int skyLight = level.getBrightness(LightLayer.SKY, other);
            this.lightValueCounter = this.lightValueCounter + Math.max(blockLight, skyLight);
            this.blockLightValueCounter += blockLight;
            this.skyLightValueCounter += skyLight;
            this.faceCounter++;
         }

         this.findState(state, distance);
      }
   }

   protected boolean canSeeSkyConsiderSolids(LevelReader level, BlockPos pos) {
      this.mutable.set(pos.getX(), pos.getY() + 1, pos.getZ());
      if (!level.canSeeSky(this.mutable)) {
         return false;
      }

      int maxHeight = level.getHeight(Types.WORLD_SURFACE, pos.getX(), pos.getZ());

      for (int y = this.mutable.getY(); y <= maxHeight; y++) {
         this.mutable.setY(y);
         if (!this.hearThrough(level, level.getBlockState(this.mutable), this.mutable)) {
            return false;
         }
      }

      return true;
   }

   public static class BlockPosInspection extends BlockPos implements Iterable<Direction> {
      protected boolean east;
      protected boolean west;
      protected boolean up;
      protected boolean down;
      protected boolean south;
      protected boolean north;

      public BlockPosInspection(BlockPos pos) {
         super(pos);
         this.east = this.west = this.up = this.down = this.south = this.north = true;
      }

      public BlockPosInspection(BlockPos pos, Direction direction) {
         super(pos);
         this.add(direction);
      }

      public void add(Direction direction) {
         switch (direction) {
            case DOWN:
               this.down = true;
               break;
            case EAST:
               this.east = true;
               break;
            case NORTH:
               this.north = true;
               break;
            case SOUTH:
               this.south = true;
               break;
            case UP:
               this.up = true;
               break;
            case WEST:
               this.west = true;
         }
      }

      public boolean isUp() {
         return this.up;
      }

      public boolean is(Direction direction) {
         switch (direction) {
            case DOWN:
               return this.down;
            case EAST:
               return this.east;
            case NORTH:
               return this.north;
            case SOUTH:
               return this.south;
            case UP:
               return this.up;
            case WEST:
               return this.west;
            default:
               return false;
         }
      }

      @Override
      public Iterator<Direction> iterator() {
         return new Iterator<Direction>() {
            int next = this.findNext(-1);

            int findNext(int next) {
               while (next < 6) {
                  next++;
                  switch (next) {
                     case 0:
                        if (!BlockPosInspection.this.east) {
                           break;
                        }

                        return next;
                     case 1:
                        if (!BlockPosInspection.this.west) {
                           break;
                        }

                        return next;
                     case 2:
                        if (!BlockPosInspection.this.up) {
                           break;
                        }

                        return next;
                     case 3:
                        if (!BlockPosInspection.this.down) {
                           break;
                        }

                        return next;
                     case 4:
                        if (!BlockPosInspection.this.south) {
                           break;
                        }

                        return next;
                     case 5:
                        if (BlockPosInspection.this.north) {
                           return next;
                        }
                  }
               }

               return next;
            }

            @Override
            public boolean hasNext() {
               return this.next >= 0 && this.next < 6;
            }

            public Direction next() {
               Direction result = switch (this.next) {
                  case 0 -> Direction.EAST;
                  case 1 -> Direction.WEST;
                  case 2 -> Direction.UP;
                  case 3 -> Direction.DOWN;
                  case 4 -> Direction.SOUTH;
                  case 5 -> Direction.NORTH;
                  default -> null;
               };
               this.next = this.findNext(this.next);
               return result;
            }
         };
      }
   }
}
