package net.fabricmc.fabric.api.registry;

import net.minecraft.world.level.block.Block;

public final class OxidizableBlocksRegistry {
	private OxidizableBlocksRegistry() {}

	public static void registerWaxable(Block unwaxed, Block waxed) {
		try {
			java.util.Map<Block, Block> map = (java.util.Map<Block, Block>) (Object) net.minecraft.world.item.HoneycombItem.WAXABLES.get();
			if (map != null) {
				map.put(unwaxed, waxed);
			}
		} catch (Throwable ignored) {}
	}

	public static void registerNextStage(Block current, Block next) {
		try {
			java.util.Map<Block, Block> map = (java.util.Map<Block, Block>) (Object) net.minecraft.world.level.block.WeatheringCopper.NEXT_BY_BLOCK.get();
			if (map != null) {
				map.put(current, next);
			}
		} catch (Throwable ignored) {}
	}
}
