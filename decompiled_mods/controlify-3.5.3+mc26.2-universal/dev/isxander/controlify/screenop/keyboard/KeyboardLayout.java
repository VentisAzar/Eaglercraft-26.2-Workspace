package dev.isxander.controlify.screenop.keyboard;

import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.isxander.controlify.api.bind.InputBindingSupplier;
import dev.isxander.controlify.utils.codec.CExtraCodecs;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.Identifier;
import net.minecraft.util.StringRepresentable;
import org.apache.commons.lang3.Validate;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public record KeyboardLayout(float width, List<List<KeyboardLayout.Key>> keys) {
   public static final Codec<KeyboardLayout> CODEC = RecordCodecBuilder.create(
         instance -> instance.group(
               Codec.floatRange(1.0F, Float.MAX_VALUE).fieldOf("width").forGetter(KeyboardLayout::width),
               KeyboardLayout.Key.CODEC.listOf(1, Integer.MAX_VALUE).listOf(1, Integer.MAX_VALUE).fieldOf("keys").forGetter(KeyboardLayout::keys)
            )
            .apply(instance, KeyboardLayout::new)
      )
      .validate(
         layout -> validateRowWidths(layout)
            ? DataResult.success(layout)
            : DataResult.error(() -> "Row widths do not match the specified row width: " + layout.width())
      );

   public static boolean validateRowWidths(KeyboardLayout layout) {
      return layout.keys()
         .stream()
         .mapToDouble(row -> row.stream().mapToDouble(KeyboardLayout.Key::width).sum())
         .allMatch(rowWidth -> rowWidth == layout.width());
   }

   @SafeVarargs
   public static KeyboardLayout of(float width, List<KeyboardLayout.Key>... keys) {
      KeyboardLayout layout = new KeyboardLayout(width, List.of(keys));
      Validate.isTrue(validateRowWidths(layout), "All row widths do not match the specified row width: " + width, new Object[0]);
      return layout;
   }

   public record Key(
      KeyboardLayout.KeyFunction regular,
      KeyboardLayout.KeyFunction shifted,
      float width,
      Optional<InputBindingSupplier> shortcutBinding,
      @Nullable String identifier
   ) {
      private static final Codec<Float> WIDTH_CODEC = Codec.floatRange(0.1F, Float.MAX_VALUE);
      private static final Codec<KeyboardLayout.Key> PAIR_CODEC = Codec.withAlternative(
         RecordCodecBuilder.create(
            instance -> instance.group(
                  KeyboardLayout.KeyFunction.CODEC.fieldOf("regular").forGetter(KeyboardLayout.Key::regular),
                  KeyboardLayout.KeyFunction.CODEC.optionalFieldOf("shifted").forGetter(k -> Optional.of(k.shifted)),
                  WIDTH_CODEC.optionalFieldOf("width", 1.0F).forGetter(KeyboardLayout.Key::width),
                  InputBindingSupplier.CODEC.optionalFieldOf("shortcut").forGetter(KeyboardLayout.Key::shortcutBinding),
                  Codec.STRING.optionalFieldOf("identifier").forGetter(k -> Optional.ofNullable(k.identifier))
               )
               .apply(instance, KeyboardLayout.Key::fromCodec)
         ),
         CExtraCodecs.arrayPair(KeyboardLayout.KeyFunction.CODEC, KeyboardLayout.Key::regular, KeyboardLayout.Key::shifted, KeyboardLayout.Key::new)
      );
      public static Codec<KeyboardLayout.Key> CODEC = Codec.either(KeyboardLayout.KeyFunction.CODEC, PAIR_CODEC)
         .xmap(either -> (KeyboardLayout.Key)either.map(KeyboardLayout.Key::new, Function.identity()), Either::right);

      public Key(KeyboardLayout.KeyFunction keyFunction) {
         this(keyFunction, keyFunction.createShifted());
      }

      public Key(KeyboardLayout.KeyFunction keyFunction, float width) {
         this(keyFunction, width, Optional.empty());
      }

      public Key(KeyboardLayout.KeyFunction keyFunction, float width, Optional<InputBindingSupplier> shortcut) {
         this(keyFunction, keyFunction.createShifted(), width, shortcut, null);
      }

      public Key(KeyboardLayout.KeyFunction regular, KeyboardLayout.KeyFunction shifted) {
         this(regular, shifted, 1.0F, Optional.empty(), null);
      }

      private static KeyboardLayout.Key fromCodec(
         KeyboardLayout.KeyFunction regular,
         Optional<KeyboardLayout.KeyFunction> shifted,
         float width,
         Optional<InputBindingSupplier> shortcut,
         Optional<String> identifier
      ) {
         return new KeyboardLayout.Key(regular, shifted.orElseGet(regular::createShifted), width, shortcut, identifier.orElse(null));
      }

      public KeyboardLayout.KeyFunction getFunction(boolean shifted) {
         return shifted ? this.shifted : this.regular;
      }
   }

   public sealed interface KeyFunction
      permits KeyboardLayout.KeyFunction.StringFunc,
      KeyboardLayout.KeyFunction.CodeFunc,
      KeyboardLayout.KeyFunction.SpecialFunc,
      KeyboardLayout.KeyFunction.ChangeLayoutFunc {
      Codec<KeyboardLayout.KeyFunction> CODEC = new Codec<KeyboardLayout.KeyFunction>() {
         public <T> DataResult<T> encode(KeyboardLayout.KeyFunction input, DynamicOps<T> ops, T prefix) {
            return switch (input) {
               case KeyboardLayout.KeyFunction.StringFunc stringKey -> KeyboardLayout.KeyFunction.StringFunc.CODEC.encode(stringKey, ops, prefix);
               case KeyboardLayout.KeyFunction.CodeFunc codeKey -> KeyboardLayout.KeyFunction.CodeFunc.CODEC.encode(codeKey, ops, prefix);
               case KeyboardLayout.KeyFunction.SpecialFunc specialKey -> KeyboardLayout.KeyFunction.SpecialFunc.CODEC.encode(specialKey, ops, prefix);
               case KeyboardLayout.KeyFunction.ChangeLayoutFunc changeLayoutKey -> KeyboardLayout.KeyFunction.ChangeLayoutFunc.CODEC
                  .encode(changeLayoutKey, ops, prefix);
               default -> throw new MatchException(null, null);
            };
         }

         public <T> DataResult<Pair<KeyboardLayout.KeyFunction, T>> decode(DynamicOps<T> ops, T input) {
            return Stream.of(
                  KeyboardLayout.KeyFunction.StringFunc.CODEC,
                  KeyboardLayout.KeyFunction.CodeFunc.CODEC,
                  KeyboardLayout.KeyFunction.SpecialFunc.CODEC,
                  KeyboardLayout.KeyFunction.ChangeLayoutFunc.CODEC
               )
               .map(decoder -> decoder.decode(ops, input))
               .map(r -> r.map(p -> p.mapFirst(t -> (KeyboardLayout.KeyFunction)t)))
               .filter(DataResult::isSuccess)
               .findFirst()
               .orElseGet(() -> DataResult.error(() -> "No decoder matched."));
         }
      };

      Component displayName();

      default KeyboardLayout.KeyFunction createShifted() {
         return this;
      }

      record ChangeLayoutFunc(Identifier layout, Component displayName) implements KeyboardLayout.KeyFunction {
         public static final Codec<KeyboardLayout.KeyFunction.ChangeLayoutFunc> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                  Identifier.CODEC.fieldOf("layout").forGetter(KeyboardLayout.KeyFunction.ChangeLayoutFunc::layout),
                  ComponentSerialization.CODEC.fieldOf("display_name").forGetter(KeyboardLayout.KeyFunction.ChangeLayoutFunc::displayName)
               )
               .apply(instance, KeyboardLayout.KeyFunction.ChangeLayoutFunc::fromCodec)
         );

         private static KeyboardLayout.KeyFunction.ChangeLayoutFunc fromCodec(Identifier layout, Component displayName) {
            return new KeyboardLayout.KeyFunction.ChangeLayoutFunc(layout, displayName);
         }
      }

      record CodeFunc(List<KeyboardLayout.KeyFunction.CodeFunc.KeyCode> codes, Component displayName) implements KeyboardLayout.KeyFunction {
         public static final Codec<KeyboardLayout.KeyFunction.CodeFunc> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                  KeyboardLayout.KeyFunction.CodeFunc.KeyCode.CODEC.listOf().fieldOf("codes").forGetter(KeyboardLayout.KeyFunction.CodeFunc::codes),
                  ComponentSerialization.CODEC.fieldOf("display_name").forGetter(KeyboardLayout.KeyFunction.CodeFunc::displayName)
               )
               .apply(instance, KeyboardLayout.KeyFunction.CodeFunc::new)
         );

         record KeyCode(int keycode, int scancode, int modifier) {
            public static final Codec<KeyboardLayout.KeyFunction.CodeFunc.KeyCode> CODEC = Codec.withAlternative(
               RecordCodecBuilder.create(
                  instance -> instance.group(
                        Codec.INT.fieldOf("keycode").forGetter(KeyboardLayout.KeyFunction.CodeFunc.KeyCode::keycode),
                        Codec.INT.optionalFieldOf("scancode", 0).forGetter(KeyboardLayout.KeyFunction.CodeFunc.KeyCode::scancode),
                        Codec.INT.optionalFieldOf("modifier", 0).forGetter(KeyboardLayout.KeyFunction.CodeFunc.KeyCode::modifier)
                     )
                     .apply(instance, KeyboardLayout.KeyFunction.CodeFunc.KeyCode::new)
               ),
               Codec.INT.xmap(keycode -> new KeyboardLayout.KeyFunction.CodeFunc.KeyCode(keycode, 0, 0), KeyboardLayout.KeyFunction.CodeFunc.KeyCode::keycode)
            );

            public KeyCode(int keycode) {
               this(keycode, 0, 0);
            }
         }
      }

      record SpecialFunc(KeyboardLayout.KeyFunction.SpecialFunc.Action action) implements KeyboardLayout.KeyFunction {
         public static final Codec<KeyboardLayout.KeyFunction.SpecialFunc> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                  StringRepresentable.fromEnum(KeyboardLayout.KeyFunction.SpecialFunc.Action::values)
                     .fieldOf("action")
                     .forGetter(KeyboardLayout.KeyFunction.SpecialFunc::action)
               )
               .apply(instance, KeyboardLayout.KeyFunction.SpecialFunc::new)
         );

         @Override
         public Component displayName() {
            return this.action().displayName();
         }

         public enum Action implements StringRepresentable {
            SHIFT("shift"),
            SHIFT_LOCK("shift_lock"),
            ENTER("enter"),
            BACKSPACE("backspace"),
            TAB("tab"),
            LEFT_ARROW("left_arrow"),
            RIGHT_ARROW("right_arrow"),
            UP_ARROW("up_arrow"),
            DOWN_ARROW("down_arrow"),
            COPY_ALL("copy_all"),
            PASTE("paste"),
            PREVIOUS_LAYOUT("previous_layout");

            private final String serialName;

            Action(String serialName) {
               this.serialName = serialName;
            }

            @NotNull
            public String getSerializedName() {
               return this.serialName;
            }

            public Component displayName() {
               return Component.translatable("controlify.keyboard.special." + this.serialName);
            }
         }
      }

      record StringFunc(String string, @Nullable Component manualDisplayName) implements KeyboardLayout.KeyFunction {
         public static final Codec<KeyboardLayout.KeyFunction.StringFunc> CODEC = Codec.withAlternative(
            RecordCodecBuilder.create(
               instance -> instance.group(
                     Codec.STRING.fieldOf("chars").forGetter(KeyboardLayout.KeyFunction.StringFunc::string),
                     ComponentSerialization.CODEC.optionalFieldOf("display_name").forGetter(k -> Optional.of(k.displayName()))
                  )
                  .apply(instance, KeyboardLayout.KeyFunction.StringFunc::fromCodec)
            ),
            Codec.STRING.xmap(KeyboardLayout.KeyFunction.StringFunc::new, KeyboardLayout.KeyFunction.StringFunc::string)
         );

         public StringFunc(String string) {
            this(string, null);
         }

         private static KeyboardLayout.KeyFunction.StringFunc fromCodec(String string, Optional<Component> displayName) {
            return new KeyboardLayout.KeyFunction.StringFunc(string, displayName.orElse(null));
         }

         @Override
         public Component displayName() {
            return (Component)(this.manualDisplayName != null ? this.manualDisplayName : Component.literal(this.string));
         }

         @Override
         public KeyboardLayout.KeyFunction createShifted() {
            return new KeyboardLayout.KeyFunction.StringFunc(this.string.toUpperCase(), this.manualDisplayName);
         }
      }
   }
}
