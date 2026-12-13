package net.stardustlabs.terralith.client;

import java.util.Map.Entry;
import java.util.function.Consumer;
import net.minecraft.client.gui.Font;
import net.stardustlabs.terralith.config.ConfigHandler;
import net.stardustlabs.terralith.config.ConfigState;

public interface ConfigListBuilder {
   void addCategory(String var1, Font var2);

   void addText(String var1, Font var2);

   void addBoolean(String var1, Consumer<Boolean> var2, boolean var3, boolean var4);

   default void build(Font font) {
      ConfigState state = ConfigHandler.getState();
      this.addText("warning", font);
      this.addCategory("modules", font);

      for (Entry<String, Boolean> entry : ConfigState.DEFAULT_MODULES.modules.entrySet()) {
         String key = entry.getKey();
         this.addBoolean(key, value -> state.modules.setModule(key, value), state.modules.getModule(key), entry.getValue());
      }
   }
}
