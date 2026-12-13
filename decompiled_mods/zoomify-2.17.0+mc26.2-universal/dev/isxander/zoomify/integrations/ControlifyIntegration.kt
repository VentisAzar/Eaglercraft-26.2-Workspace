package dev.isxander.zoomify.integrations

import dev.isxander.controlify.api.ControlifyApi
import dev.isxander.controlify.api.entrypoint.ControlifyEntrypoint
import dev.isxander.controlify.api.entrypoint.InitContext
import dev.isxander.controlify.api.entrypoint.PreInitContext
import dev.isxander.controlify.api.event.ControlifyEvents
import dev.isxander.controlify.api.ingameinput.LookInputModifier
import dev.isxander.yacl3.config.v3.KotlinExtsKt
import dev.isxander.zoomify.Zoomify
import dev.isxander.zoomify.config.ZoomifySettings
import net.minecraft.util.Mth
import org.joml.Vector2f

public object ControlifyIntegration : ControlifyEntrypoint {
   public open fun onControllersDiscovered(controlify: ControlifyApi) {
   }

   public open fun onControlifyInit(context: InitContext) {
      ControlifyEvents.LOOK_INPUT_MODIFIER
         .register(
            { it: LookInputModifier ->
               var var1: Vector2f = it.lookInput()
               var1.x = var1.x
                  / (float)Mth.lerp(
                     (KotlinExtsKt.getValue(ZoomifySettings.Companion.getRelativeSensitivity()) as java.lang.Number).doubleValue() / 100.0,
                     1.0,
                     Zoomify.INSTANCE.previousZoomDivisor
                  )
                  var1 = it.lookInput()
               var1.y = var1.y
                  / (float)Mth.lerp(
                     (KotlinExtsKt.getValue(ZoomifySettings.Companion.getRelativeSensitivity()) as java.lang.Number).doubleValue() / 100.0,
                     1.0,
                     Zoomify.INSTANCE.previousZoomDivisor
                  )
               }
         )
      }

   public open fun onControlifyPreInit(context: PreInitContext) {
   }
}
