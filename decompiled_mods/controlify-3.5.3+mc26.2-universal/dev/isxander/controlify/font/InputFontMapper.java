package dev.isxander.controlify.font;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMap.Builder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import dev.isxander.controlify.api.bind.InputBinding;
import dev.isxander.controlify.bindings.input.Input;
import dev.isxander.controlify.controller.id.ControllerType;
import dev.isxander.controlify.platform.client.resource.SimpleControlifyReloadListener;
import dev.isxander.controlify.utils.CUtil;
import java.io.BufferedReader;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.jetbrains.annotations.Nullable;

public class InputFontMapper implements SimpleControlifyReloadListener<InputFontMapper.Preparations> {
   private ImmutableMap<Identifier, InputFontMapper.FontMap> mappings = ImmutableMap.of();
   private InputFontMapper.FontMap defaultFontMap;
   private static final Codec<Character> CHAR_CODEC = Codec.STRING
      .comapFlatMap(
         str -> str.length() != 1 ? DataResult.error(() -> "Expected a single character string, got " + str) : DataResult.success(str.charAt(0)),
         String::valueOf
      );
   private static final Codec<Pair<Character, Map<Identifier, Character>>> FONT_MAP_CODEC = Codec.pair(
      CHAR_CODEC.fieldOf("unknown").codec(), Codec.unboundedMap(Identifier.CODEC, CHAR_CODEC)
   );
   private static final FileToIdConverter fileToIdConverter = FileToIdConverter.json("controllers/font_mappings");

   @Override
   public CompletableFuture<InputFontMapper.Preparations> load(ResourceManager manager, Executor executor) {
      return CompletableFuture.supplyAsync(
         () -> {
            Map<Identifier, Resource> mappingResources = fileToIdConverter.listMatchingResources(manager);
            Map<Identifier, InputFontMapper.FontMap> mappings = mappingResources.entrySet()
               .stream()
               .flatMap(
                  entry -> {
                     Identifier rl = entry.getKey();
                     Resource resource = entry.getValue();
                     Identifier namespace = fileToIdConverter.fileToId(rl);

                     try (BufferedReader reader = resource.openAsReader()) {
                        JsonElement element = JsonParser.parseReader(reader);
                        InputFontMapper.FontMap map = FONT_MAP_CODEC.parse(JsonOps.INSTANCE, element)
                           .resultOrPartial(CUtil.LOGGER::error)
                           .map(pair -> new InputFontMapper.FontMap(namespace, (Character)pair.getFirst(), (Map<Identifier, Character>)pair.getSecond()))
                           .orElse(null);
                        if (map != null) {
                           return Stream.of(Pair.of(namespace, map));
                        }
                     } catch (Exception e) {
                        CUtil.LOGGER.error("Failed to load font mappings for namespace {}", namespace, e);
                     }

                     return Stream.empty();
                  }
               )
               .collect(Collectors.toMap(Pair::getFirst, Pair::getSecond));
            return new InputFontMapper.Preparations(mappings);
         }
      );
   }

   public CompletableFuture<Void> apply(InputFontMapper.Preparations data, ResourceManager manager, Executor executor) {
      return CompletableFuture.runAsync(() -> {
         Builder<Identifier, InputFontMapper.FontMap> builder = ImmutableMap.builder();
         data.mappings().forEach(builder::put);
         this.mappings = builder.build();
         this.defaultFontMap = (InputFontMapper.FontMap)this.mappings.get(ControllerType.DEFAULT.namespace());
      }, executor);
   }

   public InputFontMapper.FontMap getMappings(Identifier namespace) {
      return (InputFontMapper.FontMap)this.mappings.getOrDefault(namespace, this.defaultFontMap);
   }

   public Component getComponentFromBinding(Identifier namespace, @Nullable InputBinding binding) {
      if (binding == null) {
         return Component.literal("?");
      }

      List<Identifier> relevantInputs = binding.boundInput().getRelevantInputs();
      return this.getComponentFromInputs(namespace, relevantInputs);
   }

   public Component getComponentFromBind(Identifier namespace, Input input) {
      List<Identifier> relevantInputs = input.getRelevantInputs();
      return this.getComponentFromInputs(namespace, relevantInputs);
   }

   public Component getComponentFromInputs(Identifier namespace, List<Identifier> inputs) {
      if (inputs.isEmpty()) {
         return Component.literal("<unbound>");
      }

      InputFontMapper.FontMap fontMap = this.getMappings(namespace);
      MutableComponent component = Component.empty();
      StringBuilder literal = new StringBuilder();
      InputFontMapper.FontMap currentFontMap = null;

      for (int i = 0; i < inputs.size(); i++) {
         InputFontMapper.MappedChar mappedChar = this.getChar(fontMap, inputs.get(i));
         if (currentFontMap != mappedChar.fontMap()) {
            if (currentFontMap != null) {
               component.append(this.createComponent(literal.toString(), currentFontMap));
               literal.setLength(0);
            }

            currentFontMap = mappedChar.fontMap();
         }

         if (i > 0) {
            literal.append('+');
         }

         literal.append(mappedChar.character());
      }

      return component.append(this.createComponent(literal.toString(), currentFontMap));
   }

   private Component createComponent(String literal, InputFontMapper.FontMap fontMap) {
      return Component.literal(literal)
         .withStyle(
            style -> style.withFont(new net.minecraft.network.chat.FontDescription.Resource(fontMap.namespace().withPrefix("controller/")))
               .withShadowColor(0)
               .withColor(-1)
         );
   }

   private InputFontMapper.MappedChar getChar(InputFontMapper.FontMap fontMap, Identifier input) {
      Character ch = fontMap.inputToChar().get(input);
      if (ch != null) {
         return new InputFontMapper.MappedChar(ch, fontMap);
      }

      ch = this.defaultFontMap.inputToChar().get(input);
      return ch != null ? new InputFontMapper.MappedChar(ch, this.defaultFontMap) : new InputFontMapper.MappedChar(fontMap.unknown(), fontMap);
   }

   @Override
   public Identifier getReloadId() {
      return CUtil.rl("font_mappings");
   }

   public record FontMap(Identifier namespace, char unknown, Map<Identifier, Character> inputToChar) {
   }

   private record MappedChar(char character, InputFontMapper.FontMap fontMap) {
   }

   public record Preparations(Map<Identifier, InputFontMapper.FontMap> mappings) {
   }
}
