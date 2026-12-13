package com.seibel.distanthorizons.core.wrapperInterfaces.modLoader;

import com.seibel.distanthorizons.coreapi.interfaces.dependencyInjection.IBindable;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

public interface IForgeServerProxy extends IBindable {
   <T> CompletableFuture<T> scheduleTickTask(boolean var1, Supplier<T> var2);
}
