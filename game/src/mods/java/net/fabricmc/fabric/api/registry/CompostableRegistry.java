package net.fabricmc.fabric.api.registry;

import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.ComposterBlock;

public final class CompostableRegistry {
	public static final CompostableRegistry INSTANCE = new CompostableRegistry();

	private CompostableRegistry() {}

	public void add(ItemLike item, float chance) {
		ComposterBlock.COMPOSTABLES.put(item.asItem(), chance);
	}
}
