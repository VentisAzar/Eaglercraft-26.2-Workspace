package com.ishland.c2me.opts.dfc.common.gen.jvm.emitters.misc;

import com.ishland.c2me.opts.dfc.common.ast.misc.CoordinateNode;
import com.ishland.c2me.opts.dfc.common.gen.jvm.BytecodeEmitter;
import com.ishland.c2me.opts.dfc.common.gen.jvm.BytecodeGen;
import org.objectweb.asm.Type;
import org.objectweb.asm.commons.InstructionAdapter;

public class CoordinateNodeBytecodeEmitter implements BytecodeEmitter<CoordinateNode> {
   public static final CoordinateNodeBytecodeEmitter INSTANCE = new CoordinateNodeBytecodeEmitter();

   private CoordinateNodeBytecodeEmitter() {
   }

   public void doBytecodeGenSingle(
      CoordinateNode node, BytecodeGen.Context context, InstructionAdapter m, BytecodeGen.Context.LocalVarConsumer localVarConsumer
   ) {
      switch (node.axis) {
         case X:
            m.load(1, Type.INT_TYPE);
            break;
         case Y:
            m.load(2, Type.INT_TYPE);
            break;
         case Z:
            m.load(3, Type.INT_TYPE);
      }

      m.cast(Type.INT_TYPE, Type.DOUBLE_TYPE);
      m.areturn(Type.DOUBLE_TYPE);
   }

   public void doBytecodeGenMulti(CoordinateNode node, BytecodeGen.Context context, InstructionAdapter m, BytecodeGen.Context.LocalVarConsumer localVarConsumer) {
      context.doCountedLoop(m, localVarConsumer, idx -> {
         m.load(1, InstructionAdapter.OBJECT_TYPE);
         m.load(idx, Type.INT_TYPE);
         switch (node.axis) {
            case X:
               m.load(2, InstructionAdapter.OBJECT_TYPE);
               break;
            case Y:
               m.load(3, InstructionAdapter.OBJECT_TYPE);
               break;
            case Z:
               m.load(4, InstructionAdapter.OBJECT_TYPE);
         }

         m.load(idx, Type.INT_TYPE);
         m.aload(Type.INT_TYPE);
         m.cast(Type.INT_TYPE, Type.DOUBLE_TYPE);
         m.astore(Type.DOUBLE_TYPE);
      });
      m.areturn(Type.VOID_TYPE);
   }
}
