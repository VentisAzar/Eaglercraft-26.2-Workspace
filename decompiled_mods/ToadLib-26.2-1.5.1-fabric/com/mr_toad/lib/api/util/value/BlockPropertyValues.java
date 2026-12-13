package com.mr_toad.lib.api.util.value;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.OffsetType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;

public class BlockPropertyValues {
   public static Properties plant() {
      return Properties.of().mapColor(MapColor.COLOR_GREEN).noCollision().instabreak().sound(SoundType.GRASS).offsetType(OffsetType.XZ);
   }

   public static Properties sapling() {
      return Properties.of().mapColor(MapColor.COLOR_GREEN).noCollision().randomTicks().instabreak().sound(SoundType.GRASS);
   }

   public static Properties ladder() {
      return Properties.of().mapColor(MapColor.WOOD).strength(0.4F).sound(SoundType.LADDER).noOcclusion();
   }

   public static Properties pot() {
      return Properties.of().mapColor(MapColor.TERRACOTTA_BROWN).instabreak().noOcclusion();
   }

   public static Properties stone(float s, float s2) {
      return Properties.of().mapColor(MapColor.STONE).sound(SoundType.STONE).strength(s, s2);
   }

   public static Properties stoneWithOuterSoundType(float s, float s2, SoundType type) {
      return Properties.of().mapColor(MapColor.COLOR_GREEN).sound(type).strength(s, s2);
   }

   public static Properties wood(float s, float s2) {
      return Properties.of().mapColor(MapColor.WOOD).sound(SoundType.WOOD).strength(s, s2);
   }
}
