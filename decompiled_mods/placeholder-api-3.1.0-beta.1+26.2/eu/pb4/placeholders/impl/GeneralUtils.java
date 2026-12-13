package eu.pb4.placeholders.impl;

import com.mojang.datafixers.util.Either;
import eu.pb4.placeholders.api.node.KeybindNode;
import eu.pb4.placeholders.api.node.LiteralNode;
import eu.pb4.placeholders.api.node.NbtNode;
import eu.pb4.placeholders.api.node.ScoreNode;
import eu.pb4.placeholders.api.node.SelectorNode;
import eu.pb4.placeholders.api.node.TextNode;
import eu.pb4.placeholders.api.node.TranslatedNode;
import eu.pb4.placeholders.api.node.parent.ColorNode;
import eu.pb4.placeholders.api.node.parent.DynamicShadowNode;
import eu.pb4.placeholders.api.node.parent.FormattingNode;
import eu.pb4.placeholders.api.node.parent.GradientNode;
import eu.pb4.placeholders.api.node.parent.HoverNode;
import eu.pb4.placeholders.api.node.parent.ParentNode;
import eu.pb4.placeholders.api.node.parent.ParentTextNode;
import eu.pb4.placeholders.api.node.parent.StyledNode;
import java.util.ArrayList;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.chat.ClickEvent.ChangePage;
import net.minecraft.network.chat.ClickEvent.CopyToClipboard;
import net.minecraft.network.chat.ClickEvent.OpenFile;
import net.minecraft.network.chat.ClickEvent.OpenUrl;
import net.minecraft.network.chat.ClickEvent.RunCommand;
import net.minecraft.network.chat.ClickEvent.SuggestCommand;
import net.minecraft.network.chat.HoverEvent.EntityTooltipInfo;
import net.minecraft.network.chat.HoverEvent.ShowEntity;
import net.minecraft.network.chat.HoverEvent.ShowItem;
import net.minecraft.network.chat.HoverEvent.ShowText;
import net.minecraft.network.chat.contents.KeybindContents;
import net.minecraft.network.chat.contents.NbtContents;
import net.minecraft.network.chat.contents.PlainTextContents;
import net.minecraft.network.chat.contents.ScoreContents;
import net.minecraft.network.chat.contents.SelectorContents;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.network.chat.contents.PlainTextContents.LiteralContents;
import net.minecraft.network.chat.contents.data.BlockDataSource;
import net.minecraft.network.chat.contents.data.EntityDataSource;
import net.minecraft.network.chat.contents.data.StorageDataSource;
import net.minecraft.network.chat.contents.objects.ObjectInfo;
import net.minecraft.util.CompilableString;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Internal
public class GeneralUtils {
   public static final Logger LOGGER = LoggerFactory.getLogger("Text Placeholder API");
   public static final boolean IS_DEV = LoaderUtil.IS_DEV;
   public static final TextNode[] CASTER = new TextNode[0];

   public static String durationToString(long x) {
      long seconds = x % 60L;
      long minutes = x / 60L % 60L;
      long hours = x / 3600L % 24L;
      long days = x / 86400L;
      if (days > 0L) {
         return String.format("%dd%dh%dm%ds", days, hours, minutes, seconds);
      } else if (hours > 0L) {
         return String.format("%dh%dm%ds", hours, minutes, seconds);
      } else if (minutes > 0L) {
         return String.format("%dm%ds", minutes, seconds);
      } else {
         return seconds > 0L ? String.format("%ds", seconds) : "---";
      }
   }

   public static boolean isEmpty(Component text) {
      if (text.getContents() != PlainTextContents.EMPTY) {
         if (!(text.getContents() instanceof LiteralContents var2)) {
            return false;
         }

         LiteralContents var10000 = var2;

         try {
            var6 = var10000.text();
         } catch (Throwable var5) {
            throw new MatchException(var5.toString(), var5);
         }

         String var4 = var6;
         String text1 = var4;
         if (!text1.isEmpty()) {
            return false;
         }
      }

      return text.getSiblings().isEmpty();
   }

   public static MutableComponent toGradient(Component base, GradientNode.GradientProvider posToColor) {
      return recursiveGradient(base, posToColor, 0, getGradientLength(base), text -> text.getStyle().getColor() == null, Style::withColor, Component::copy)
         .text();
   }

   public static MutableComponent toGradientShadow(Component base, float scale, float alpha, GradientNode.GradientProvider posToColor) {
      return recursiveGradient(
            base,
            posToColor,
            0,
            getGradientLength(base),
            text -> text.getStyle().getShadowColor() == null && text.getStyle().getColor() == null,
            (style, textColor) -> style.withShadowColor(DynamicShadowNode.modifiedColor(textColor.getValue(), scale, alpha)),
            text2 -> text2.getStyle().getShadowColor() != null ? text2.copy() : cloneTransformText(text2, text -> {
               TextColor color = text.getStyle().getColor();
               return text.setStyle(text.getStyle().withShadowColor(DynamicShadowNode.modifiedColor(Objects.requireNonNull(color).getValue(), scale, alpha)));
            }, text -> text == text2 || text.getStyle().getShadowColor() == null && text.getStyle().getColor() != null)
         )
         .text();
   }

   private static int getGradientLength(Component base) {
      int var10;
      if (base.getContents() instanceof LiteralContents text) {
         LiteralContents var10000 = text;

         try {
            var9 = var10000.text();
         } catch (Throwable var6) {
            throw new MatchException(var6.toString(), var6);
         }

         String var5 = var9;
         String textx = var5;
         var10 = textx.codePointCount(0, textx.length());
      } else {
         var10 = base.getContents() == PlainTextContents.EMPTY ? 0 : 1;
      }

      int length = var10;

      for (Component text : base.getSiblings()) {
         length += getGradientLength(text);
      }

      return length;
   }

   private static GeneralUtils.TextLengthPair recursiveGradient(
      Component base,
      GradientNode.GradientProvider posToColor,
      int pos,
      int totalLength,
      Predicate<Component> canContinue,
      BiFunction<Style, TextColor, Style> apply,
      Function<Component, MutableComponent> passthroughApply
   ) {
      if (!canContinue.test(base)) {
         return new GeneralUtils.TextLengthPair(passthroughApply.apply(base), pos + base.getString().length());
      }

      MutableComponent out = Component.empty().setStyle(base.getStyle());
      if (base.getContents() instanceof LiteralContents var8) {
         LiteralContents var10000 = var8;

         try {
            var21 = var10000.text();
         } catch (Throwable var15) {
            throw new MatchException(var15.toString(), var15);
         }

         String i = var21;
         String text = i;
         int l = text.length();

         for (int ix = 0; ix < l; ix++) {
            char character = text.charAt(ix);
            int value;
            if (Character.isHighSurrogate(character) && ix + 1 < l) {
               char next = text.charAt(++ix);
               if (Character.isLowSurrogate(next)) {
                  value = Character.toCodePoint(character, next);
               } else {
                  value = character;
               }
            } else {
               value = character;
            }

            out.append(Component.literal(Character.toString(value)).setStyle(apply.apply(Style.EMPTY, posToColor.getColorAt(pos++, totalLength))));
         }
      } else if (base.getContents() != PlainTextContents.EMPTY) {
         out.append(base.plainCopy().setStyle(apply.apply(Style.EMPTY, posToColor.getColorAt(pos++, totalLength))));
      }

      for (Component sibling : base.getSiblings()) {
         GeneralUtils.TextLengthPair pair = recursiveGradient(sibling, posToColor, pos, totalLength, canContinue, apply, passthroughApply);
         pos = pair.length;
         out.append(pair.text);
      }

      return new GeneralUtils.TextLengthPair(out, pos);
   }

   public static int rgbToInt(float r, float g, float b) {
      return ((int)(r * 255.0F) & 0xFF) << 16 | ((int)(g * 255.0F) & 0xFF) << 8 | (int)(b * 255.0F) & 0xFF;
   }

   public static Component deepTransform(Component input) {
      MutableComponent output = cloneText(input);
      removeHoverAndClick(output);
      return output;
   }

   public static Component removeHoverAndClick(Component input) {
      MutableComponent output = cloneText(input);
      removeHoverAndClick(output);
      return output;
   }

   private static void removeHoverAndClick(MutableComponent input) {
      if (input.getStyle() != null) {
         input.setStyle(input.getStyle().withHoverEvent(null).withClickEvent(null));
      }

      if (input.getContents() instanceof TranslatableContents text) {
         for (int i = 0; i < text.getArgs().length; i++) {
            if (text.getArgs()[i] instanceof MutableComponent argText) {
               removeHoverAndClick(argText);
            }
         }
      }

      for (Component sibling : input.getSiblings()) {
         removeHoverAndClick((MutableComponent)sibling);
      }
   }

   public static MutableComponent cloneText(Component input) {
      MutableComponent baseText;
      if (input.getContents() instanceof TranslatableContents translatable) {
         ArrayList<Object> obj = new ArrayList<>();

         for (Object arg : translatable.getArgs()) {
            if (arg instanceof Component argText) {
               obj.add(cloneText(argText));
            } else {
               obj.add(arg);
            }
         }

         baseText = Component.translatable(translatable.getKey(), obj.toArray());
      } else {
         baseText = input.plainCopy();
      }

      for (Component sibling : input.getSiblings()) {
         baseText.append(cloneText(sibling));
      }

      baseText.setStyle(input.getStyle());
      return baseText;
   }

   public static MutableComponent cloneTransformText(Component input, Function<MutableComponent, MutableComponent> transform) {
      return cloneTransformText(input, transform, text -> true);
   }

   public static MutableComponent cloneTransformText(Component input, Function<MutableComponent, MutableComponent> transform, Predicate<Component> canContinue) {
      if (!canContinue.test(input)) {
         return input.copy();
      }

      MutableComponent baseText;
      if (input.getContents() instanceof TranslatableContents translatable) {
         ArrayList<Object> obj = new ArrayList<>();

         for (Object arg : translatable.getArgs()) {
            if (arg instanceof Component argText) {
               obj.add(cloneTransformText(argText, transform));
            } else {
               obj.add(arg);
            }
         }

         baseText = Component.translatable(translatable.getKey(), obj.toArray());
      } else {
         baseText = input.plainCopy();
      }

      for (Component sibling : input.getSiblings()) {
         baseText.append(cloneTransformText(sibling, transform, canContinue));
      }

      baseText.setStyle(input.getStyle());
      return transform.apply(baseText);
   }

   public static Component getItemText(ItemStack stack, boolean rarity) {
      if (!stack.isEmpty()) {
         MutableComponent mutableText = Component.empty().append(stack.getHoverName());
         if (stack.has(DataComponents.CUSTOM_NAME)) {
            mutableText.withStyle(ChatFormatting.ITALIC);
         }

         if (rarity) {
            mutableText.withStyle(stack.getRarity().color());
         }

         mutableText.withStyle(style -> style.withHoverEvent(new ShowItem(ItemStackTemplate.fromNonEmptyStack(stack))));
         return mutableText;
      } else {
         return Component.empty().append(ItemStack.EMPTY.getHoverName());
      }
   }

   public static ParentNode convertToNodes(Component input) {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      // java.lang.RuntimeException: invalid constant type: Ljava/lang/Object; with value 
      //   at org.jetbrains.java.decompiler.modules.decompiler.exps.ConstExprent.toJava(ConstExprent.java:364)
      //   at org.jetbrains.java.decompiler.modules.decompiler.exps.SwitchExprent.toJava(SwitchExprent.java:152)
      //   at org.jetbrains.java.decompiler.modules.decompiler.exps.InvocationExprent.toJava(InvocationExprent.java:813)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.getCastedExprent(ExprProcessor.java:1054)
      //   at org.jetbrains.java.decompiler.modules.decompiler.exps.InvocationExprent.appendParamList(InvocationExprent.java:1151)
      //   at org.jetbrains.java.decompiler.modules.decompiler.exps.InvocationExprent.toJava(InvocationExprent.java:921)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.listToJava(ExprProcessor.java:925)
      //   at org.jetbrains.java.decompiler.modules.decompiler.stats.BasicBlockStatement.toJava(BasicBlockStatement.java:87)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.jmpWrapper(ExprProcessor.java:860)
      //   at org.jetbrains.java.decompiler.modules.decompiler.stats.SequenceStatement.toJava(SequenceStatement.java:107)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.jmpWrapper(ExprProcessor.java:860)
      //   at org.jetbrains.java.decompiler.modules.decompiler.stats.IfStatement.toJava(IfStatement.java:238)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.jmpWrapper(ExprProcessor.java:860)
      //   at org.jetbrains.java.decompiler.modules.decompiler.stats.IfStatement.toJava(IfStatement.java:251)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.jmpWrapper(ExprProcessor.java:860)
      //   at org.jetbrains.java.decompiler.modules.decompiler.stats.IfStatement.toJava(IfStatement.java:251)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.jmpWrapper(ExprProcessor.java:860)
      //   at org.jetbrains.java.decompiler.modules.decompiler.stats.IfStatement.toJava(IfStatement.java:251)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.jmpWrapper(ExprProcessor.java:860)
      //   at org.jetbrains.java.decompiler.modules.decompiler.stats.IfStatement.toJava(IfStatement.java:251)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.jmpWrapper(ExprProcessor.java:860)
      //   at org.jetbrains.java.decompiler.modules.decompiler.stats.IfStatement.toJava(IfStatement.java:251)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.jmpWrapper(ExprProcessor.java:860)
      //   at org.jetbrains.java.decompiler.modules.decompiler.stats.SequenceStatement.toJava(SequenceStatement.java:107)
      //   at org.jetbrains.java.decompiler.modules.decompiler.stats.RootStatement.toJava(RootStatement.java:36)
      //   at org.jetbrains.java.decompiler.main.ClassWriter.writeMethod(ClassWriter.java:1351)
      //
      // Bytecode:
      // 000: new java/util/ArrayList
      // 003: dup
      // 004: invokespecial java/util/ArrayList.<init> ()V
      // 007: astore 1
      // 008: aload 0
      // 009: invokeinterface net/minecraft/network/chat/Component.getContents ()Lnet/minecraft/network/chat/ComponentContents; 1
      // 00e: astore 16
      // 010: aload 16
      // 012: instanceof net/minecraft/network/chat/contents/PlainTextContents$LiteralContents
      // 015: ifeq 037
      // 018: aload 16
      // 01a: checkcast net/minecraft/network/chat/contents/PlainTextContents$LiteralContents
      // 01d: astore 2
      // 01e: aload 2
      // 01f: invokevirtual net/minecraft/network/chat/contents/PlainTextContents$LiteralContents.text ()Ljava/lang/String;
      // 022: astore 17
      // 024: aload 17
      // 026: astore 3
      // 027: aload 1
      // 028: new eu/pb4/placeholders/api/node/LiteralNode
      // 02b: dup
      // 02c: aload 3
      // 02d: invokespecial eu/pb4/placeholders/api/node/LiteralNode.<init> (Ljava/lang/String;)V
      // 030: invokevirtual java/util/ArrayList.add (Ljava/lang/Object;)Z
      // 033: pop
      // 034: goto 2d1
      // 037: aload 0
      // 038: invokeinterface net/minecraft/network/chat/Component.getContents ()Lnet/minecraft/network/chat/ComponentContents; 1
      // 03d: astore 16
      // 03f: aload 16
      // 041: instanceof net/minecraft/network/chat/contents/TranslatableContents
      // 044: ifeq 0da
      // 047: aload 16
      // 049: checkcast net/minecraft/network/chat/contents/TranslatableContents
      // 04c: astore 4
      // 04e: new java/util/ArrayList
      // 051: dup
      // 052: invokespecial java/util/ArrayList.<init> ()V
      // 055: astore 16
      // 057: aload 4
      // 059: invokevirtual net/minecraft/network/chat/contents/TranslatableContents.getArgs ()[Ljava/lang/Object;
      // 05c: astore 17
      // 05e: aload 17
      // 060: arraylength
      // 061: istore 18
      // 063: bipush 0
      // 064: istore 19
      // 066: iload 19
      // 068: iload 18
      // 06a: if_icmpge 0c0
      // 06d: aload 17
      // 06f: iload 19
      // 071: aaload
      // 072: astore 20
      // 074: aload 20
      // 076: instanceof net/minecraft/network/chat/Component
      // 079: ifeq 091
      // 07c: aload 20
      // 07e: checkcast net/minecraft/network/chat/Component
      // 081: astore 21
      // 083: aload 16
      // 085: aload 21
      // 087: invokestatic eu/pb4/placeholders/impl/GeneralUtils.convertToNodes (Lnet/minecraft/network/chat/Component;)Leu/pb4/placeholders/api/node/parent/ParentNode;
      // 08a: invokevirtual java/util/ArrayList.add (Ljava/lang/Object;)Z
      // 08d: pop
      // 08e: goto 0ba
      // 091: aload 20
      // 093: instanceof java/lang/String
      // 096: ifeq 0b2
      // 099: aload 20
      // 09b: checkcast java/lang/String
      // 09e: astore 22
      // 0a0: aload 16
      // 0a2: new eu/pb4/placeholders/api/node/LiteralNode
      // 0a5: dup
      // 0a6: aload 22
      // 0a8: invokespecial eu/pb4/placeholders/api/node/LiteralNode.<init> (Ljava/lang/String;)V
      // 0ab: invokevirtual java/util/ArrayList.add (Ljava/lang/Object;)Z
      // 0ae: pop
      // 0af: goto 0ba
      // 0b2: aload 16
      // 0b4: aload 20
      // 0b6: invokevirtual java/util/ArrayList.add (Ljava/lang/Object;)Z
      // 0b9: pop
      // 0ba: iinc 19 1
      // 0bd: goto 066
      // 0c0: aload 1
      // 0c1: aload 4
      // 0c3: invokevirtual net/minecraft/network/chat/contents/TranslatableContents.getKey ()Ljava/lang/String;
      // 0c6: aload 4
      // 0c8: invokevirtual net/minecraft/network/chat/contents/TranslatableContents.getFallback ()Ljava/lang/String;
      // 0cb: aload 16
      // 0cd: invokevirtual java/util/ArrayList.toArray ()[Ljava/lang/Object;
      // 0d0: invokestatic eu/pb4/placeholders/api/node/TranslatedNode.ofFallback (Ljava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)Leu/pb4/placeholders/api/node/TranslatedNode;
      // 0d3: invokevirtual java/util/ArrayList.add (Ljava/lang/Object;)Z
      // 0d6: pop
      // 0d7: goto 2d1
      // 0da: aload 0
      // 0db: invokeinterface net/minecraft/network/chat/Component.getContents ()Lnet/minecraft/network/chat/ComponentContents; 1
      // 0e0: astore 16
      // 0e2: aload 16
      // 0e4: instanceof net/minecraft/network/chat/contents/ScoreContents
      // 0e7: ifeq 11a
      // 0ea: aload 16
      // 0ec: checkcast net/minecraft/network/chat/contents/ScoreContents
      // 0ef: astore 5
      // 0f1: aload 5
      // 0f3: invokevirtual net/minecraft/network/chat/contents/ScoreContents.name ()Lcom/mojang/datafixers/util/Either;
      // 0f6: astore 17
      // 0f8: aload 17
      // 0fa: astore 6
      // 0fc: aload 5
      // 0fe: invokevirtual net/minecraft/network/chat/contents/ScoreContents.objective ()Ljava/lang/String;
      // 101: astore 17
      // 103: aload 17
      // 105: astore 7
      // 107: aload 1
      // 108: new eu/pb4/placeholders/api/node/ScoreNode
      // 10b: dup
      // 10c: aload 6
      // 10e: aload 7
      // 110: invokespecial eu/pb4/placeholders/api/node/ScoreNode.<init> (Lcom/mojang/datafixers/util/Either;Ljava/lang/String;)V
      // 113: invokevirtual java/util/ArrayList.add (Ljava/lang/Object;)Z
      // 116: pop
      // 117: goto 2d1
      // 11a: aload 0
      // 11b: invokeinterface net/minecraft/network/chat/Component.getContents ()Lnet/minecraft/network/chat/ComponentContents; 1
      // 120: astore 16
      // 122: aload 16
      // 124: instanceof net/minecraft/network/chat/contents/KeybindContents
      // 127: ifeq 145
      // 12a: aload 16
      // 12c: checkcast net/minecraft/network/chat/contents/KeybindContents
      // 12f: astore 8
      // 131: aload 1
      // 132: new eu/pb4/placeholders/api/node/KeybindNode
      // 135: dup
      // 136: aload 8
      // 138: invokevirtual net/minecraft/network/chat/contents/KeybindContents.getName ()Ljava/lang/String;
      // 13b: invokespecial eu/pb4/placeholders/api/node/KeybindNode.<init> (Ljava/lang/String;)V
      // 13e: invokevirtual java/util/ArrayList.add (Ljava/lang/Object;)Z
      // 141: pop
      // 142: goto 2d1
      // 145: aload 0
      // 146: invokeinterface net/minecraft/network/chat/Component.getContents ()Lnet/minecraft/network/chat/ComponentContents; 1
      // 14b: astore 16
      // 14d: aload 16
      // 14f: instanceof net/minecraft/network/chat/contents/SelectorContents
      // 152: ifeq 193
      // 155: aload 16
      // 157: checkcast net/minecraft/network/chat/contents/SelectorContents
      // 15a: astore 9
      // 15c: aload 9
      // 15e: invokevirtual net/minecraft/network/chat/contents/SelectorContents.selector ()Lnet/minecraft/util/CompilableString;
      // 161: astore 17
      // 163: aload 17
      // 165: astore 10
      // 167: aload 9
      // 169: invokevirtual net/minecraft/network/chat/contents/SelectorContents.separator ()Ljava/util/Optional;
      // 16c: astore 17
      // 16e: aload 17
      // 170: astore 11
      // 172: aload 1
      // 173: new eu/pb4/placeholders/api/node/SelectorNode
      // 176: dup
      // 177: aload 10
      // 179: invokevirtual net/minecraft/util/CompilableString.source ()Ljava/lang/String;
      // 17c: invokestatic eu/pb4/placeholders/api/node/TextNode.of (Ljava/lang/String;)Leu/pb4/placeholders/api/node/TextNode;
      // 17f: aload 11
      // 181: invokedynamic apply ()Ljava/util/function/Function; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;)Ljava/lang/Object;, eu/pb4/placeholders/impl/GeneralUtils.convertToNodes (Lnet/minecraft/network/chat/Component;)Leu/pb4/placeholders/api/node/parent/ParentNode;, (Lnet/minecraft/network/chat/Component;)Leu/pb4/placeholders/api/node/TextNode; ]
      // 186: invokevirtual java/util/Optional.map (Ljava/util/function/Function;)Ljava/util/Optional;
      // 189: invokespecial eu/pb4/placeholders/api/node/SelectorNode.<init> (Leu/pb4/placeholders/api/node/TextNode;Ljava/util/Optional;)V
      // 18c: invokevirtual java/util/ArrayList.add (Ljava/lang/Object;)Z
      // 18f: pop
      // 190: goto 2d1
      // 193: aload 0
      // 194: invokeinterface net/minecraft/network/chat/Component.getContents ()Lnet/minecraft/network/chat/ComponentContents; 1
      // 199: astore 16
      // 19b: aload 16
      // 19d: instanceof net/minecraft/network/chat/contents/NbtContents
      // 1a0: ifeq 28c
      // 1a3: aload 16
      // 1a5: checkcast net/minecraft/network/chat/contents/NbtContents
      // 1a8: astore 12
      // 1aa: aload 1
      // 1ab: new eu/pb4/placeholders/api/node/NbtNode
      // 1ae: dup
      // 1af: aload 12
      // 1b1: invokevirtual net/minecraft/network/chat/contents/NbtContents.dataSource ()Lnet/minecraft/network/chat/contents/data/DataSource;
      // 1b4: dup
      // 1b5: invokestatic java/util/Objects.requireNonNull (Ljava/lang/Object;)Ljava/lang/Object;
      // 1b8: pop
      // 1b9: astore 16
      // 1bb: bipush 0
      // 1bc: istore 17
      // 1be: aload 16
      // 1c0: iload 17
      // 1c2: invokedynamic typeSwitch (Lnet/minecraft/network/chat/contents/data/DataSource;I)I bsm=java/lang/runtime/SwitchBootstraps.typeSwitch (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite; args=[ net/minecraft/network/chat/contents/data/BlockDataSource, net/minecraft/network/chat/contents/data/EntityDataSource, net/minecraft/network/chat/contents/data/StorageDataSource ]
      // 1c7: tableswitch 43 0 2 25 31 37
      // 1e0: ldc_w "block"
      // 1e3: goto 1f5
      // 1e6: ldc_w "entity"
      // 1e9: goto 1f5
      // 1ec: ldc_w "storage"
      // 1ef: goto 1f5
      // 1f2: ldc_w ""
      // 1f5: aload 12
      // 1f7: invokevirtual net/minecraft/network/chat/contents/NbtContents.nbtPath ()Lnet/minecraft/util/CompilableString;
      // 1fa: invokevirtual net/minecraft/util/CompilableString.source ()Ljava/lang/String;
      // 1fd: aload 12
      // 1ff: invokevirtual net/minecraft/network/chat/contents/NbtContents.dataSource ()Lnet/minecraft/network/chat/contents/data/DataSource;
      // 202: dup
      // 203: invokestatic java/util/Objects.requireNonNull (Ljava/lang/Object;)Ljava/lang/Object;
      // 206: pop
      // 207: astore 16
      // 209: bipush 0
      // 20a: istore 17
      // 20c: aload 16
      // 20e: iload 17
      // 210: invokedynamic typeSwitch (Lnet/minecraft/network/chat/contents/data/DataSource;I)I bsm=java/lang/runtime/SwitchBootstraps.typeSwitch (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite; args=[ net/minecraft/network/chat/contents/data/BlockDataSource, net/minecraft/network/chat/contents/data/EntityDataSource, net/minecraft/network/chat/contents/data/StorageDataSource ]
      // 215: tableswitch 78 0 2 27 45 63
      // 230: aload 16
      // 232: checkcast net/minecraft/network/chat/contents/data/BlockDataSource
      // 235: astore 18
      // 237: aload 18
      // 239: invokevirtual net/minecraft/network/chat/contents/data/BlockDataSource.coordinates ()Lnet/minecraft/util/CompilableString;
      // 23c: invokevirtual net/minecraft/util/CompilableString.source ()Ljava/lang/String;
      // 23f: goto 266
      // 242: aload 16
      // 244: checkcast net/minecraft/network/chat/contents/data/EntityDataSource
      // 247: astore 19
      // 249: aload 19
      // 24b: invokevirtual net/minecraft/network/chat/contents/data/EntityDataSource.selector ()Lnet/minecraft/util/CompilableString;
      // 24e: invokevirtual net/minecraft/util/CompilableString.source ()Ljava/lang/String;
      // 251: goto 266
      // 254: aload 16
      // 256: checkcast net/minecraft/network/chat/contents/data/StorageDataSource
      // 259: astore 20
      // 25b: aload 20
      // 25d: invokevirtual net/minecraft/network/chat/contents/data/StorageDataSource.id ()Lnet/minecraft/resources/Identifier;
      // 260: goto 266
      // 263: ldc_w ""
      // 266: invokeinterface java/lang/Comparable.toString ()Ljava/lang/String; 1
      // 26b: aload 12
      // 26d: invokevirtual net/minecraft/network/chat/contents/NbtContents.interpreting ()Z
      // 270: aload 12
      // 272: invokevirtual net/minecraft/network/chat/contents/NbtContents.plain ()Z
      // 275: aload 12
      // 277: invokevirtual net/minecraft/network/chat/contents/NbtContents.separator ()Ljava/util/Optional;
      // 27a: invokedynamic apply ()Ljava/util/function/Function; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;)Ljava/lang/Object;, eu/pb4/placeholders/impl/GeneralUtils.convertToNodes (Lnet/minecraft/network/chat/Component;)Leu/pb4/placeholders/api/node/parent/ParentNode;, (Lnet/minecraft/network/chat/Component;)Leu/pb4/placeholders/api/node/TextNode; ]
      // 27f: invokevirtual java/util/Optional.map (Ljava/util/function/Function;)Ljava/util/Optional;
      // 282: invokespecial eu/pb4/placeholders/api/node/NbtNode.<init> (Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ZZLjava/util/Optional;)V
      // 285: invokevirtual java/util/ArrayList.add (Ljava/lang/Object;)Z
      // 288: pop
      // 289: goto 2d1
      // 28c: aload 0
      // 28d: invokeinterface net/minecraft/network/chat/Component.getContents ()Lnet/minecraft/network/chat/ComponentContents; 1
      // 292: astore 16
      // 294: aload 16
      // 296: instanceof net/minecraft/network/chat/contents/ObjectContents
      // 299: ifeq 2d1
      // 29c: aload 16
      // 29e: checkcast net/minecraft/network/chat/contents/ObjectContents
      // 2a1: astore 13
      // 2a3: aload 13
      // 2a5: invokevirtual net/minecraft/network/chat/contents/ObjectContents.contents ()Lnet/minecraft/network/chat/contents/objects/ObjectInfo;
      // 2a8: astore 17
      // 2aa: aload 17
      // 2ac: astore 14
      // 2ae: aload 13
      // 2b0: invokevirtual net/minecraft/network/chat/contents/ObjectContents.fallback ()Ljava/util/Optional;
      // 2b3: astore 17
      // 2b5: aload 17
      // 2b7: astore 15
      // 2b9: aload 1
      // 2ba: new eu/pb4/placeholders/api/node/ObjectNode
      // 2bd: dup
      // 2be: aload 14
      // 2c0: aload 15
      // 2c2: invokedynamic apply ()Ljava/util/function/Function; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;)Ljava/lang/Object;, eu/pb4/placeholders/impl/GeneralUtils.convertToNodes (Lnet/minecraft/network/chat/Component;)Leu/pb4/placeholders/api/node/parent/ParentNode;, (Lnet/minecraft/network/chat/Component;)Leu/pb4/placeholders/api/node/TextNode; ]
      // 2c7: invokevirtual java/util/Optional.map (Ljava/util/function/Function;)Ljava/util/Optional;
      // 2ca: invokespecial eu/pb4/placeholders/api/node/ObjectNode.<init> (Lnet/minecraft/network/chat/contents/objects/ObjectInfo;Ljava/util/Optional;)V
      // 2cd: invokevirtual java/util/ArrayList.add (Ljava/lang/Object;)Z
      // 2d0: pop
      // 2d1: aload 0
      // 2d2: invokeinterface net/minecraft/network/chat/Component.getSiblings ()Ljava/util/List; 1
      // 2d7: invokeinterface java/util/List.iterator ()Ljava/util/Iterator; 1
      // 2dc: astore 2
      // 2dd: aload 2
      // 2de: invokeinterface java/util/Iterator.hasNext ()Z 1
      // 2e3: ifeq 2fc
      // 2e6: aload 2
      // 2e7: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
      // 2ec: checkcast net/minecraft/network/chat/Component
      // 2ef: astore 3
      // 2f0: aload 1
      // 2f1: aload 3
      // 2f2: invokestatic eu/pb4/placeholders/impl/GeneralUtils.convertToNodes (Lnet/minecraft/network/chat/Component;)Leu/pb4/placeholders/api/node/parent/ParentNode;
      // 2f5: invokevirtual java/util/ArrayList.add (Ljava/lang/Object;)Z
      // 2f8: pop
      // 2f9: goto 2dd
      // 2fc: aload 0
      // 2fd: invokeinterface net/minecraft/network/chat/Component.getStyle ()Lnet/minecraft/network/chat/Style; 1
      // 302: getstatic net/minecraft/network/chat/Style.EMPTY Lnet/minecraft/network/chat/Style;
      // 305: if_acmpne 311
      // 308: new eu/pb4/placeholders/api/node/parent/ParentNode
      // 30b: dup
      // 30c: aload 1
      // 30d: invokespecial eu/pb4/placeholders/api/node/parent/ParentNode.<init> (Ljava/util/Collection;)V
      // 310: areturn
      // 311: aload 0
      // 312: invokeinterface net/minecraft/network/chat/Component.getStyle ()Lnet/minecraft/network/chat/Style; 1
      // 317: astore 2
      // 318: aload 2
      // 319: invokevirtual net/minecraft/network/chat/Style.getHoverEvent ()Lnet/minecraft/network/chat/HoverEvent;
      // 31c: ifnull 326
      // 31f: aload 2
      // 320: invokestatic eu/pb4/placeholders/impl/GeneralUtils.getHoverValue (Lnet/minecraft/network/chat/Style;)Leu/pb4/placeholders/api/node/parent/StyledNode$HoverData;
      // 323: goto 327
      // 326: aconst_null
      // 327: astore 3
      // 328: aload 2
      // 329: invokevirtual net/minecraft/network/chat/Style.getClickEvent ()Lnet/minecraft/network/chat/ClickEvent;
      // 32c: ifnull 336
      // 32f: aload 2
      // 330: invokestatic eu/pb4/placeholders/impl/GeneralUtils.getClickValue (Lnet/minecraft/network/chat/Style;)Leu/pb4/placeholders/api/node/TextNode;
      // 333: goto 337
      // 336: aconst_null
      // 337: astore 4
      // 339: aload 2
      // 33a: invokevirtual net/minecraft/network/chat/Style.getInsertion ()Ljava/lang/String;
      // 33d: ifnull 34e
      // 340: new eu/pb4/placeholders/api/node/LiteralNode
      // 343: dup
      // 344: aload 2
      // 345: invokevirtual net/minecraft/network/chat/Style.getInsertion ()Ljava/lang/String;
      // 348: invokespecial eu/pb4/placeholders/api/node/LiteralNode.<init> (Ljava/lang/String;)V
      // 34b: goto 34f
      // 34e: aconst_null
      // 34f: astore 5
      // 351: new eu/pb4/placeholders/api/node/parent/StyledNode
      // 354: dup
      // 355: aload 1
      // 356: bipush 0
      // 357: anewarray 368
      // 35a: invokevirtual java/util/ArrayList.toArray ([Ljava/lang/Object;)[Ljava/lang/Object;
      // 35d: checkcast [Leu/pb4/placeholders/api/node/TextNode;
      // 360: aload 2
      // 361: aload 3
      // 362: aload 4
      // 364: aload 5
      // 366: invokespecial eu/pb4/placeholders/api/node/parent/StyledNode.<init> ([Leu/pb4/placeholders/api/node/TextNode;Lnet/minecraft/network/chat/Style;Leu/pb4/placeholders/api/node/parent/StyledNode$HoverData;Leu/pb4/placeholders/api/node/TextNode;Leu/pb4/placeholders/api/node/TextNode;)V
      // 369: areturn
      // 36a: astore 2
      // 36b: new java/lang/MatchException
      // 36e: dup
      // 36f: aload 2
      // 370: invokevirtual java/lang/Throwable.toString ()Ljava/lang/String;
      // 373: aload 2
      // 374: invokespecial java/lang/MatchException.<init> (Ljava/lang/String;Ljava/lang/Throwable;)V
      // 377: athrow
      // try (14 -> 15): 353 java/lang/Throwable
      // try (107 -> 108): 353 java/lang/Throwable
      // try (112 -> 113): 353 java/lang/Throwable
      // try (153 -> 154): 353 java/lang/Throwable
      // try (158 -> 159): 353 java/lang/Throwable
      // try (265 -> 266): 353 java/lang/Throwable
      // try (270 -> 271): 353 java/lang/Throwable
   }

   private static StyledNode.HoverData<?> getHoverValue(Style style) {
      if (style.getHoverEvent() != null) {
         if (style.getHoverEvent() instanceof ShowText var1) {
            ShowText var14 = var1;

            try {
               var15 = var14.value();
            } catch (Throwable var8) {
               throw new MatchException(var8.toString(), var8);
            }

            Component var12 = var15;
            Component value = var12;
            return new StyledNode.HoverData<>(HoverNode.Action.TEXT_NODE, convertToNodes(value));
         }

         if (style.getHoverEvent() instanceof ShowEntity var3) {
            ShowEntity var10000 = var3;

            try {
               var13 = var10000.entity();
            } catch (Throwable var9) {
               throw new MatchException(var9.toString(), var9);
            }

            EntityTooltipInfo var7 = var13;
            EntityTooltipInfo entity = var7;
            return new StyledNode.HoverData<>(
               HoverNode.Action.ENTITY_NODE,
               new HoverNode.EntityNodeContent(entity.type, entity.uuid, entity.name.map(GeneralUtils::convertToNodes).orElse(null))
            );
         }

         if (style.getHoverEvent() instanceof ShowItem showItem) {
            return new StyledNode.HoverData<>(HoverNode.Action.VANILLA_ITEM_STACK, showItem);
         }
      }

      return null;
   }

   private static @Nullable TextNode getClickValue(Style style) {
      if (style.getClickEvent() != null) {
         return switch (style.getClickEvent()) {
            case ChangePage event -> TextNode.of(String.valueOf(event.page()));
            case CopyToClipboard event -> TextNode.of(event.value());
            case OpenFile openFile -> TextNode.of(openFile.file().getPath());
            case OpenUrl openUrl -> TextNode.of(openUrl.uri().toString());
            case RunCommand runCommand -> TextNode.of(runCommand.command());
            case SuggestCommand suggestCommand -> TextNode.of(suggestCommand.command());
            default -> null;
         };
      } else {
         return null;
      }
   }

   public static TextNode removeColors(TextNode node) {
      if (!(node instanceof ParentTextNode parentNode)) {
         return node;
      } else {
         ArrayList<TextNode> list = new ArrayList<>();

         for (TextNode child : parentNode.getChildren()) {
            list.add(removeColors(child));
         }

         if (node instanceof ColorNode || node instanceof FormattingNode) {
            return new ParentNode(list.toArray(new TextNode[0]));
         } else {
            return node instanceof StyledNode styledNode
               ? new StyledNode(
                  list.toArray(new TextNode[0]),
                  styledNode.rawStyle().withColor((TextColor)null),
                  styledNode.hover(),
                  styledNode.clickValue(),
                  styledNode.insertion()
               )
               : parentNode.copyWith(list.toArray(new TextNode[0]));
         }
      }
   }

   public static MutableComponent objectComponent(ObjectInfo objectInfo, Optional<Component> fallback) {
      return fallback.isEmpty() ? Component.object(objectInfo) : Component.object(objectInfo, fallback.orElseThrow());
   }

   public record MutableTransformer(Function<Style, Style> textMutableTextFunction) implements Function<MutableComponent, Component> {
      public static final GeneralUtils.MutableTransformer CLEAR = new GeneralUtils.MutableTransformer(x -> Style.EMPTY);

      public Component apply(MutableComponent text) {
         return GeneralUtils.cloneTransformText(text, this::transformStyle);
      }

      private MutableComponent transformStyle(MutableComponent mutableText) {
         return mutableText.setStyle(this.textMutableTextFunction.apply(mutableText.getStyle()));
      }
   }

   public record Pair<L, R>(L left, R right) {
   }

   public record TextLengthPair(MutableComponent text, int length) {
      public static final GeneralUtils.TextLengthPair EMPTY = new GeneralUtils.TextLengthPair(null, 0);
   }
}
