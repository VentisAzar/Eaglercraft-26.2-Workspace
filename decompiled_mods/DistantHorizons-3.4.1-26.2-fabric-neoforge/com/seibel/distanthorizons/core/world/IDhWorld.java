package com.seibel.distanthorizons.core.world;

import com.seibel.distanthorizons.core.level.IDhLevel;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.ILevelWrapper;
import java.io.Closeable;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface IDhWorld extends Closeable {
   @Nullable
   IDhLevel getOrLoadLevel(@NotNull ILevelWrapper var1);

   @Nullable
   IDhLevel getLevel(@NotNull ILevelWrapper var1);

   Iterable<? extends IDhLevel> getAllLoadedLevels();

   int getLoadedLevelCount();

   boolean unloadLevel(@NotNull ILevelWrapper var1);
}
