package com.ishland.c2me.fixes.worldgen.threading_issues.common;

import net.minecraft.world.level.levelgen.structure.structures.StrongholdPieces;
import net.minecraft.world.level.levelgen.structure.structures.StrongholdPieces.StrongholdPiece;

public interface IStrongholdGenerator {
   ThreadLocal<Class<? extends StrongholdPiece>> getActivePieceTypeThreadLocal();

   class Holder {
      public static final IStrongholdGenerator INSTANCE = (IStrongholdGenerator)(new StrongholdPieces());
   }
}
