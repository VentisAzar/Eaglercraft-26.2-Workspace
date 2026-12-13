package dev.isxander.zoomify.utils

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.components.toasts.SystemToast
import net.minecraft.client.gui.components.toasts.SystemToast.SystemToastId
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier

public final val minecraft: Minecraft
   public final get() {
      val var10000: Minecraft = Minecraft.getInstance()
      return var10000
   }


public fun toast(title: Component, description: Component, longer: Boolean = false) {
   val var4: SystemToastId = if (longer) SystemToastId.UNSECURE_SERVER_WARNING else SystemToastId.PERIODIC_NOTIFICATION
   SystemToast.add(minecraft.gui.toastManager(), var4, title, description)
}

public fun zoomifyRl(path: String): Identifier {
   val var10000: Identifier = Identifier.fromNamespaceAndPath("zoomify", path)
   return var10000
}

public fun Minecraft.setScreen(screen: Screen?) {
   `$this$setScreen`.gui.setScreen(screen)
}

public final val screen: Screen?
   public final get() {
      return `$this$screen`.gui.screen()
   }

