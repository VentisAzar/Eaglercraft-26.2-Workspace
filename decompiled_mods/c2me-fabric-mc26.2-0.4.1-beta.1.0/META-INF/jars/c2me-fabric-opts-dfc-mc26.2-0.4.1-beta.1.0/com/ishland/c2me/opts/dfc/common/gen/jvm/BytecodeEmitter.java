package com.ishland.c2me.opts.dfc.common.gen.jvm;

import com.ishland.c2me.opts.dfc.common.ast.AstNode;
import com.ishland.c2me.opts.dfc.common.gen.CodeEmitter;
import org.objectweb.asm.commons.InstructionAdapter;

public interface BytecodeEmitter<T extends AstNode> extends CodeEmitter<T> {
   void doBytecodeGenSingle(T var1, BytecodeGen.Context var2, InstructionAdapter var3, BytecodeGen.Context.LocalVarConsumer var4);

   void doBytecodeGenMulti(T var1, BytecodeGen.Context var2, InstructionAdapter var3, BytecodeGen.Context.LocalVarConsumer var4);
}
