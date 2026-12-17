package net.fabricmc.fabric.api.registry;

import net.minecraft.world.level.block.Block;

public final class StrippableBlockRegistry {
	private StrippableBlockRegistry() {}

	public static void register(Block input, Block stripped) {
		// AXE_STRIPPABLES in AxeItem if accessible, or no-op/map
		try {
			java.util.Map<Block, Block> map = (java.util.Map<Block, Block>) net.minecraft.world.item.AxeItem.STRIPPABLES;
			if (map != null) {
				map.put(input, stripped);
			}
		} catch (Throwable ignored) {}
	}
}
