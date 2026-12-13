package me.fzzyhmstrs.fzzy_config.util

import io.netty.buffer.ByteBuf
import java.util.Optional
import java.util.function.Predicate
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.client.Minecraft
import net.minecraft.core.DefaultedRegistry
import net.minecraft.core.HolderSet
import net.minecraft.core.Registry
import net.minecraft.core.HolderLookup.Provider
import net.minecraft.core.HolderLookup.RegistryLookup
import net.minecraft.core.HolderSet.Named
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.locale.Language
import net.minecraft.network.Utf8String
import net.minecraft.network.VarInt
import net.minecraft.network.chat.Component
import net.minecraft.network.codec.StreamCodec
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey
import net.minecraft.server.level.ServerPlayer
import net.minecraft.tags.TagKey
import net.minecraft.util.ARGB
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.level.ItemLike

@SourceDebugExtension(["SMAP\nPortingUtils.kt\nKotlin\n*S Kotlin\n*F\n+ 1 PortingUtils.kt\nme/fzzyhmstrs/fzzy_config/util/PortingUtils\n+ 2 fzzy_config.kt\nme/fzzyhmstrs/fzzy_config/Fzzy_configKt\n*L\n1#1,222:1\n27#2:223\n*S KotlinDebug\n*F\n+ 1 PortingUtils.kt\nme/fzzyhmstrs/fzzy_config/util/PortingUtils\n*L\n52#1:223\n*E\n"])
public object PortingUtils {
   public fun getWhite(alpha: Float): Int {
      return ARGB.white(alpha)
   }

   public fun fullAlpha(color: Int): Int {
      return ARGB.opaque(color)
   }

   public fun Player.sendChat(message: Component) {
      `$this$sendChat`.sendSystemMessage(message)
   }

   public fun getDynamicManager(player: ServerPlayer): Provider {
      val `$this$cast$iv`: Any = player.level().getServer().reloadableRegistries().lookup()
      if (`$this$cast$iv` == null) {
         throw NullPointerException("null cannot be cast to non-null type net.minecraft.core.HolderLookup.Provider")
      } else {
         return (Provider)`$this$cast$iv`
      }
   }

   public fun <T : Any> Registry<T>.optional(id: Identifier): Optional<T> {
      val var10000: Optional = `$this$optional`.getOptional(id)
      return var10000
   }

   public fun Provider.anyOptional(key: ResourceKey<out Registry<*>>): Optional<out RegistryLookup<*>> {
      val var10000: Optional = `$this$anyOptional`.lookup(key)
      return var10000
   }

   public fun <T : Any> Provider.optional(key: ResourceKey<out Registry<T>>): Optional<out RegistryLookup<T>> {
      val var10000: Optional = `$this$optional`.lookup(key)
      return var10000
   }

   public fun <T : Any> Registry<T>.tagIdList(): List<Identifier> {
      val var10000: java.util.List = `$this$tagIdList`.listTags().map({ p0: Any ->
         `$tmp0`(p0) as Identifier
      }).toList()
      return var10000
   }

   public fun <T : Any> Registry<T>.tagIdList(predicate: Predicate<Identifier>? = null): List<Identifier> {
      val var10000: java.util.List
      if (predicate == null) {
         var10000 = `$this$tagIdList`.listTags().map({ p0: Any ->
            `$tmp0`(p0) as Identifier
         }).toList()
      } else {
         var10000 = `$this$tagIdList`.listTags().map({ p0: Any ->
            `$tmp0`(p0) as Identifier
         }).filter(predicate).toList()
      }

      return var10000
   }

   public fun <T : Any> RegistryLookup<T>.tagIdList(predicate: Predicate<Identifier>? = null): List<Identifier> {
      val var10000: java.util.List
      if (predicate == null) {
         var10000 = `$this$tagIdList`.listTags().map({ p0: Any ->
            `$tmp0`(p0) as Identifier
         }).toList()
      } else {
         var10000 = `$this$tagIdList`.listTags().map({ p0: Any ->
            `$tmp0`(p0) as Identifier
         }).filter(predicate).toList()
      }

      return var10000
   }

   public fun <T : Any> Registry<T>.namedEntryList(tagKey: TagKey<T>): Optional<Named<T>> {
      val var10000: Optional = `$this$namedEntryList`.get(tagKey)
      return var10000
   }

   public fun <T : Any> TagKey<T>.regRef(): ResourceKey<out Registry<T>> {
      val var10000: ResourceKey = `$this$regRef`.registry()
      return var10000
   }

   public fun TagKey<*>.regRefId(): Identifier {
      val var10000: Identifier = `$this$regRefId`.registry().identifier()
      return var10000
   }

   public fun emptyIngredient(id: String = ""): Ingredient {
      throw UnsupportedOperationException("Ingredients can't be empty; item ID [$id] not found in the Items Registry.")
   }

   public fun itemIngredient(item: ItemLike): Ingredient {
      val var10000: Ingredient = Ingredient.of(item)
      return var10000
   }

   public fun listIngredient(stacks: List<ItemLike>): Ingredient {
      val var10000: Ingredient = Ingredient.of(stacks.stream())
      return var10000
   }

   public fun tagIngredient(tag: TagKey<Item>): Ingredient {
      val var10001: DefaultedRegistry = BuiltInRegistries.ITEM
      val var10000: Ingredient = Ingredient.of(this.namedEntryList(var10001 as Registry, tag).orElseThrow({ 
         UnsupportedOperationException("Ingredients can't be empty; tag [$`$tag`] wasn't found in the Items registry")
      }) as HolderSet)
      return var10000
   }

   public fun isAltDown(): Boolean {
      return Minecraft.getInstance().hasAltDown()
   }

   public fun isShiftDown(): Boolean {
      return Minecraft.getInstance().hasShiftDown()
   }

   public fun isControlDown(): Boolean {
      return Minecraft.getInstance().hasControlDown()
   }

   public fun langKeyExists(key: String): Boolean {
      return Language.getInstance().has(key)
   }

   public object Codecs {
      public final val BOOL: StreamCodec<ByteBuf, Boolean> = object : StreamCodec<ByteBuf, Boolean> {
         public open fun decode(byteBuf: ByteBuf): Boolean {
            return byteBuf.readBoolean()
         }

         public open fun encode(byteBuf: ByteBuf, bl: Boolean) {
            byteBuf.writeBoolean(bl)
         }
      } as StreamCodec

      public final val BYTE: StreamCodec<ByteBuf, Byte> = object : StreamCodec<ByteBuf, Byte> {
         public open fun decode(byteBuf: ByteBuf): Byte {
            return byteBuf.readByte()
         }

         public open fun encode(byteBuf: ByteBuf, b: Byte) {
            byteBuf.writeByte(b)
         }
      } as StreamCodec

      public final val SHORT: StreamCodec<ByteBuf, Short> = object : StreamCodec<ByteBuf, Short> {
         public open fun decode(byteBuf: ByteBuf): Short {
            return byteBuf.readShort()
         }

         public open fun encode(byteBuf: ByteBuf, s: Short) {
            byteBuf.writeShort(s)
         }
      } as StreamCodec

      public final val INT: StreamCodec<ByteBuf, Int> = object : StreamCodec<ByteBuf, Int> {
         public open fun decode(byteBuf: ByteBuf): Int {
            return byteBuf.readInt()
         }

         public open fun encode(byteBuf: ByteBuf, i: Int) {
            byteBuf.writeInt(i)
         }
      } as StreamCodec

      public final val VAR_INT: StreamCodec<ByteBuf, Int> = object : StreamCodec<ByteBuf, Int> {
         public open fun decode(byteBuf: ByteBuf): Int {
            return VarInt.read(byteBuf)
         }

         public open fun encode(byteBuf: ByteBuf, i: Int) {
            VarInt.write(byteBuf, i)
         }
      } as StreamCodec

      public final val LONG: StreamCodec<ByteBuf, Long> = object : StreamCodec<ByteBuf, Long> {
         public open fun decode(byteBuf: ByteBuf): Long {
            return byteBuf.readLong()
         }

         public open fun encode(byteBuf: ByteBuf, l: Long) {
            byteBuf.writeLong(l)
         }
      } as StreamCodec

      public final val FLOAT: StreamCodec<ByteBuf, Float> = object : StreamCodec<ByteBuf, Float> {
         public open fun decode(byteBuf: ByteBuf): Float {
            return byteBuf.readFloat()
         }

         public open fun encode(byteBuf: ByteBuf, f: Float) {
            byteBuf.writeFloat(f)
         }
      } as StreamCodec

      public final val DOUBLE: StreamCodec<ByteBuf, Double> = object : StreamCodec<ByteBuf, Double> {
         public open fun decode(byteBuf: ByteBuf): Double {
            return byteBuf.readDouble()
         }

         public open fun encode(byteBuf: ByteBuf, d: Double) {
            byteBuf.writeDouble(d)
         }
      } as StreamCodec

      public final val STRING: StreamCodec<ByteBuf, String> = object : StreamCodec<ByteBuf, String> {
         public open fun decode(byteBuf: ByteBuf): String {
            val var10000: java.lang.String = Utf8String.read(byteBuf, 32767)
            return var10000
         }

         public open fun encode(byteBuf: ByteBuf, s: String) {
            Utf8String.write(byteBuf, s, 32767)
         }
      } as StreamCodec
   }
}
