package eu.pb4.placeholders.api.node.parent;

import eu.pb4.placeholders.api.ParserContext;
import eu.pb4.placeholders.api.node.TextNode;
import eu.pb4.placeholders.impl.GeneralUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.ARGB;

public final class DynamicShadowNode extends ParentNode {
   private final float scale;
   private final float alpha;

   public DynamicShadowNode(TextNode[] children) {
      this(children, 0.25F, 1.0F);
   }

   public DynamicShadowNode(TextNode[] children, float scale, float alpha) {
      super(children);
      this.scale = scale;
      this.alpha = alpha;
   }

   @Override
   protected Component applyFormatting(MutableComponent out, ParserContext context) {
      DynamicShadowNode.Transformer transformer = context.get(ParserContext.Key.DEFAULT_SHADOW_STYLER);
      if (transformer == null) {
         int defaultColor = modifiedColor(out.getStyle().getColor() != null ? out.getStyle().getColor().getValue() : 16777215, this.scale, this.alpha);
         return GeneralUtils.cloneTransformText(out, text -> {
            TextColor color = text.getStyle().getColor();
            return text.setStyle(text.getStyle().withShadowColor(color != null ? modifiedColor(color.getValue(), this.scale, this.alpha) : defaultColor));
         }, text -> text == out || text.getStyle().getShadowColor() == null && text.getStyle().getColor() != null);
      } else {
         return transformer.applyShadowColors(out, this.scale, this.alpha, context);
      }
   }

   public static int modifiedColor(int color, float scale, float alpha) {
      return ARGB.scaleRGB(color, scale) | 0xFF000000;
   }

   @Override
   public ParentTextNode copyWith(TextNode[] children) {
      return new DynamicShadowNode(children, this.scale, this.alpha);
   }

   @Override
   public String toString() {
      return "DynamicShadowNode{scale=" + this.scale + "}";
   }

   public interface SimpleColoredTransformer extends DynamicShadowNode.Transformer {
      @Override
      default Component applyShadowColors(Component out, float scale, float alpha, ParserContext context) {
         int defaultColor = this.getDefaultShadowColor(out, scale, alpha, context);
         return GeneralUtils.cloneTransformText(
            out,
            text -> {
               TextColor color = text.getStyle().getColor();
               return text.setStyle(
                  text.getStyle().withShadowColor(color != null ? DynamicShadowNode.modifiedColor(color.getValue(), scale, alpha) : defaultColor)
               );
            },
            text -> text == out || text.getStyle().getShadowColor() == null && text.getStyle().getColor() != null
         );
      }

      int getDefaultShadowColor(Component var1, float var2, float var3, ParserContext var4);
   }

   public interface Transformer {
      Component applyShadowColors(Component var1, float var2, float var3, ParserContext var4);

      default boolean hasShadowColor(ParserContext context) {
         return true;
      }
   }
}
