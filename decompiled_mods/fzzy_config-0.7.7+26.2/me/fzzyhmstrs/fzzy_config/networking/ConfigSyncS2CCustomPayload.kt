package me.fzzyhmstrs.fzzy_config.networking

import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type

internal class ConfigSyncS2CCustomPayload(id: String, serializedConfig: String) : CustomPacketPayload {
   public final val id: String
   public final val serializedConfig: String

   init {
      this.id = id
      this.serializedConfig = serializedConfig
   }

   public constructor(buf: FriendlyByteBuf)  {
      val var10001: java.lang.String = buf.readUtf()
      val var10002: java.lang.String = buf.readUtf(Integer.MAX_VALUE)
      this(var10001, var10002)
   }

   public fun write(buf: FriendlyByteBuf) {
      buf.writeUtf(this.id)
      buf.writeUtf(this.serializedConfig, Integer.MAX_VALUE)
   }

   public open fun type(): Type<out CustomPacketPayload> {
      return type
   }

   @JvmStatic
   fun {
      val var10000: StreamCodec = CustomPacketPayload.codec({ c: ConfigSyncS2CCustomPayload, b: FriendlyByteBuf ->
         c.write(b)
      }, { b: FriendlyByteBuf ->
         ConfigSyncS2CCustomPayload(b)
      })
      codec = var10000
   }

   public companion object {
      public final val type: Type<ConfigSyncS2CCustomPayload>
      public final val codec: StreamCodec<FriendlyByteBuf, ConfigSyncS2CCustomPayload>
   }
}
