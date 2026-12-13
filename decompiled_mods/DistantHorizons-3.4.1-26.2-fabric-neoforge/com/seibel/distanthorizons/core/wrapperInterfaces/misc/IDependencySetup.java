package com.seibel.distanthorizons.core.wrapperInterfaces.misc;

import com.seibel.distanthorizons.api.enums.config.EDhApiRenderingEngine;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.AbstractDhApiRenderDefinition;
import com.seibel.distanthorizons.coreapi.interfaces.dependencyInjection.IBindable;
import java.util.concurrent.CompletableFuture;

public interface IDependencySetup extends IBindable {
   CompletableFuture<String> setRenderingApiBindingsFromConfigAsync() throws Exception;

   CompletableFuture<String> trySetRenderDefinitionAsync(AbstractDhApiRenderDefinition var1, EDhApiRenderingEngine var2, String var3);

   CompletableFuture<Void> clearRenderDefinitionOverrideAsync();
}
