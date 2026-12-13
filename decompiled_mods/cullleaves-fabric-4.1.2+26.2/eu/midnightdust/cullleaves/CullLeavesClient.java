package eu.midnightdust.cullleaves;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import eu.midnightdust.cullleaves.config.CullLeavesConfig;
import eu.midnightdust.lib.config.MidnightConfig;
import java.io.IOException;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.MangroveRootsBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CullLeavesClient implements ModInitializer {
   public static final String MOD_ID = "cullleaves";
   public static final Logger LOGGER = LoggerFactory.getLogger("cullleaves");
   public static boolean forceLeafCulling = false;
   public static boolean forceHideInnerLeaves = false;

   public static boolean shouldHideBlock(BlockAndTintGetter world, BlockPos pos) {
      if (!forceHideInnerLeaves) {
         return false;
      }

      boolean shouldForceCull = true;

      for (Direction dir : Direction.values()) {
         BlockState otherState = world.getBlockState(pos.relative(dir));
         if (!(otherState.getBlock() instanceof LeavesBlock) && !otherState.isFaceSturdy(world, pos, dir.getOpposite())) {
            shouldForceCull = false;
            break;
         }
      }

      return shouldForceCull;
   }

   public static boolean isLeafSideInvisible(BlockState neighborState) {
      return !CullLeavesConfig.enabled && !forceLeafCulling ? false : neighborState.getBlock() instanceof LeavesBlock;
   }

   public static boolean isRootSideInvisible(BlockState neighborState) {
      return CullLeavesConfig.cullRoots ? neighborState.getBlock() instanceof MangroveRootsBlock : false;
   }

   public void onInitialize() {
      MidnightConfig.init("cullleaves", CullLeavesConfig.class);
      FabricLoader.getInstance()
         .getModContainer("cullleaves")
         .ifPresent(
            modContainer -> ResourceLoader.registerBuiltinPack(
               Identifier.fromNamespaceAndPath("cullleaves", "smartleaves"), modContainer, PackActivationType.NORMAL
            )
         );
      ResourceLoader.get(PackType.CLIENT_RESOURCES)
         .registerReloadListener(Identifier.fromNamespaceAndPath("cullleaves", "resourcepack_options"), CullLeavesClient.ReloadListener.INSTANCE);
   }

   public static class ReloadListener implements ResourceManagerReloadListener {
      public static final CullLeavesClient.ReloadListener INSTANCE = new CullLeavesClient.ReloadListener();

      private ReloadListener() {
      }

      public void onResourceManagerReload(ResourceManager manager) {
         CullLeavesClient.forceLeafCulling = false;
         CullLeavesClient.forceHideInnerLeaves = false;
         manager.listResources("options", path -> path.toString().startsWith("cullleaves") && path.toString().endsWith("options.json"))
            .forEach((id, resource) -> {
               try {
                  JsonObject json = JsonParser.parseReader(resource.openAsReader()).getAsJsonObject();
                  if (json.has("forceLeafCulling")) {
                     CullLeavesClient.forceLeafCulling = json.get("forceLeafCulling").getAsBoolean();
                     CullLeavesClient.LOGGER.info("Forcing leaf culling as requested by resourcepack");
                  }

                  if (json.has("forceHideInnerLeaves")) {
                     CullLeavesClient.forceHideInnerLeaves = json.get("forceHideInnerLeaves").getAsBoolean();
                     CullLeavesClient.LOGGER.info("Not rendering inner leaves as requested by resourcepack");
                  }
               } catch (IOException e) {
                  throw new RuntimeException(e);
               }
            });
      }
   }
}
