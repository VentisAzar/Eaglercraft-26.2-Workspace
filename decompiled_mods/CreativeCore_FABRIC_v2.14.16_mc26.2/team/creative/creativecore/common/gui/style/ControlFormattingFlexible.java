package team.creative.creativecore.common.gui.style;

public interface ControlFormattingFlexible extends ControlFormatting {
   ControlFormattingFlexible setBorder(ControlFormatting.ControlStyleBorder var1);

   ControlFormattingFlexible setPadding(int var1);

   ControlFormattingFlexible setFace(ControlFormatting.ControlStyleFace var1);

   ControlFormattingFlexible setDisabledEffect(boolean var1);

   class ControlFormattingFlexibleEmpty implements ControlFormattingFlexible {
      @Override
      public ControlFormatting.ControlStyleBorder border() {
         return ControlFormatting.ControlStyleBorder.NONE;
      }

      @Override
      public int padding() {
         return 0;
      }

      @Override
      public ControlFormatting.ControlStyleFace face() {
         return ControlFormatting.ControlStyleFace.NONE;
      }

      @Override
      public boolean hasDisabledEffect() {
         return false;
      }

      @Override
      public ControlFormattingFlexible setBorder(ControlFormatting.ControlStyleBorder border) {
         return this;
      }

      @Override
      public ControlFormattingFlexible setPadding(int padding) {
         return this;
      }

      @Override
      public ControlFormattingFlexible setFace(ControlFormatting.ControlStyleFace face) {
         return this;
      }

      @Override
      public ControlFormattingFlexible setDisabledEffect(boolean disabledEffect) {
         return this;
      }
   }

   class ControlFormattingFlexibleImpl implements ControlFormattingFlexible {
      private final ControlFormatting parent;
      public ControlFormatting.ControlStyleBorder border;
      public Integer padding;
      public ControlFormatting.ControlStyleFace face;
      public Boolean hasDisabledEffect;

      public ControlFormattingFlexibleImpl(ControlFormatting parent) {
         this.parent = parent;
      }

      @Override
      public ControlFormattingFlexible setBorder(ControlFormatting.ControlStyleBorder border) {
         this.border = border;
         return this;
      }

      @Override
      public ControlFormattingFlexible setPadding(int padding) {
         this.padding = padding;
         return this;
      }

      @Override
      public ControlFormattingFlexible setFace(ControlFormatting.ControlStyleFace face) {
         this.face = face;
         return this;
      }

      @Override
      public ControlFormattingFlexible setDisabledEffect(boolean disabledEffect) {
         this.hasDisabledEffect = disabledEffect;
         return this;
      }

      @Override
      public ControlFormatting.ControlStyleBorder border() {
         return this.border != null ? this.border : this.parent.border();
      }

      @Override
      public int padding() {
         return this.padding != null ? this.padding : this.parent.padding();
      }

      @Override
      public ControlFormatting.ControlStyleFace face() {
         return this.face != null ? this.face : this.parent.face();
      }

      @Override
      public boolean hasDisabledEffect() {
         return this.hasDisabledEffect != null ? this.hasDisabledEffect : this.parent.hasDisabledEffect();
      }
   }
}
