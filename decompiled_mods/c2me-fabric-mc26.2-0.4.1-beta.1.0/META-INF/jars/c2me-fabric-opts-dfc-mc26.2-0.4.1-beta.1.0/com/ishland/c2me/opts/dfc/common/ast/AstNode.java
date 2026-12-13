package com.ishland.c2me.opts.dfc.common.ast;

public interface AstNode {
   AstNode[] getChildren();

   AstNode transform(AstTransformer var1);

   boolean relaxedEquals(AstNode var1);

   int relaxedHashCode();
}
