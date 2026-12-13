package com.frikinjay.letmedespawn.mixin;

import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Mob.class)
public interface MobAccessor {
   @Accessor("persistenceRequired")
   void setPersistenceRequiredField(boolean var1);

   @Accessor("persistenceRequired")
   boolean getPersistenceRequiredField();
}
