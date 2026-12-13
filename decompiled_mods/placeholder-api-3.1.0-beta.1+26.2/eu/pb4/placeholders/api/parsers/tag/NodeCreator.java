package eu.pb4.placeholders.api.parsers.tag;

import eu.pb4.placeholders.api.arguments.SimpleArguments;
import eu.pb4.placeholders.api.arguments.StringArgs;
import eu.pb4.placeholders.api.node.TextNode;
import eu.pb4.placeholders.api.parsers.NodeParser;
import java.util.function.Function;

public interface NodeCreator {
   TextNode createTextNode(TextNode[] var1, StringArgs var2, NodeParser var3);

   static NodeCreator self(Function<StringArgs, TextNode> function) {
      return (a, b, c) -> function.apply(b);
   }

   static NodeCreator bool(NodeCreator.BoolNodeArg function) {
      return (a, b, c) -> function.apply(a, SimpleArguments.bool(b.get("value", 0), true));
   }

   interface BoolNodeArg {
      TextNode apply(TextNode[] var1, boolean var2);
   }
}
