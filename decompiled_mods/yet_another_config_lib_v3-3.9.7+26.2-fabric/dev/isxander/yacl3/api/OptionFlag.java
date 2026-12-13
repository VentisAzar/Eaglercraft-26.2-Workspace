package dev.isxander.yacl3.api;

import dev.isxander.yacl3.gui.RequireRestartScreen;
import dev.isxander.yacl3.gui.utils.GuiUtils;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;

@FunctionalInterface
public interface OptionFlag extends Consumer<Minecraft> {
   OptionFlag GAME_RESTART = client -> GuiUtils.setScreen(new RequireRestartScreen(GuiUtils.getCurrentScreen()));
   OptionFlag RELOAD_CHUNKS = client -> client.levelExtractor.allChanged();
   @Deprecated
   OptionFlag WORLD_RENDER_UPDATE = RELOAD_CHUNKS;
   OptionFlag ASSET_RELOAD = Minecraft::delayTextureReload;
}
