package me.fzzyhmstrs.fzzy_config.annotations

import kotlin.enums.EnumEntries
import me.fzzyhmstrs.fzzy_config.Fzzy_configKt
import me.fzzyhmstrs.fzzy_config.util.FcText
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.resources.Identifier

public enum class Action(restartPrompt: Boolean,
   sprite: Identifier,
   clientPrompt: Component,
   clientUpdateMessage: Component,
   serverUpdateMessage: Component,
   settingTooltip: Component,
   sectionTooltip: Component,
   configTooltip: Component
) {
   RESTART,
   RELOG,
   RELOAD_BOTH,
   RELOAD_DATA,
   RELOAD_RESOURCES;

   public final val restartPrompt: Boolean
   public final val sprite: Identifier
   public final val clientPrompt: Component
   public final val clientUpdateMessage: Component
   public final val serverUpdateMessage: Component
   public final val settingTooltip: Component
   public final val sectionTooltip: Component
   public final val configTooltip: Component

   init {
      this.restartPrompt = restartPrompt
      this.sprite = sprite
      this.clientPrompt = clientPrompt
      this.clientUpdateMessage = clientUpdateMessage
      this.serverUpdateMessage = serverUpdateMessage
      this.settingTooltip = settingTooltip
      this.sectionTooltip = sectionTooltip
      this.configTooltip = configTooltip
   }

   private fun priorityOf(other: Action): Action {
      return if (this === other) this else (if (this.ordinal() < other.ordinal()) this else other)
   }

   internal fun isPriority(other: Action): Boolean {
      return this.priorityOf(other) === this
   }

   @JvmStatic
   fun getEntries(): EnumEntries<Action> {
      $ENTRIES
   }

   // $VF: Failed to inline enum fields
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   @JvmStatic
   fun {
      var var10005: Identifier = Fzzy_configKt.fcId("widget/action_restart")
      var var10006: Component = FcText.INSTANCE.translate("fc.config.restart.update") as Component
      var var10007: MutableComponent = FcText.INSTANCE
         .translate("fc.config.restart.update.client")
         .append(FcText.INSTANCE.lit(" ") as Component)
         .append(
            FcText.INSTANCE
               .underline(
                  FcText.INSTANCE
                     .tooltip(
                        FcText.INSTANCE.command(FcText.INSTANCE.translate("fc.config.restart.update.client.prompt"), "/fzzy_config_restart"),
                        FcText.INSTANCE.translate("fc.config.prompt.hover") as Component
                     )
               )
               .withStyle(ChatFormatting.GOLD) as Component
         )
         val var8: Component = var10007 as Component
      var var10008: Component = FcText.INSTANCE.translate("fc.config.restart.update.server") as Component
      var var10009: MutableComponent = FcText.INSTANCE.translate("fc.config.restart.warning").withStyle(ChatFormatting.RED)
      val var23: Component = var10009 as Component
      var var10010: MutableComponent = FcText.INSTANCE.translate("fc.config.restart.warning.section").withStyle(ChatFormatting.RED)
      val var32: Component = var10010 as Component
      var var10011: MutableComponent = FcText.INSTANCE.translate("fc.config.restart.warning.config").withStyle(ChatFormatting.RED)
      RESTART = Action(true, var10005, var10006, var8, var10008, var23, var32, var10011 as Component)
      var10005 = Fzzy_configKt.fcId("widget/action_relog")
      var10006 = FcText.INSTANCE.translate("fc.config.relog.update") as Component
      var10007 = FcText.INSTANCE
         .translate("fc.config.relog.update.client")
         .append(FcText.INSTANCE.lit(" ") as Component)
         .append(
            FcText.INSTANCE
               .underline(
                  FcText.INSTANCE
                     .command(
                        FcText.INSTANCE
                           .tooltip(
                              FcText.INSTANCE.translate("fc.config.relog.update.client.prompt"),
                              FcText.INSTANCE.translate("fc.config.prompt.hover") as Component
                           ),
                        "/fzzy_config_leave_game"
                     )
               )
               .withStyle(ChatFormatting.GOLD) as Component
         )
         val var10: Component = var10007 as Component
      var10008 = FcText.INSTANCE.translate("fc.config.relog.update.server") as Component
      var10009 = FcText.INSTANCE.translate("fc.config.relog.warning").withStyle(ChatFormatting.RED)
      val var25: Component = var10009 as Component
      var10010 = FcText.INSTANCE.translate("fc.config.relog.warning.section").withStyle(ChatFormatting.RED)
      val var34: Component = var10010 as Component
      var10011 = FcText.INSTANCE.translate("fc.config.relog.warning.config").withStyle(ChatFormatting.RED)
      RELOG = Action(false, var10005, var10006, var10, var10008, var25, var34, var10011 as Component)
      var10005 = Fzzy_configKt.fcId("widget/action_reload_both")
      var10006 = FcText.INSTANCE.translate("fc.config.reload_both.update") as Component
      var10007 = FcText.INSTANCE
         .translate("fc.config.reload_both.update.client")
         .append(FcText.INSTANCE.lit(" ") as Component)
         .append(
            FcText.INSTANCE
               .underline(
                  FcText.INSTANCE
                     .tooltip(
                        FcText.INSTANCE.command(FcText.INSTANCE.translate("fc.config.reload_data.update.prompt"), "/reload"),
                        FcText.INSTANCE.translate("fc.config.prompt.hover") as Component
                     )
               )
               .withStyle(ChatFormatting.GOLD) as Component
         )
         .append(FcText.INSTANCE.lit(" ") as Component)
         .append(
            FcText.INSTANCE
               .underline(
                  FcText.INSTANCE
                     .tooltip(
                        FcText.INSTANCE.command(FcText.INSTANCE.translate("fc.config.reload_resources.update.client.prompt"), "/fzzy_config_reload_resources"),
                        FcText.INSTANCE.translate("fc.config.prompt.hover") as Component
                     )
               )
               .withStyle(ChatFormatting.GOLD) as Component
         )
         val var12: Component = var10007 as Component
      val var18: MutableComponent = FcText.INSTANCE
         .translate("fc.config.reload_both.update.server")
         .append(FcText.INSTANCE.lit(" ") as Component)
         .append(
            FcText.INSTANCE
               .underline(
                  FcText.INSTANCE
                     .tooltip(
                        FcText.INSTANCE.command(FcText.INSTANCE.translate("fc.config.reload_data.update.prompt"), "/reload"),
                        FcText.INSTANCE.translate("fc.config.prompt.hover") as Component
                     )
               )
               .withStyle(ChatFormatting.GOLD) as Component
         )
         var10008 = var18 as Component
      var10009 = FcText.INSTANCE.translate("fc.config.reload_both.warning").withStyle(ChatFormatting.GOLD)
      val var27: Component = var10009 as Component
      var10010 = FcText.INSTANCE.translate("fc.config.reload_both.warning.section").withStyle(ChatFormatting.GOLD)
      val var36: Component = var10010 as Component
      var10011 = FcText.INSTANCE.translate("fc.config.reload_both.warning.config").withStyle(ChatFormatting.GOLD)
      RELOAD_BOTH = Action(false, var10005, var10006, var12, var10008, var27, var36, var10011 as Component)
      var10005 = Fzzy_configKt.fcId("widget/action_reload_data")
      var10006 = FcText.INSTANCE.translate("fc.config.reload_data.update") as Component
      var10007 = FcText.INSTANCE
         .translate("fc.config.reload_data.update.client")
         .append(FcText.INSTANCE.lit(" ") as Component)
         .append(
            FcText.INSTANCE
               .underline(
                  FcText.INSTANCE
                     .tooltip(
                        FcText.INSTANCE.command(FcText.INSTANCE.translate("fc.config.reload_data.update.prompt"), "/reload"),
                        FcText.INSTANCE.translate("fc.config.prompt.hover") as Component
                     )
               )
               .withStyle(ChatFormatting.GOLD) as Component
         )
         val var14: Component = var10007 as Component
      val var20: MutableComponent = FcText.INSTANCE
         .translate("fc.config.reload_data.update.server")
         .append(FcText.INSTANCE.lit(" ") as Component)
         .append(
            FcText.INSTANCE
               .underline(
                  FcText.INSTANCE
                     .tooltip(
                        FcText.INSTANCE.command(FcText.INSTANCE.translate("fc.config.reload_data.update.prompt"), "/reload"),
                        FcText.INSTANCE.translate("fc.config.prompt.hover") as Component
                     )
               )
               .withStyle(ChatFormatting.GOLD) as Component
         )
         var10008 = var20 as Component
      var10009 = FcText.INSTANCE.translate("fc.config.reload_data.warning").withStyle(ChatFormatting.GOLD)
      val var29: Component = var10009 as Component
      var10010 = FcText.INSTANCE.translate("fc.config.reload_data.warning.section").withStyle(ChatFormatting.GOLD)
      val var38: Component = var10010 as Component
      var10011 = FcText.INSTANCE.translate("fc.config.reload_data.warning.config").withStyle(ChatFormatting.GOLD)
      RELOAD_DATA = Action(false, var10005, var10006, var14, var10008, var29, var38, var10011 as Component)
      var10005 = Fzzy_configKt.fcId("widget/action_reload_resources")
      var10006 = FcText.INSTANCE.translate("fc.config.reload_resources.update") as Component
      var10007 = FcText.INSTANCE
         .translate("fc.config.reload_resources.update.client")
         .append(FcText.INSTANCE.lit(" ") as Component)
         .append(
            FcText.INSTANCE
               .underline(
                  FcText.INSTANCE
                     .tooltip(
                        FcText.INSTANCE.command(FcText.INSTANCE.translate("fc.config.reload_resources.update.client.prompt"), "/fzzy_config_reload_resources"),
                        FcText.INSTANCE.translate("fc.config.prompt.hover") as Component
                     )
               )
               .withStyle(ChatFormatting.GOLD) as Component
         )
         val var16: Component = var10007 as Component
      var10008 = FcText.INSTANCE.translate("fc.config.reload_resources.update.server") as Component
      var10009 = FcText.INSTANCE.translate("fc.config.reload_resources.warning").withStyle(ChatFormatting.GOLD)
      val var31: Component = var10009 as Component
      var10010 = FcText.INSTANCE.translate("fc.config.reload_resources.warning.section").withStyle(ChatFormatting.GOLD)
      val var40: Component = var10010 as Component
      var10011 = FcText.INSTANCE.translate("fc.config.reload_resources.warning.config").withStyle(ChatFormatting.GOLD)
      RELOAD_RESOURCES = Action(false, var10005, var10006, var16, var10008, var31, var40, var10011 as Component)
   }
}
