package com.seibel.distanthorizons.api.interfaces.override.rendering;

import com.seibel.distanthorizons.api.interfaces.override.IDhApiOverrideable;

public interface IDhApiFramebuffer extends IDhApiOverrideable {
   boolean overrideThisFrame();

   void bind();

   void addDepthAttachment(int var1, boolean var2);

   int getId();

   int getStatus();

   void addColorAttachment(int var1, int var2);

   void destroy();
}
