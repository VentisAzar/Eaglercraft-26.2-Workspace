package glitchcore.event.client;

import glitchcore.event.Event;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.client.color.block.BlockTintSource;

public abstract class RegisterColorsEvent<ObjColor, Obj> extends Event {
   private final BiConsumer<List<ObjColor>, Obj> register;

   public RegisterColorsEvent(BiConsumer<List<ObjColor>, Obj> register) {
      this.register = register;
   }

   public void register(List<ObjColor> color, Obj... objs) {
      for (Obj obj : objs) {
         this.register.accept(color, obj);
      }
   }

   public static class Block extends RegisterColorsEvent<BlockTintSource, net.minecraft.world.level.block.Block> {
      public Block(BiConsumer<List<BlockTintSource>, net.minecraft.world.level.block.Block> register) {
         super(register);
      }
   }
}
