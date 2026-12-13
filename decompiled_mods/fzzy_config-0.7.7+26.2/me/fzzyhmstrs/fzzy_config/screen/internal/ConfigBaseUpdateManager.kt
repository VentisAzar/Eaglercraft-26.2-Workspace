package me.fzzyhmstrs.fzzy_config.screen.internal

import java.util.function.BiFunction
import me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.PopupWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.DynamicListWidget.Entry
import me.fzzyhmstrs.fzzy_config.updates.BaseUpdateManager
import me.fzzyhmstrs.fzzy_config.updates.Updatable
import me.fzzyhmstrs.fzzy_config.util.FcText
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.layouts.LayoutElement
import net.minecraft.network.chat.Component

public open class ConfigBaseUpdateManager : BaseUpdateManager {
   protected final var lastPush: String?
      internal set

   public open fun managerId(): String {
      return "Unknown Update Manager"
   }

   public open fun setUpdatableEntry(entry: Updatable) {
   }

   public open fun getUpdatableEntry(key: String): Updatable? {
      return null
   }

   protected open fun pushUpdatableStatesInternal() {
   }

   public fun pushUpdatableStates(scope: String = "") {
      if (!(scope == this.lastPush)) {
         this.lastPush = scope
         this.flush()
         this.pushUpdatableStatesInternal()
      }
   }

   public fun invalidatePush() {
      this.lastPush = null
   }

   public open fun forwardHandlerEntries(): List<BiFunction<DynamicListWidget, Int, out Entry>> {
      return CollectionsKt.emptyList()
   }

   public override fun forwardsHandler() {
      val entries: java.util.List = this.forwardHandlerEntries()
      val var10002: Minecraft = Minecraft.getInstance()
      PopupWidget.Api.push$default(
         PopupWidget.Api,
         PopupWidget.Builder.addDoneWidget$default(
               PopupWidget.Builder(FcText.INSTANCE.translate("fc.config.forwarded") as Component, 0, 0, 6, null)
                  .add(
                     "list",
                     DynamicListWidget(var10002, entries, 0, 0, 190, 120, null, 64, null) as LayoutElement,
                     LayoutWidget.Position.Impl.BELOW,
                     LayoutWidget.Position.Impl.ALIGN_CENTER
                  ),
               null,
               null,
               0,
               7,
               null
            )
            .build(),
         null,
         null,
         6,
         null
      )
   }
}
