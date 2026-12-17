package de.cristelknight.cristellib.platform.services;

import com.mojang.datafixers.util.Pair;
import de.cristelknight.cristellib.api.CristelLibAPI;
import de.cristelknight.cristellib.util.Platform;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackResources;

public interface IPlatformHelper {
   Path getConfigDirectory();

   InputStream getResourceStream(String var1, String var2);

   Pair<PackResources, PackResources> registerBuiltinResourcePack(Identifier var1, Component var2);

   PackResources createOverlay(PackResources var1, String var2);

   String getModDisplayName(String var1);

   Platform getPlatform();

   boolean isClient();

   void findInModFiles(String var1, String var2, Predicate<Path> var3, Consumer<String> var4);

   Map<String, CristelLibAPI> getApis();

   boolean isDevelopmentEnvironment();
}
