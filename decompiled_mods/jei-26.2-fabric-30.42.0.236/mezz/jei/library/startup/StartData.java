package mezz.jei.library.startup;

import java.util.List;
import mezz.jei.api.IModPlugin;
import mezz.jei.common.network.IConnectionToServer;
import mezz.jei.library.config.JeiConfigData;

public record StartData(List<IModPlugin> plugins, IConnectionToServer serverConnection, JeiConfigData configData) {
}
