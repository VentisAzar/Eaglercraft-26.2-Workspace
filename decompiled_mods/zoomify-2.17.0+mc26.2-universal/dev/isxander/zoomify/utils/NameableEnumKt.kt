package dev.isxander.zoomify.utils

import dev.isxander.yacl3.api.NameableEnum
import net.minecraft.network.chat.Component

public interface NameableEnumKt : NameableEnum {
   public val localisedName: Component

   public open fun getDisplayName(): Component {
      return this.localisedName
   }

   // $VF: Class flags could not be determined
   internal class DefaultImpls {
      @Deprecated
      @JvmStatic
      fun getDisplayName(`$this`: NameableEnumKt): Component {
         `$this`.getDisplayName()
      }
   }
}
