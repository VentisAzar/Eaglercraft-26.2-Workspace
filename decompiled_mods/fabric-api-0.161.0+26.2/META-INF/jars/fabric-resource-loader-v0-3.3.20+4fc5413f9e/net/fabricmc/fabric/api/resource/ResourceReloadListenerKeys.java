package net.fabricmc.fabric.api.resource;

import net.fabricmc.fabric.api.resource.v1.reloader.ResourceReloaderKeys.Client;
import net.fabricmc.fabric.api.resource.v1.reloader.ResourceReloaderKeys.Server;
import net.minecraft.resources.Identifier;

@Deprecated
public final class ResourceReloadListenerKeys {
   public static final Identifier SOUNDS = Client.SOUNDS;
   public static final Identifier FONTS = Client.FONTS;
   public static final Identifier MODELS = Client.MODELS;
   public static final Identifier LANGUAGES = Client.LANGUAGES;
   public static final Identifier TEXTURES = Client.TEXTURES;
   public static final Identifier RECIPES = Server.RECIPES;
   public static final Identifier ADVANCEMENTS = Server.ADVANCEMENTS;
   public static final Identifier FUNCTIONS = Server.FUNCTIONS;

   private ResourceReloadListenerKeys() {
   }
}
