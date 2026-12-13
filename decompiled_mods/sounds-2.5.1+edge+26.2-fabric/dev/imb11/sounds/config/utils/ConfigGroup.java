package dev.imb11.sounds.config.utils;

import com.google.gson.GsonBuilder;
import dev.imb11.mru.LoaderUtils;
import dev.imb11.sounds.api.config.ConfiguredSound;
import dev.imb11.sounds.api.config.DynamicConfiguredSound;
import dev.imb11.sounds.api.config.TagPair;
import dev.imb11.sounds.api.config.adapters.ConfiguredSoundTypeAdapter;
import dev.imb11.sounds.api.config.adapters.DynamicConfiguredSoundTypeAdapter;
import dev.imb11.sounds.api.config.adapters.TagPairTypeAdapter;
import dev.imb11.sounds.config.adapters.HotbarConfiguredSoundTypeAdapter;
import dev.imb11.sounds.config.adapters.InventoryConfiguredSoundTypeAdapter;
import dev.imb11.sounds.sound.HotbarDynamicConfiguredSound;
import dev.imb11.sounds.sound.InventoryDynamicConfiguredSound;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.config.v2.api.ConfigClassHandler;
import dev.isxander.yacl3.config.v2.api.serializer.GsonConfigSerializerBuilder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public abstract class ConfigGroup<T extends ConfigGroup> {
   private ConfigClassHandler<?> handler;
   private final Class<T> clazz;

   protected ConfigGroup(Class<T> clazz) {
      this.clazz = clazz;
   }

   public void save() {
      this.handler.save();
   }

   public void load() {
      if (this.handler == null) {
         this.handler = ConfigClassHandler.createBuilder(this.clazz)
            .id(Identifier.fromNamespaceAndPath("sounds", this.getID()))
            .serializer(
               config -> {
                  GsonConfigSerializerBuilder<T> builder = GsonConfigSerializerBuilder.create(config)
                     .setPath(LoaderUtils.getGameDir().resolve("config/").resolve("sounds/" + this.getID() + ".json"))
                     .appendGsonBuilder(GsonBuilder::setPrettyPrinting);
                  builder = builder.appendGsonBuilder(gson -> {
                     gson.registerTypeAdapter(ConfiguredSound.class, new ConfiguredSoundTypeAdapter());
                     gson.registerTypeAdapter(DynamicConfiguredSound.class, new DynamicConfiguredSoundTypeAdapter());
                     gson.registerTypeAdapter(HotbarDynamicConfiguredSound.class, new HotbarConfiguredSoundTypeAdapter());
                     gson.registerTypeAdapter(InventoryDynamicConfiguredSound.class, new InventoryConfiguredSoundTypeAdapter());
                     gson.registerTypeAdapter(TagPair.class, new TagPairTypeAdapter());
                     return gson;
                  });
                  return builder.build();
               }
            )
            .build();
      }

      this.handler.load();
   }

   public <T extends ConfigGroup> T get() {
      return (T)this.handler.instance();
   }

   public <T extends ConfigGroup> ConfigClassHandler<T> getHandler() {
      return (ConfigClassHandler<T>)this.handler;
   }

   public abstract YetAnotherConfigLib getYACL();

   public abstract Identifier getIcon();

   public abstract Component getName();

   public abstract String getID();
}
