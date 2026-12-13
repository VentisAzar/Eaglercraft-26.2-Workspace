package me.fzzyhmstrs.fzzy_config

import net.minecraft.resources.Identifier

internal fun String.fcId(): Identifier {
   val var10000: Identifier = Identifier.fromNamespaceAndPath("fzzy_config", `$this$fcId`)
   return var10000
}

internal fun String.simpleId(): Identifier {
   val var10000: Identifier = Identifier.parse(`$this$simpleId`)
   return var10000
}

internal fun String.nsId(path: String): Identifier {
   val var10000: Identifier = Identifier.fromNamespaceAndPath(`$this$nsId`, path)
   return var10000
}
