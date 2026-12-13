package com.seibel.distanthorizons.api.interfaces.render;

import java.util.Collection;

public interface IDhApiCustomRenderRegister {
   void add(IDhApiRenderableBoxGroup var1) throws IllegalArgumentException;

   IDhApiRenderableBoxGroup remove(long var1);

   Collection<? extends IDhApiRenderableBoxGroup> getRenderBoxList();
}
