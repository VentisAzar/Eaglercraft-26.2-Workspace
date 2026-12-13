package me.fzzyhmstrs.fzzy_config.networking

import java.util.UUID
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type

internal class SettingForwardCustomPayload(update: String, player: UUID, scope: String, summary: String) : CustomPacketPayload {
   public final val update: String
   public final val player: UUID
   public final val scope: String
   public final val summary: String

   init {
      this.update = update
      this.player = player
      this.scope = scope
      this.summary = summary
   }

   public constructor(buf: FriendlyByteBuf)  {
      val var10001: java.lang.String = buf.readUtf()
      val var10002: UUID = buf.readUUID()
      val var10003: java.lang.String = buf.readUtf()
      val var10004: java.lang.String = buf.readUtf()
      this(var10001, var10002, var10003, var10004)
   }

   public fun write(buf: FriendlyByteBuf) {
      buf.writeUtf(this.update)
      buf.writeUUID(this.player)
      buf.writeUtf(this.scope)
      buf.writeUtf(this.summary)
   }

   public open fun type(): Type<out CustomPacketPayload> {
      return type
   }

   @JvmStatic
   fun {
      val var10000: StreamCodec = CustomPacketPayload.codec({ c: SettingForwardCustomPayload, b: FriendlyByteBuf ->
         c.write(b)
      }, { b: FriendlyByteBuf ->
         SettingForwardCustomPayload(b)
      })
      codec = var10000
   }

   public companion object {
      public final val type: Type<SettingForwardCustomPayload>
      public final val codec: StreamCodec<FriendlyByteBuf, SettingForwardCustomPayload>
   }
}
