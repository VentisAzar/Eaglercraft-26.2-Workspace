package dev.isxander.zoomify.neoforge

import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import dev.isxander.zoomify.platform.ZoomifyPlatform
import dev.nyon.klf.KlfLoadingContextKt
import java.nio.file.Path
import net.minecraft.client.KeyMapping
import net.minecraft.client.Minecraft
import net.neoforged.fml.loading.FMLPaths
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent
import net.neoforged.neoforge.client.event.ClientTickEvent.Pre
import net.neoforged.neoforge.common.NeoForge

public object NeoforgeZoomifyPlatform : ZoomifyPlatform {
   public open val configDir: Path
      public open get() {
         val var10000: Path = FMLPaths.CONFIGDIR.get()
         return var10000
      }


   public override fun registerKeyMapping(keyMapping: KeyMapping) {
      KlfLoadingContextKt.getMOD_BUS().addListener({ event: RegisterKeyMappingsEvent ->
         event.register(`$keyMapping`)
      })
   }

   public override fun onClientTickEnd(block: (Minecraft) -> Unit) {
      NeoForge.EVENT_BUS.addListener({ it: Pre ->
         `$block`(minecraft)
      })
   }

   public override fun registerSimpleClientCommand(literal: String, executor: () -> Unit) {
      NeoForge.EVENT_BUS.addListener({ event: RegisterClientCommandsEvent ->
         event.getDispatcher().register(LiteralArgumentBuilder.literal(`$literal`).executes({ it: CommandContext ->
            `$executor`()
            0
         }) as LiteralArgumentBuilder)
      })
   }
}
