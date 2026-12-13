package me.shedaniel.autoconfig.gui.registry.api;

import java.lang.reflect.Field;
import java.util.List;
import me.shedaniel.clothconfig2.api.AbstractConfigListEntry;

@FunctionalInterface
public interface GuiProvider {
   List<AbstractConfigListEntry> get(String var1, Field var2, Object var3, Object var4, GuiRegistryAccess var5);
}
