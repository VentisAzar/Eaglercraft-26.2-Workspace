package net.caffeinemc.mods.sodium.client.render.helper;

import java.util.List;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;

public interface ListStorage {
   List<BlockStateModelPart> clearAndGet();
}
