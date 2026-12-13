package mezz.jei.modshade.net.mezzdev.suffixtree;

import it.unimi.dsi.fastutil.chars.Char2ObjectMap;
import it.unimi.dsi.fastutil.chars.Char2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.stream.IntStream;
import javax.annotation.Nullable;

class Node<T> extends SubString {
   @Nullable
   private Object data;
   private int dataSize;
   @Nullable
   private Object edges = null;
   @Nullable
   private Node<T> suffix;

   Node(SubString string) {
      super(string);
      this.data = null;
      this.dataSize = 0;
      this.suffix = null;
   }

   public void getData(Consumer<Collection<T>> resultsConsumer) {
      Collection<T> values = this.getDataValues();
      if (!values.isEmpty()) {
         resultsConsumer.accept(values);
      }

      this.forEachEdge(edge -> edge.getData(resultsConsumer));
   }

   void addRef(T value) {
      this.addRef(value, null);
   }

   void addRef(T value, @Nullable List<Node<T>> addedRefNodes) {
      if (!this.contains(value)) {
         this.addValue(value);
         if (addedRefNodes != null) {
            addedRefNodes.add(this);
         }

         for (Node<T> iter = this.suffix; iter != null && !iter.contains(value); iter = iter.suffix) {
            iter.addValue(value);
            if (addedRefNodes != null) {
               addedRefNodes.add(iter);
            }
         }
      }
   }

   void addDirectRefWithoutDuplicateCheck(T value) {
      this.addValue(value);
   }

   boolean removeData(T value) {
      boolean removed = this.removeValue(value);

      for (Node<T> edge : this.edgeValues()) {
         removed |= edge.removeData(value);
      }

      return removed;
   }

   protected boolean contains(T value) {
      if (this.dataSize == 0) {
         return false;
      } else {
         return this.dataSize == 1 ? Objects.equals(this.data, value) : this.getMutableDataValues().contains(value);
      }
   }

   void addEdge(Node<T> edge) {
      char firstChar = edge.charAt(0);
      Object currentEdges = this.edges;
      if (currentEdges == null) {
         this.edges = edge;
      } else if (currentEdges instanceof Node) {
         Node<T> currentSingleEdge = this.singleEdge(currentEdges);
         if (currentSingleEdge.charAt(0) == firstChar) {
            this.edges = edge;
         } else {
            Char2ObjectMap<Node<T>> newEdges = new Char2ObjectOpenHashMap(4);
            newEdges.put(currentSingleEdge.charAt(0), currentSingleEdge);
            newEdges.put(firstChar, edge);
            this.edges = newEdges;
         }
      } else {
         this.edgeMap(currentEdges).put(firstChar, edge);
      }
   }

   @Nullable
   Node<T> getEdge(char ch) {
      Object currentEdges = this.edges;
      if (currentEdges == null) {
         return null;
      } else if (currentEdges instanceof Node) {
         Node<T> currentSingleEdge = this.singleEdge(currentEdges);
         return currentSingleEdge.charAt(0) == ch ? currentSingleEdge : null;
      } else {
         return (Node<T>)this.edgeMap(currentEdges).get(ch);
      }
   }

   @Nullable
   Node<T> getEdge(SubString string) {
      if (string.isEmpty()) {
         return null;
      }

      char ch = string.charAt(0);
      return this.getEdge(ch);
   }

   @Nullable
   Node<T> getSuffix() {
      return this.suffix;
   }

   void setSuffix(Node<T> suffix) {
      this.suffix = suffix;
   }

   protected void addValue(T value) {
      switch (this.dataSize) {
         case 0:
            this.data = value;
            break;
         case 1: {
            List<T> newData = new ArrayList<>(4);
            newData.add(this.getSingleDataValue());
            newData.add(value);
            this.data = newData;
            break;
         }
         case 16: {
            Collection<T> newData = new ReferenceOpenHashSet(17);
            newData.addAll(this.getMutableDataValues());
            newData.add(value);
            this.data = newData;
            break;
         }
         default:
            this.getMutableDataValues().add(value);
      }

      this.dataSize++;
   }

   private boolean removeValue(T value) {
      if (this.dataSize == 0) {
         return false;
      }

      if (this.dataSize == 1) {
         if (!Objects.equals(this.data, value)) {
            return false;
         }

         this.data = null;
         this.dataSize = 0;
         return true;
      } else {
         Collection<T> values = this.getMutableDataValues();
         if (!values.remove(value)) {
            return false;
         }

         this.dataSize--;
         if (this.dataSize == 1) {
            T remainingValue = values.iterator().next();
            values.clear();
            this.data = remainingValue;
         }

         return true;
      }
   }

   private T getSingleDataValue() {
      return (T)this.data;
   }

   private Collection<T> getMutableDataValues() {
      return (Collection<T>)this.data;
   }

   private Collection<T> getDataValues() {
      return switch (this.dataSize) {
         case 0 -> List.of();
         case 1 -> Collections.singleton(this.getSingleDataValue());
         default -> Collections.unmodifiableCollection(this.getMutableDataValues());
      };
   }

   @Override
   public String toString() {
      return "Node: edge: " + super.toString() + " size:" + this.dataSize + " Edges: " + this.edges;
   }

   public IntSummaryStatistics nodeSizeStats() {
      return this.nodeSizes().summaryStatistics();
   }

   private IntStream nodeSizes() {
      return IntStream.concat(IntStream.of(this.dataSize), this.edgeValues().stream().flatMapToInt(Node::nodeSizes));
   }

   public String nodeEdgeStats() {
      IntSummaryStatistics edgeCounts = this.nodeEdgeCounts().summaryStatistics();
      IntSummaryStatistics edgeLengths = this.nodeEdgeLengths().summaryStatistics();
      return "Edge counts: " + edgeCounts + "\nEdge lengths: " + edgeLengths;
   }

   private IntStream nodeEdgeCounts() {
      return IntStream.concat(IntStream.of(this.edgeCount()), this.edgeValues().stream().flatMapToInt(Node::nodeEdgeCounts));
   }

   private IntStream nodeEdgeLengths() {
      return IntStream.concat(this.edgeValues().stream().mapToInt(SubString::length), this.edgeValues().stream().flatMapToInt(Node::nodeEdgeLengths));
   }

   public void printTree(PrintWriter out, boolean includeSuffixLinks) {
      out.println("digraph {");
      out.println("\trankdir = LR;");
      out.println("\tordering = out;");
      out.println("\tedge [arrowsize=0.4,fontsize=10]");
      out.println("\t" + nodeId(this) + " [label=\"\",style=filled,fillcolor=lightgrey,shape=circle,width=.1,height=.1];");
      out.println("//------leaves------");
      this.printLeaves(out);
      out.println("//------internal nodes------");
      this.printInternalNodes(this, out);
      out.println("//------edges------");
      this.printEdges(out);
      if (includeSuffixLinks) {
         out.println("//------suffix links------");
         this.printSLinks(out);
      }

      out.println("}");
   }

   private void printLeaves(PrintWriter out) {
      if (this.edgeCount() == 0) {
         out.println(
            "\t" + nodeId(this) + " [label=\"" + this.getDataValues() + "\",shape=point,style=filled,fillcolor=lightgrey,shape=circle,width=.07,height=.07]"
         );
      } else {
         this.forEachEdge(edge -> edge.printLeaves(out));
      }
   }

   private void printInternalNodes(Node<T> root, PrintWriter out) {
      if (this != root && this.edgeCount() > 0) {
         out.println("\t" + nodeId(this) + " [label=\"" + this.data + "\",style=filled,fillcolor=lightgrey,shape=circle,width=.07,height=.07]");
      }

      this.forEachEdge(edge -> edge.printInternalNodes(root, out));
   }

   private void printEdges(PrintWriter out) {
      for (Node<T> child : this.edgeValues()) {
         out.println("\t" + nodeId(this) + " -> " + nodeId(child) + " [label=\"" + child + "\",weight=10]");
         child.printEdges(out);
      }
   }

   private void printSLinks(PrintWriter out) {
      if (this.suffix != null) {
         out.println("\t" + nodeId(this) + " -> " + nodeId(this.suffix) + " [label=\"\",weight=0,style=dotted]");
      }

      this.forEachEdge(edge -> edge.printSLinks(out));
   }

   private int edgeCount() {
      Object currentEdges = this.edges;
      if (currentEdges == null) {
         return 0;
      } else {
         return currentEdges instanceof Node ? 1 : this.edgeMap(currentEdges).size();
      }
   }

   private Collection<Node<T>> edgeValues() {
      Object currentEdges = this.edges;
      if (currentEdges == null) {
         return List.of();
      } else {
         return (Collection<Node<T>>)(currentEdges instanceof Node ? Collections.singleton(this.singleEdge(currentEdges)) : this.edgeMap(currentEdges).values());
      }
   }

   private void forEachEdge(Consumer<Node<T>> edgeConsumer) {
      Object currentEdges = this.edges;
      if (currentEdges != null) {
         if (currentEdges instanceof Node) {
            edgeConsumer.accept(this.singleEdge(currentEdges));
         } else {
            ObjectIterator var3 = this.edgeMap(currentEdges).values().iterator();

            while (var3.hasNext()) {
               Node<T> edge = (Node<T>)var3.next();
               edgeConsumer.accept(edge);
            }
         }
      }
   }

   private Node<T> singleEdge(Object currentEdges) {
      return (Node<T>)currentEdges;
   }

   private Char2ObjectMap<Node<T>> edgeMap(Object currentEdges) {
      return (Char2ObjectMap<Node<T>>)currentEdges;
   }

   private static <T> String nodeId(Node<T> node) {
      return "node" + Integer.toHexString(node.hashCode()).toUpperCase();
   }
}
