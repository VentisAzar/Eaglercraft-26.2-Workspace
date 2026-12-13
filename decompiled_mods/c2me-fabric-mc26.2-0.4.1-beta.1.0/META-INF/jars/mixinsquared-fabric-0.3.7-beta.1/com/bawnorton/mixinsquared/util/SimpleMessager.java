package com.bawnorton.mixinsquared.util;

import javax.annotation.processing.Messager;
import javax.lang.model.element.AnnotationMirror;
import javax.lang.model.element.AnnotationValue;
import javax.lang.model.element.Element;
import javax.tools.Diagnostic.Kind;

public class SimpleMessager implements Messager {
   @Override
   public void printMessage(Kind kind, CharSequence msg) {
      this.printMessage(kind, msg, null, null);
   }

   @Override
   public void printMessage(Kind kind, CharSequence msg, Element element) {
      this.printMessage(kind, msg, element, null);
   }

   @Override
   public void printMessage(Kind kind, CharSequence msg, Element element, AnnotationMirror annotationMirror) {
      this.printMessage(kind, msg, element, annotationMirror, null);
   }

   @Override
   public void printMessage(Kind kind, CharSequence msg, Element element, AnnotationMirror annotationMirror, AnnotationValue annotationValue) {
      System.out.printf("[%s] %s%n", kind.name(), msg);
   }
}
