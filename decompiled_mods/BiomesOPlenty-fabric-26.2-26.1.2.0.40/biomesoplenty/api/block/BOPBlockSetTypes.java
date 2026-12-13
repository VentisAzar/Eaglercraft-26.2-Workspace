package biomesoplenty.api.block;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.BlockSetType.PressurePlateSensitivity;

public class BOPBlockSetTypes {
   public static final BlockSetType ORIGIN_OAK = BlockSetType.register(new BlockSetType("biomesoplenty:origin_oak"));
   public static final BlockSetType FIR = BlockSetType.register(new BlockSetType("biomesoplenty:fir"));
   public static final BlockSetType PINE = BlockSetType.register(new BlockSetType("biomesoplenty:pine"));
   public static final BlockSetType MAPLE = BlockSetType.register(
      new BlockSetType(
         "biomesoplenty:maple",
         true,
         true,
         true,
         PressurePlateSensitivity.EVERYTHING,
         SoundType.CHERRY_WOOD,
         SoundEvents.CHERRY_WOOD_DOOR_CLOSE,
         SoundEvents.CHERRY_WOOD_DOOR_OPEN,
         SoundEvents.CHERRY_WOOD_TRAPDOOR_CLOSE,
         SoundEvents.CHERRY_WOOD_TRAPDOOR_OPEN,
         SoundEvents.CHERRY_WOOD_PRESSURE_PLATE_CLICK_OFF,
         SoundEvents.CHERRY_WOOD_PRESSURE_PLATE_CLICK_ON,
         SoundEvents.CHERRY_WOOD_BUTTON_CLICK_OFF,
         SoundEvents.CHERRY_WOOD_BUTTON_CLICK_ON
      )
   );
   public static final BlockSetType REDWOOD = BlockSetType.register(new BlockSetType("biomesoplenty:redwood"));
   public static final BlockSetType MAHOGANY = BlockSetType.register(new BlockSetType("biomesoplenty:mahogany"));
   public static final BlockSetType JACARANDA = BlockSetType.register(
      new BlockSetType(
         "biomesoplenty:jacaranda",
         true,
         true,
         true,
         PressurePlateSensitivity.EVERYTHING,
         SoundType.CHERRY_WOOD,
         SoundEvents.CHERRY_WOOD_DOOR_CLOSE,
         SoundEvents.CHERRY_WOOD_DOOR_OPEN,
         SoundEvents.CHERRY_WOOD_TRAPDOOR_CLOSE,
         SoundEvents.CHERRY_WOOD_TRAPDOOR_OPEN,
         SoundEvents.CHERRY_WOOD_PRESSURE_PLATE_CLICK_OFF,
         SoundEvents.CHERRY_WOOD_PRESSURE_PLATE_CLICK_ON,
         SoundEvents.CHERRY_WOOD_BUTTON_CLICK_OFF,
         SoundEvents.CHERRY_WOOD_BUTTON_CLICK_ON
      )
   );
   public static final BlockSetType PALM = BlockSetType.register(new BlockSetType("biomesoplenty:palm"));
   public static final BlockSetType WILLOW = BlockSetType.register(new BlockSetType("biomesoplenty:willow"));
   public static final BlockSetType DEAD = BlockSetType.register(new BlockSetType("biomesoplenty:dead"));
   public static final BlockSetType MAGIC = BlockSetType.register(
      new BlockSetType(
         "biomesoplenty:magic",
         true,
         true,
         true,
         PressurePlateSensitivity.EVERYTHING,
         SoundType.CHERRY_WOOD,
         SoundEvents.CHERRY_WOOD_DOOR_CLOSE,
         SoundEvents.CHERRY_WOOD_DOOR_OPEN,
         SoundEvents.CHERRY_WOOD_TRAPDOOR_CLOSE,
         SoundEvents.CHERRY_WOOD_TRAPDOOR_OPEN,
         SoundEvents.CHERRY_WOOD_PRESSURE_PLATE_CLICK_OFF,
         SoundEvents.CHERRY_WOOD_PRESSURE_PLATE_CLICK_ON,
         SoundEvents.CHERRY_WOOD_BUTTON_CLICK_OFF,
         SoundEvents.CHERRY_WOOD_BUTTON_CLICK_ON
      )
   );
   public static final BlockSetType UMBRAN = BlockSetType.register(
      new BlockSetType(
         "biomesoplenty:umbran",
         true,
         true,
         true,
         PressurePlateSensitivity.EVERYTHING,
         SoundType.NETHER_WOOD,
         SoundEvents.NETHER_WOOD_DOOR_CLOSE,
         SoundEvents.NETHER_WOOD_DOOR_OPEN,
         SoundEvents.NETHER_WOOD_TRAPDOOR_CLOSE,
         SoundEvents.NETHER_WOOD_TRAPDOOR_OPEN,
         SoundEvents.NETHER_WOOD_PRESSURE_PLATE_CLICK_OFF,
         SoundEvents.NETHER_WOOD_PRESSURE_PLATE_CLICK_ON,
         SoundEvents.NETHER_WOOD_BUTTON_CLICK_OFF,
         SoundEvents.NETHER_WOOD_BUTTON_CLICK_ON
      )
   );
   public static final BlockSetType HELLBARK = BlockSetType.register(
      new BlockSetType(
         "biomesoplenty:hellbark",
         true,
         true,
         true,
         PressurePlateSensitivity.EVERYTHING,
         SoundType.NETHER_WOOD,
         SoundEvents.NETHER_WOOD_DOOR_CLOSE,
         SoundEvents.NETHER_WOOD_DOOR_OPEN,
         SoundEvents.NETHER_WOOD_TRAPDOOR_CLOSE,
         SoundEvents.NETHER_WOOD_TRAPDOOR_OPEN,
         SoundEvents.NETHER_WOOD_PRESSURE_PLATE_CLICK_OFF,
         SoundEvents.NETHER_WOOD_PRESSURE_PLATE_CLICK_ON,
         SoundEvents.NETHER_WOOD_BUTTON_CLICK_OFF,
         SoundEvents.NETHER_WOOD_BUTTON_CLICK_ON
      )
   );
   public static final BlockSetType EMPYREAL = BlockSetType.register(
      new BlockSetType(
         "biomesoplenty:empyreal",
         true,
         true,
         true,
         PressurePlateSensitivity.EVERYTHING,
         SoundType.NETHER_WOOD,
         SoundEvents.NETHER_WOOD_DOOR_CLOSE,
         SoundEvents.NETHER_WOOD_DOOR_OPEN,
         SoundEvents.NETHER_WOOD_TRAPDOOR_CLOSE,
         SoundEvents.NETHER_WOOD_TRAPDOOR_OPEN,
         SoundEvents.NETHER_WOOD_PRESSURE_PLATE_CLICK_OFF,
         SoundEvents.NETHER_WOOD_PRESSURE_PLATE_CLICK_ON,
         SoundEvents.NETHER_WOOD_BUTTON_CLICK_OFF,
         SoundEvents.NETHER_WOOD_BUTTON_CLICK_ON
      )
   );
}
