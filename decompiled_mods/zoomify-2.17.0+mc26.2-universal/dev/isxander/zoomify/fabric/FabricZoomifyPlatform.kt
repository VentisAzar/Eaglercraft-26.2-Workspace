package dev.isxander.zoomify.fabric

import com.mojang.brigadier.CommandDispatcher
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import dev.isxander.zoomify.platform.ZoomifyPlatform
import java.nio.file.Path
import kotlin.jvm.functions.Function1
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.client.KeyMapping
import net.minecraft.client.Minecraft
import net.minecraft.commands.CommandBuildContext

public object FabricZoomifyPlatform : ZoomifyPlatform {
   public open val configDir: Path
      public open get() {
         val var10000: Path = FabricLoader.getInstance().getConfigDir()
         return var10000
      }


   public override fun registerKeyMapping(keyMapping: KeyMapping) {
      KeyMappingHelper.registerKeyMapping(keyMapping)
   }

   public override fun onClientTickEnd(block: (Minecraft) -> Unit) {
      ClientTickEvents.END_CLIENT_TICK.register(block.dev/isxander/zoomify/fabric/FabricZoomifyPlatform##Lambda_0_72(block))
   }

   public override fun registerSimpleClientCommand(literal: String, executor: () -> Unit) {
      ClientCommandRegistrationCallback.EVENT.register({ dispatcher: CommandDispatcher, var3: CommandBuildContext ->
         dispatcher.register(LiteralArgumentBuilder.literal(`$literal`).executes({ it: CommandContext ->
            `$executor`()
            0
         }) as LiteralArgumentBuilder)
      })
   }

   @JvmStatic
   fun `onClientTickEnd$invoke`(var0: Function1, p0: Minecraft) {
      var0(p0)
   }
}
