package com.anthonyhilyard.iceberg.services;

import java.util.function.Supplier;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.PreparableReloadListener;

public interface IReloadListenerRegistrar {
   void registerListener(PreparableReloadListener var1, Identifier var2);

   void registerListener(Supplier<PreparableReloadListener> var1, Identifier var2);
}
