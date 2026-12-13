package net.caffeinemc.mods.lithium.common.services;

import java.util.ArrayList;
import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public interface PlatformEntityAccess {
   PlatformEntityAccess INSTANCE = Services.load(PlatformEntityAccess.class);

   void addEnderDragonParts(Level var1, Entity var2, AABB var3, Predicate<? super Entity> var4, ArrayList<Entity> var5);
}
