package com.ishland.c2me.rewrites.chunksystem.common.compat.internal_api;

import com.ishland.c2me.rewrites.chunksystem.common.NewChunkStatus;
import java.util.ArrayList;
import net.minecraft.world.level.chunk.status.ChunkStatus;

public class NewStatusHook {
   public static void beforeVanillaStatusRegister(ArrayList<NewChunkStatus> pending, ChunkStatus nextStatus) {
   }
}
