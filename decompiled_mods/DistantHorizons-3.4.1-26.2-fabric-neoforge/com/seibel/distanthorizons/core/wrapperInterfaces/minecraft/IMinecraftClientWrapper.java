package com.seibel.distanthorizons.core.wrapperInterfaces.minecraft;

import com.seibel.distanthorizons.core.pos.DhChunkPos;
import com.seibel.distanthorizons.core.pos.blockPos.DhBlockPos;
import com.seibel.distanthorizons.core.pos.blockPos.DhBlockPosMutable;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.IClientLevelWrapper;
import com.seibel.distanthorizons.coreapi.interfaces.dependencyInjection.IBindable;
import org.jetbrains.annotations.Nullable;

public interface IMinecraftClientWrapper extends IBindable {
   boolean hasSinglePlayerServer();

   boolean clientConnectedToDedicatedServer();

   boolean connectedToReplay();

   String getCurrentServerName();

   String getCurrentServerIp();

   String getCurrentServerVersion();

   boolean playerExists();

   DhBlockPos getPlayerBlockPos();

   DhChunkPos getPlayerChunkPos();

   void getPlayerBlockPosMutable(DhBlockPosMutable var1);

   @Nullable
   IClientLevelWrapper getWrappedClientLevel();

   @Nullable
   IClientLevelWrapper getWrappedClientLevel(boolean var1);

   void sendChatMessage(String var1);

   void sendOverlayMessage(String var1);

   void disableVanillaClouds();

   void disableVanillaChunkFadeIn();

   void disableFabulousTransparency();

   IProfilerWrapper getProfiler();

   void crashMinecraft(String var1, Throwable var2);

   void executeOnRenderThread(Runnable var1);

   void showDialog(String var1, String var2, String var3, String var4);

   boolean dialogNeedsAwtHeadless();

   Object getOptionsObject();
}
