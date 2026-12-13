package dev.architectury.hooks.level.entity.fabric;

import dev.architectury.utils.value.IntValue;
import net.minecraft.world.entity.item.ItemEntity;

public class ItemEntityHooksImpl {
   public static IntValue lifespan(ItemEntity entity) {
      return new IntValue() {
         public void accept(int value) {
         }

         @Override
         public int getAsInt() {
            return 6000;
         }
      };
   }
}
