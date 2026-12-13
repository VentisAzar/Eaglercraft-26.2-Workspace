package dev.isxander.controlify.api.entrypoint;

import dev.isxander.controlify.api.bind.ControlifyBindApi;
import dev.isxander.controlify.api.contextual.ContextualDomainRegistry;

public interface PreInitContext {
   ControlifyBindApi bindings();

   ContextualDomainRegistry contextualDomains();
}
