package me.fzzyhmstrs.fzzy_config.screen

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screens.Screen

@FunctionalInterface
public fun interface ConfigScreenProvider {
   public abstract fun provideScreen(namespace: String, scope: String): Screen? {
   }

   public open fun openScreen(namespace: String, scope: String): Boolean {
      val var10000: Screen = this.provideScreen(namespace, scope)
      if (var10000 == null) {
         return false
      } else {
         Minecraft.getInstance().gui.setScreen(var10000)
         return true
      }
   }

   // $VF: Class flags could not be determined
   internal class DefaultImpls {
      @Deprecated
      @JvmStatic
      fun openScreen(`$this`: ConfigScreenProvider, namespace: java.lang.String, scope: java.lang.String): Boolean {
         `$this`.openScreen(namespace, scope)
      }
   }
}
