package eu.pb4.placeholders.api.parsers;

import eu.pb4.placeholders.api.ParserContext;
import eu.pb4.placeholders.api.node.TextNode;
import eu.pb4.placeholders.api.node.parent.FinalizerNode;
import java.util.function.Function;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.ResolutionContext;

public record FinalWrappingParser(FinalizerNode.Finalizer finalizer, boolean isDynamic) implements NodeParser {
   public static final FinalWrappingParser FLATTEN_COMPONENT = new FinalWrappingParser(x -> {
      MutableComponent res = Component.empty();
      res.getSiblings().addAll(x.toFlatList());
      return res;
   });

   public FinalWrappingParser(Function<Component, Component> function) {
      this((var1x, c) -> function.apply(c), false);
   }

   public FinalWrappingParser(FinalizerNode.Finalizer function) {
      this(function, true);
   }

   public static FinalWrappingParser resolving(ResolutionContext resolutionContext) {
      return new FinalWrappingParser(comp -> {
         try {
            return ComponentUtils.resolve(resolutionContext, comp);
         } catch (Throwable var3) {
            return comp;
         }
      });
   }

   public static FinalWrappingParser resolving(ParserContext.Key<ResolutionContext> resolutionContextKey) {
      return new FinalWrappingParser((c, comp) -> {
         if (c.contains(resolutionContextKey)) {
            try {
               return ComponentUtils.resolve(c.getOrThrow(resolutionContextKey), comp);
            } catch (Throwable var4) {
            }
         }

         return comp;
      });
   }

   @Override
   public TextNode[] parseNodes(TextNode input) {
      return TextNode.array(new FinalizerNode(TextNode.array(input), this.finalizer, this.isDynamic));
   }
}
