package dev.isxander.controlify.api.entrypoint;

import dev.isxander.controlify.api.ControlifyApi;

public interface ControlifyEntrypoint {
   void onControllersDiscovered(ControlifyApi controlify);

   void onControlifyInit(InitContext context);

   void onControlifyPreInit(PreInitContext context);
}
