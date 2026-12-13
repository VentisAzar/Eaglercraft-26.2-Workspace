package team.creative.creativecore.common.gui.style;

public interface ControlFormatting {
   ControlFormatting PROGRESSBAR = new ControlFormatting.ControlFormattingStatic(
      ControlFormatting.ControlStyleBorder.SMALL, 0, ControlFormatting.ControlStyleFace.BAR
   );
   ControlFormatting CLICKABLE = new ControlFormatting.ControlFormattingStatic(
      ControlFormatting.ControlStyleBorder.SMALL, 2, ControlFormatting.ControlStyleFace.CLICKABLE
   );
   ControlFormatting CLICKABLE_SMALL_PADDING = new ControlFormatting.ControlFormattingStatic(
      ControlFormatting.ControlStyleBorder.SMALL, 1, ControlFormatting.ControlStyleFace.CLICKABLE
   );
   ControlFormatting CLICKABLE_NO_PADDING = new ControlFormatting.ControlFormattingStatic(
      ControlFormatting.ControlStyleBorder.SMALL, 0, ControlFormatting.ControlStyleFace.CLICKABLE
   );
   ControlFormatting CLICKABLE_INACTIVE = new ControlFormatting.ControlFormattingStatic(
      ControlFormatting.ControlStyleBorder.SMALL, 2, ControlFormatting.ControlStyleFace.CLICKABLE_INACTIVE
   );
   ControlFormatting CLICKABLE_INACTIVE_SMALL_PADDING = new ControlFormatting.ControlFormattingStatic(
      ControlFormatting.ControlStyleBorder.SMALL, 1, ControlFormatting.ControlStyleFace.CLICKABLE_INACTIVE
   );
   ControlFormatting CLICKABLE_INACTIVE_NO_PADDING = new ControlFormatting.ControlFormattingStatic(
      ControlFormatting.ControlStyleBorder.SMALL, 0, ControlFormatting.ControlStyleFace.CLICKABLE_INACTIVE
   );
   ControlFormatting CLICKABLE_NO_BORDER = new ControlFormatting.ControlFormattingStatic(
      ControlFormatting.ControlStyleBorder.NONE, 0, ControlFormatting.ControlStyleFace.CLICKABLE
   );
   ControlFormatting HEADER = new ControlFormatting.ControlFormattingStatic(
      ControlFormatting.ControlStyleBorder.SMALL, 2, ControlFormatting.ControlStyleFace.HEADER_BACKGROUND
   );
   ControlFormatting NESTED = new ControlFormatting.ControlFormattingStatic(
      ControlFormatting.ControlStyleBorder.SMALL, 2, ControlFormatting.ControlStyleFace.NESTED_BACKGROUND
   );
   ControlFormatting NESTED_NO_PADDING = new ControlFormatting.ControlFormattingStatic(
      ControlFormatting.ControlStyleBorder.SMALL, 0, ControlFormatting.ControlStyleFace.NESTED_BACKGROUND
   );
   ControlFormatting GUI = new ControlFormatting.ControlFormattingStatic(
      ControlFormatting.ControlStyleBorder.BIG, 5, ControlFormatting.ControlStyleFace.BACKGROUND
   );
   ControlFormatting TRANSPARENT = new ControlFormatting.ControlFormattingStatic(
      ControlFormatting.ControlStyleBorder.NONE, 0, ControlFormatting.ControlStyleFace.NONE
   );
   ControlFormatting TRANSPARENT_NO_DISABLE = new ControlFormatting.ControlFormattingStatic(
      ControlFormatting.ControlStyleBorder.NONE, 0, ControlFormatting.ControlStyleFace.NONE, false
   );
   ControlFormatting SLOT = new ControlFormatting.ControlFormattingStatic(
      ControlFormatting.ControlStyleBorder.NONE, 0, ControlFormatting.ControlStyleFace.SLOT, false
   );
   ControlFormatting OUTLINE = new ControlFormatting.ControlFormattingStatic(
      ControlFormatting.ControlStyleBorder.SMALL, 1, ControlFormatting.ControlStyleFace.NONE
   );

   ControlFormatting.ControlStyleBorder border();

   int padding();

   ControlFormatting.ControlStyleFace face();

   boolean hasDisabledEffect();

   class ControlFormattingStatic implements ControlFormatting {
      public final ControlFormatting.ControlStyleBorder border;
      public final int padding;
      public final ControlFormatting.ControlStyleFace face;
      public final boolean hasDisabledEffect;

      public ControlFormattingStatic(ControlFormatting.ControlStyleBorder border, int padding, ControlFormatting.ControlStyleFace face) {
         this.border = border;
         this.padding = padding;
         this.face = face;
         this.hasDisabledEffect = true;
      }

      public ControlFormattingStatic(
         ControlFormatting.ControlStyleBorder border, int padding, ControlFormatting.ControlStyleFace face, boolean hasDisabledEffect
      ) {
         this.border = border;
         this.padding = padding;
         this.face = face;
         this.hasDisabledEffect = hasDisabledEffect;
      }

      @Override
      public ControlFormatting.ControlStyleBorder border() {
         return this.border;
      }

      @Override
      public int padding() {
         return this.padding;
      }

      @Override
      public ControlFormatting.ControlStyleFace face() {
         return this.face;
      }

      @Override
      public boolean hasDisabledEffect() {
         return this.hasDisabledEffect;
      }
   }

   enum ControlStyleBorder {
      BIG,
      SMALL,
      NONE;
   }

   enum ControlStyleFace {
      BAR,
      CLICKABLE,
      CLICKABLE_INACTIVE,
      HEADER_BACKGROUND,
      NESTED_BACKGROUND,
      BACKGROUND,
      SLOT,
      NONE,
      DISABLED;
   }
}
