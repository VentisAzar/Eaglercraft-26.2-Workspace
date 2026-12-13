package eu.pb4.placeholders.impl.textparser;

import com.google.common.collect.ImmutableMultimap;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DataResult.Error;
import eu.pb4.placeholders.api.arguments.SimpleArguments;
import eu.pb4.placeholders.api.arguments.StringArgs;
import eu.pb4.placeholders.api.node.DynamicPlayerHeadNode;
import eu.pb4.placeholders.api.node.KeybindNode;
import eu.pb4.placeholders.api.node.NbtNode;
import eu.pb4.placeholders.api.node.ObjectNode;
import eu.pb4.placeholders.api.node.ScoreNode;
import eu.pb4.placeholders.api.node.SelectorNode;
import eu.pb4.placeholders.api.node.TextNode;
import eu.pb4.placeholders.api.node.TranslatedNode;
import eu.pb4.placeholders.api.node.parent.BoldNode;
import eu.pb4.placeholders.api.node.parent.ClickActionNode;
import eu.pb4.placeholders.api.node.parent.DynamicColorNode;
import eu.pb4.placeholders.api.node.parent.DynamicShadowNode;
import eu.pb4.placeholders.api.node.parent.FontNode;
import eu.pb4.placeholders.api.node.parent.GradientNode;
import eu.pb4.placeholders.api.node.parent.HoverNode;
import eu.pb4.placeholders.api.node.parent.InsertNode;
import eu.pb4.placeholders.api.node.parent.ItalicNode;
import eu.pb4.placeholders.api.node.parent.ObfuscatedNode;
import eu.pb4.placeholders.api.node.parent.ParentNode;
import eu.pb4.placeholders.api.node.parent.ShadowNode;
import eu.pb4.placeholders.api.node.parent.StrikethroughNode;
import eu.pb4.placeholders.api.node.parent.StyledNode;
import eu.pb4.placeholders.api.node.parent.TransformNode;
import eu.pb4.placeholders.api.node.parent.UnderlinedNode;
import eu.pb4.placeholders.api.parsers.tag.NodeCreator;
import eu.pb4.placeholders.api.parsers.tag.SimpleTags;
import eu.pb4.placeholders.api.parsers.tag.TagRegistry;
import eu.pb4.placeholders.api.parsers.tag.TextTag;
import eu.pb4.placeholders.impl.GeneralUtils;
import eu.pb4.placeholders.impl.StringArgOps;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.chat.ClickEvent.Action;
import net.minecraft.network.chat.Style.Serializer;
import net.minecraft.network.chat.contents.objects.AtlasSprite;
import net.minecraft.network.chat.contents.objects.PlayerSprite;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.component.ResolvableProfile;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public final class BuiltinTags {
   public static final TextColor DEFAULT_COLOR = TextColor.fromLegacyFormat(ChatFormatting.WHITE);
   public static final Map<String, TextColor> COLOR_ALIASES = new HashMap<>();

   public static void register() {
      Identifier EMPTY_ID = Identifier.fromNamespaceAndPath("", "");
      Function<String, TextColor> extenderColorResolver = DynamicColorNode.extendedTextColorParse(COLOR_ALIASES::get);
      Map<ChatFormatting, List<String>> aliases = new HashMap<>();
      aliases.put(ChatFormatting.GOLD, List.of("orange"));
      aliases.put(ChatFormatting.GRAY, List.of("grey", "light_gray", "light_grey"));
      aliases.put(ChatFormatting.LIGHT_PURPLE, List.of("pink"));
      aliases.put(ChatFormatting.DARK_PURPLE, List.of("purple"));
      aliases.put(ChatFormatting.DARK_GRAY, List.of("dark_grey"));

      for (ChatFormatting formatting : ChatFormatting.values()) {
         TextColor color = TextColor.fromLegacyFormat(formatting);
         if (color != null) {
            List<String> alias = aliases.getOrDefault(formatting, List.of());

            for (String x : alias) {
               COLOR_ALIASES.put(x, color);
            }

            TagRegistry.registerDefault(SimpleTags.color(formatting.name().toLowerCase(Locale.ROOT), alias, formatting));
         }
      }

      TagRegistry.registerDefault(TextTag.enclosing("bold", List.of("b"), "formatting", true, NodeCreator.bool(BoldNode::new)));
      TagRegistry.registerDefault(TextTag.enclosing("underline", List.of("underlined", "u"), "formatting", true, NodeCreator.bool(UnderlinedNode::new)));
      TagRegistry.registerDefault(TextTag.enclosing("strikethrough", List.of("st"), "formatting", true, NodeCreator.bool(StrikethroughNode::new)));
      TagRegistry.registerDefault(TextTag.enclosing("obfuscated", List.of("obf", "matrix"), "formatting", true, NodeCreator.bool(ObfuscatedNode::new)));
      TagRegistry.registerDefault(TextTag.enclosing("italic", List.of("i", "em"), "formatting", true, NodeCreator.bool(ItalicNode::new)));
      TagRegistry.registerDefault(
         TextTag.enclosing(
            "color",
            List.of("colour", "c"),
            "color",
            true,
            (nodes, data, parser) -> new DynamicColorNode(nodes, parser.parseNode(data.get("value", 0, "white")), extenderColorResolver)
         )
      );
      TagRegistry.registerDefault(TextTag.enclosing("shadow", List.of("shadow_color"), "color", false, (nodes, data, parser) -> {
         try {
            if (data.contains("scale") && data.size() == 1) {
               return new DynamicShadowNode(nodes, Float.parseFloat(data.get("scale", "0")), 1.0F);
            }

            String colorx = data.get("value", 0);
            if (colorx == null) {
               return new DynamicShadowNode(nodes);
            }

            int value;
            if (colorx.startsWith("#")) {
               value = Integer.parseUnsignedInt(colorx.substring(1), 16);
               if (colorx.length() == 7) {
                  value = value & 16777215 | 0xFF000000;
               }
            } else {
               value = extenderColorResolver.apply(colorx).getValue() | 0xFF000000;
            }

            return new ShadowNode(nodes, value);
         } catch (Throwable e) {
            return new ParentNode(nodes);
         }
      }));
      TagRegistry.registerDefault(TextTag.enclosing("font", "other_formatting", false, (nodes, data, parser) -> {
         String val = data.get("value");
         if (val == null) {
            if (data.size() > 1) {
               val = data.getNext("key", "minecraft") + ":" + data.getNext("path", "");
            } else {
               val = data.getNext("val");
               if (val == null) {
                  val = data.input().strip();
               }
            }
         }

         Identifier id = Identifier.tryParse(val);
         return new FontNode(nodes, id != null ? id : EMPTY_ID);
      }));
      Identifier emptyId = Identifier.parse("");
      TagRegistry.registerDefault(TextTag.self("atlas", "special", false, (nodes, data, parser) -> {
         Identifier atlas = Objects.requireNonNullElse(Identifier.tryParse(data.getNext("atlas", "")), emptyId);
         Identifier texture = Objects.requireNonNullElse(Identifier.tryParse(data.getNext("texture", "")), emptyId);
         Optional<TextNode> fallback = Optional.ofNullable(data.get("fallback")).map(parser::parseNode);
         return new ObjectNode(new AtlasSprite(atlas, texture), fallback);
      }));
      Identifier emptyIdx = Identifier.parse("");
      TagRegistry.registerDefault(
         TextTag.self(
            "player",
            "special",
            false,
            (nodes, data, parser) -> {
               Optional<TextNode> fallback = Optional.ofNullable(data.get("fallback")).map(parser::parseNode);
               boolean hat = SimpleArguments.bool(data.get("hat"), true);
               String texture = data.get("texture");
               if (texture != null) {
                  PropertyMap map = new PropertyMap(ImmutableMultimap.of("textures", new Property("textures", texture, null)));
                  return new ObjectNode(new PlayerSprite(ResolvableProfile.createResolved(new GameProfile(Util.NIL_UUID, "", map)), hat), fallback);
               }

               String next = data.getNext("name", "");
               String maybeUuid = data.get("uuid");
               if (maybeUuid != null) {
                  return new DynamicPlayerHeadNode(parser.parseNode(maybeUuid), hat, DynamicPlayerHeadNode.Type.UUID, fallback);
               }

               UUID uuid = null;
               if (maybeUuid == null) {
                  try {
                     uuid = UUID.fromString(next);
                  } catch (Throwable var11x) {
                  }
               } else {
                  try {
                     uuid = UUID.fromString(maybeUuid);
                  } catch (Throwable var10x) {
                  }
               }

               if (uuid != null) {
                  try {
                     return new ObjectNode(new PlayerSprite(ResolvableProfile.createUnresolved(uuid), hat), fallback);
                  } catch (Throwable var12x) {
                  }
               }

               return next != null
                  ? new DynamicPlayerHeadNode(parser.parseNode(next), hat, DynamicPlayerHeadNode.Type.EITHER, fallback)
                  : new ObjectNode(new PlayerSprite(ResolvableProfile.createUnresolved(""), hat), fallback);
            }
         )
      );
      TagRegistry.registerDefault(TextTag.self("lang", List.of("translate"), "special", false, (nodes, data, parser) -> {
         if (data.isEmpty()) {
            return TextNode.empty();
         }

         String key = data.getNext("key");
         String fallback = data.get("fallback");
         List<TextNode> textList = new ArrayList<>();
         int i = 0;

         while (true) {
            String part = data.getNext(i++ + "");
            if (part == null) {
               return TranslatedNode.ofFallback(key, fallback, textList.toArray(TextNode[]::new));
            }

            textList.add(parser.parseNode(part));
         }
      }));
      TagRegistry.registerDefault(
         TextTag.self("lang_fallback", List.of("translatef", "langf", "translate_fallback"), "special", false, (nodes, data, parser) -> {
            if (data.isEmpty()) {
               return TextNode.empty();
            }

            String key = data.getNext("key");
            String fallback = data.getNext("fallback");
            List<TextNode> textList = new ArrayList<>();
            int i = 0;

            while (true) {
               String part = data.getNext(i++ + "");
               if (part == null) {
                  return TranslatedNode.ofFallback(key, fallback, textList.toArray(TextNode[]::new));
               }

               textList.add(parser.parseNode(part));
            }
         })
      );
      TagRegistry.registerDefault(TextTag.self("keybind", List.of("key"), "special", false, data -> new KeybindNode(data.getNext("value", ""))));
      TagRegistry.registerDefault(
         TextTag.enclosing(
            "click",
            "click_action",
            false,
            (nodes, data, parser) -> {
               if (!data.isEmpty()) {
                  String type = data.getNext("type");
                  String value = data.getNext("value", "");
                  String extraData = data.getNext("data", null);
                  StringArgs extraData2 = data.getNested("data");

                  for (Action action : Action.values()) {
                     if (action.getSerializedName().equals(type) && action.isAllowedFromServer()) {
                        return new ClickActionNode(
                           nodes,
                           action,
                           parser.parseNode(value),
                           extraData != null ? Either.left(parser.parseNode(extraData)) : (extraData2 != null ? Either.right(extraData2) : null)
                        );
                     }
                  }
               }

               return new ParentNode(nodes);
            }
         )
      );
      TagRegistry.registerDefault(
         TextTag.enclosing(
            "show_dialog",
            "click_action",
            false,
            (nodes, data, parser) -> !data.isEmpty()
               ? new ClickActionNode(nodes, Action.SHOW_DIALOG, parser.parseNode(data.get("value", 0, "")))
               : new ParentNode(nodes)
         )
      );
      TagRegistry.registerDefault(
         TextTag.enclosing(
            "custom_click",
            List.of("click"),
            "click_action",
            false,
            (nodes, data, parser) -> {
               if (!data.isEmpty()) {
                  String value = data.get("value", 0, "");
                  String extraData = data.get("data", 1);
                  StringArgs extraData2 = data.getNested("data");
                  return new ClickActionNode(
                     nodes,
                     Action.CUSTOM,
                     parser.parseNode(value),
                     extraData != null ? Either.left(parser.parseNode(extraData)) : (extraData2 != null ? Either.right(extraData2) : null)
                  );
               } else {
                  return new ParentNode(nodes);
               }
            }
         )
      );
      TagRegistry.registerDefault(
         TextTag.enclosing(
            "run_command",
            List.of("run_cmd"),
            "click_action",
            false,
            (nodes, data, parser) -> !data.isEmpty()
               ? new ClickActionNode(nodes, Action.RUN_COMMAND, parser.parseNode(data.get("value", 0, "")))
               : new ParentNode(nodes)
         )
      );
      TagRegistry.registerDefault(
         TextTag.enclosing(
            "suggest_command",
            List.of("cmd"),
            "click_action",
            false,
            (nodes, data, parser) -> !data.isEmpty()
               ? new ClickActionNode(nodes, Action.SUGGEST_COMMAND, parser.parseNode(data.getNext("value", "")))
               : new ParentNode(nodes)
         )
      );
      TagRegistry.registerDefault(
         TextTag.enclosing(
            "open_url",
            List.of("url"),
            "click_action",
            false,
            (nodes, data, parser) -> !data.isEmpty()
               ? new ClickActionNode(nodes, Action.OPEN_URL, parser.parseNode(data.get("value", 0, "")))
               : new ParentNode(nodes)
         )
      );
      TagRegistry.registerDefault(
         TextTag.enclosing(
            "copy_to_clipboard",
            List.of("copy"),
            "click_action",
            false,
            (nodes, data, parser) -> !data.isEmpty()
               ? new ClickActionNode(nodes, Action.COPY_TO_CLIPBOARD, parser.parseNode(data.get("value", 0)))
               : new ParentNode(nodes)
         )
      );
      TagRegistry.registerDefault(
         TextTag.enclosing(
            "change_page",
            List.of("page"),
            "click_action",
            true,
            (nodes, data, parser) -> !data.isEmpty()
               ? new ClickActionNode(nodes, Action.CHANGE_PAGE, parser.parseNode(data.get("value", 0)))
               : new ParentNode(nodes)
         )
      );
      TagRegistry.registerDefault(
         TextTag.enclosing(
            "hover",
            "hover_event",
            true,
            (nodes, data, parser) -> {
               try {
                  String type = data.get("type");
                  if (type == null && data.size() <= 1) {
                     return new HoverNode<>(nodes, HoverNode.Action.TEXT_NODE, parser.parseNode(data.getNext("value")));
                  }

                  if (type == null) {
                     type = data.getNext("type", "");
                  }

                  type = type.toLowerCase(Locale.ROOT);
                  switch (type) {
                     case "show_text":
                     case "text":
                        return new HoverNode<>(nodes, HoverNode.Action.TEXT_NODE, parser.parseNode(data.getNext("value", "")));
                     case "show_entity":
                     case "entity":
                        Identifier entType = Identifier.tryParse(data.getNext("entity", ""));
                        String uuid = data.getNext("uuid", Util.NIL_UUID.toString());
                        return new HoverNode<>(
                           nodes,
                           HoverNode.Action.ENTITY_NODE,
                           new HoverNode.EntityNodeContent(
                              BuiltInRegistries.ENTITY_TYPE.getOptional(entType).orElse(EntityTypes.PIG),
                              UUID.fromString(uuid),
                              new ParentNode(parser.parseNode(data.get("name", 3, "")))
                           )
                        );
                     case "show_item":
                     case "item":
                        String value = data.getNext("value", "");

                        try {
                           CompoundTag nbt = TagParser.parseCompoundFully(value);
                           return new HoverNode<>(
                              nodes,
                              HoverNode.Action.LAZY_ITEM_STACK,
                              new HoverNode.LazyItemStackNodeContent<>(
                                 Identifier.parse(nbt.getStringOr("id", "")),
                                 nbt.contains("count") ? nbt.getIntOr("count", 1) : 1,
                                 NbtOps.INSTANCE,
                                 nbt.contains("components") ? (Tag)nbt.getCompound("components").orElse(null) : null
                              )
                           );
                        } catch (Throwable var11x) {
                           try {
                              Identifier id = Identifier.parse(data.get("item", value));
                              int count = 1;
                              String countTxt = data.getNext("count", "1");
                              if (countTxt != null) {
                                 count = Integer.parseInt(countTxt);
                              }

                              return new HoverNode<>(
                                 nodes,
                                 HoverNode.Action.LAZY_ITEM_STACK,
                                 new HoverNode.LazyItemStackNodeContent<>(id, count, StringArgOps.INSTANCE, Either.right(data.getNestedOrEmpty("components")))
                              );
                           } catch (Throwable var10x) {
                              break;
                           }
                        }
                     default:
                        return new HoverNode<>(nodes, HoverNode.Action.TEXT_NODE, parser.parseNode(data.get("value", type)));
                  }
               } catch (Exception var12x) {
               }

               return new ParentNode(nodes);
            }
         )
      );
      TagRegistry.registerDefault(
         TextTag.enclosing(
            "insert", List.of("insertion"), "click_action", false, (nodes, data, parser) -> new InsertNode(nodes, parser.parseNode(data.get("value", 0)))
         )
      );
      TagRegistry.registerDefault(
         TextTag.enclosing(
            "clear_color", List.of("uncolor", "colorless"), "special", false, (nodes, data, parser) -> GeneralUtils.removeColors(TextNode.asSingle(nodes))
         )
      );
      TagRegistry.registerDefault(
         TextTag.enclosing(
            "rainbow",
            List.of("rb"),
            "gradient",
            true,
            (nodes, data, parser) -> {
               String type = data.get("type", "");
               float freq = SimpleArguments.floatNumber(data.getNext("frequency", data.get("freq", data.get("f"))), 1.0F);
               float saturation = SimpleArguments.floatNumber(data.getNext("saturation", data.get("sat", data.get("s"))), 1.0F);
               float offset = SimpleArguments.floatNumber(data.getNext("offset", data.get("off", data.get("o"))), 0.0F);
               int overriddenLength = SimpleArguments.intNumber(data.getNext("length", data.get("len", data.get("l"))), -1);
               int value = SimpleArguments.intNumber(data.get("value", data.get("val", data.get("v"))), 1);
               GradientNode var10000 = new GradientNode;

               var10000./* $VF: Unable to resugar constructor */<init>(
                  nodes,
                  switch (type) {
                     case "oklab", "okhcl" -> overriddenLength < 0
                        ? GradientNode.GradientProvider.rainbowOkLch(saturation, value, freq, offset)
                        : GradientNode.GradientProvider.rainbowOkLch(saturation, value, freq, offset, overriddenLength);
                     case "hvs" -> overriddenLength < 0
                        ? GradientNode.GradientProvider.rainbowHvs(saturation, value, freq, offset)
                        : GradientNode.GradientProvider.rainbowHvs(saturation, value, freq, offset, overriddenLength);
                     default -> overriddenLength < 0
                        ? GradientNode.GradientProvider.rainbow(saturation, value, freq, offset)
                        : GradientNode.GradientProvider.rainbow(saturation, value, freq, offset, overriddenLength);
                  }
               );
               return var10000;
            }
         )
      );
      TagRegistry.registerDefault(TextTag.enclosing("gradient", List.of("gr"), "gradient", true, (nodes, data, parser) -> {
         ArrayList<TextColor> textColors = new ArrayList<>();
         int i = 0;
         String type = data.get("type", "");

         while (true) {
            String part = data.getNext(i + "");
            if (part == null) {
               GradientNode var10000 = new GradientNode;

               var10000./* $VF: Unable to resugar constructor */<init>(nodes, switch (type) {
                  case "oklab" -> GradientNode.GradientProvider.colorsOkLab(textColors);
                  case "hvs" -> GradientNode.GradientProvider.colorsHvs(textColors);
                  case "hard" -> GradientNode.GradientProvider.colorsHard(textColors);
                  default -> GradientNode.GradientProvider.colors(textColors);
               });
               return var10000;
            }

            TextColor.parseColor(part).result().ifPresent(textColors::add);
         }
      }));
      TagRegistry.registerDefault(TextTag.enclosing("hard_gradient", List.of("hgr"), "gradient", true, (nodes, data, parser) -> {
         ArrayList<TextColor> textColors = new ArrayList<>();
         int i = 0;

         while (true) {
            String part = data.getNext(i + "");
            if (part == null) {
               return textColors.isEmpty() ? new ParentNode(nodes) : GradientNode.colorsHard(textColors, nodes);
            }

            TextColor.parseColor(part).result().ifPresent(textColors::add);
         }
      }));
      TagRegistry.registerDefault(TextTag.enclosing("clear", "special", false, (nodes, data, parser) -> new TransformNode(nodes, getTransform(data))));
      TagRegistry.registerDefault(TextTag.enclosing("rawstyle", "special", false, (nodes, data, parser) -> {
         DataResult<Pair<Style, Either<String, StringArgs>>> xx = Serializer.CODEC.decode(StringArgOps.INSTANCE, Either.right(data));
         if (xx.error().isPresent()) {
            System.out.println(((Error)xx.error().get()).message());
            return TextNode.asSingle(nodes);
         } else {
            return new StyledNode(nodes, (Style)((Pair)xx.result().get()).getFirst(), (StyledNode.HoverData<?>)null, null, null);
         }
      }));
      TagRegistry.registerDefault(
         TextTag.self("score", "special", false, (nodes, data, parser) -> new ScoreNode(data.getNext("name", ""), data.getNext("objective", "")))
      );
      TagRegistry.registerDefault(TextTag.self("selector", "special", false, (nodes, data, parser) -> {
         String sel = data.getNext("pattern", "@p");
         String arg = data.getNext("separator");
         return new SelectorNode(parser.parseNode(sel), arg != null ? Optional.of(TextNode.of(arg)) : Optional.empty());
      }));
      TagRegistry.registerDefault(TextTag.self("nbt", "special", false, (nodes, data, parser) -> {
         String source = data.getNext("source", "");
         String type = data.getNext("type", "");
         String path = data.getNext("path", "");
         String separ = data.getNext("separator");
         Optional<TextNode> separator = separ != null ? Optional.of(TextNode.asSingle(parser.parseNode(separ))) : Optional.empty();
         boolean shouldInterpret = SimpleArguments.bool(data.getNext("interpret"), false);
         boolean plain = SimpleArguments.bool(data.getNext("plain"), false);
         return new NbtNode(type, path, source, shouldInterpret, plain, separator);
      }));
   }

   private static Function<MutableComponent, Component> getTransform(StringArgs val) {
      if (val.isEmpty()) {
         return GeneralUtils.MutableTransformer.CLEAR;
      }

      Function<Style, Style> func = x -> x;

      for (String arg : val.ordered()) {
         func = func.andThen(switch (arg) {
            case "hover" -> x -> x.withHoverEvent(null);
            case "click" -> x -> x.withClickEvent(null);
            case "color" -> x -> x.withColor((TextColor)null);
            case "insertion" -> x -> x.withInsertion(null);
            case "font" -> x -> x.withFont(null);
            case "bold" -> x -> x.withBold(null);
            case "italic" -> x -> x.withItalic(null);
            case "underline" -> x -> x.withUnderlined(null);
            case "strikethrough" -> x -> x.withStrikethrough(null);
            case "all" -> x -> Style.EMPTY;
            default -> x -> x;
         });
      }

      return new GeneralUtils.MutableTransformer(func);
   }

   private static boolean isntFalse(String arg) {
      return SimpleArguments.bool(arg, arg.isEmpty());
   }
}
