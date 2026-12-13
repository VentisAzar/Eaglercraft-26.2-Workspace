package mezz.jei.modshade.net.mezzdev.suffixtree;

import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import javax.annotation.Nullable;

public class GeneralizedSuffixTree<T> {
   private static final Object SEEN_KEY = new Object();
   private final RootNode<T> root = new RootNode<>();
   private Node<T> activeLeaf = this.root;
   private final GeneralizedSuffixTree.ActivePoint<T> activePointResult = new GeneralizedSuffixTree.ActivePoint<>();
   private final GeneralizedSuffixTree.ActivePoint<T> canonizeResult = new GeneralizedSuffixTree.ActivePoint<>();
   private final GeneralizedSuffixTree.SplitResult<T> splitResult = new GeneralizedSuffixTree.SplitResult<>();
   private final Map<String, Object> refNodesByKey = new HashMap<>();

   public void getSearchResults(String word, Consumer<Collection<T>> resultsConsumer) {
      Objects.requireNonNull(word, "word");
      Objects.requireNonNull(resultsConsumer, "resultsConsumer");
      Node<T> currentNode = this.root;
      SubString wordSubString = new SubString(word);

      while (!wordSubString.isEmpty()) {
         Node<T> currentEdge = currentNode.getEdge(wordSubString);
         if (currentEdge == null) {
            return;
         }

         int lenToMatch = Math.min(wordSubString.length(), currentEdge.length());
         if (!currentEdge.startsWith(wordSubString, lenToMatch)) {
            return;
         }

         currentNode = currentEdge;
         if (lenToMatch == wordSubString.length()) {
            currentNode.getData(resultsConsumer);
            return;
         }

         wordSubString = wordSubString.subSequence(lenToMatch);
      }
   }

   public Set<T> getSearchResults(String word) {
      Set<T> results = Collections.newSetFromMap(new IdentityHashMap<>());
      this.getSearchResults(word, results::addAll);
      return results;
   }

   public void getAllElements(Consumer<Collection<T>> resultsConsumer) {
      Objects.requireNonNull(resultsConsumer, "resultsConsumer");
      this.root.getData(resultsConsumer);
   }

   public Set<T> getAllElements() {
      Set<T> results = Collections.newSetFromMap(new IdentityHashMap<>());
      this.getAllElements(results::addAll);
      return results;
   }

   public void put(String key, T value) {
      Objects.requireNonNull(key, "key");
      Objects.requireNonNull(value, "value");
      if (!key.isEmpty()) {
         this.putIntoTree(key, value);
      }
   }

   public boolean remove(String key, T value) {
      Objects.requireNonNull(key, "key");
      Objects.requireNonNull(value, "value");
      if (key.isEmpty()) {
         return false;
      }

      boolean removed = false;
      SubString keyString = new SubString(key);

      for (int i = 0; i < keyString.length(); i++) {
         removed |= this.removeData(keyString.subSequence(i), value);
      }

      return removed;
   }

   private void putIntoTree(String key, T value) {
      Object keyState = this.refNodesByKey.get(key);
      if (keyState instanceof Node[]) {
         Node<T>[] cachedRefNodes = cachedRefNodes(keyState);
         if (cachedRefNodes.length != 0) {
            if (!cachedRefNodes[0].contains(value)) {
               for (Node<T> cachedRefNode : cachedRefNodes) {
                  cachedRefNode.addDirectRefWithoutDuplicateCheck(value);
               }
            }
         }
      } else {
         boolean repeatedKey = keyState == SEEN_KEY;
         List<Node<T>> addedRefNodes = repeatedKey ? new ArrayList<>() : null;
         this.activeLeaf = this.root;
         Node<T> s = this.root;
         SubString keyString = new SubString(key);
         SubString text = keyString.shorten(keyString.length());
         SubString rest = new SubString(keyString);

         for (int i = 0; i < keyString.length(); i++) {
            rest.setTrustedRange(key, i, keyString.length() - i);
            this.update(s, text, keyString.charAt(i), rest, value, addedRefNodes, this.activePointResult);
            s = this.activePointResult.node;
            text = this.activePointResult.string;
         }

         if (null == this.activeLeaf.getSuffix() && this.activeLeaf != this.root && this.activeLeaf != s) {
            this.activeLeaf.setSuffix(s);
         }

         if (addedRefNodes != null && !addedRefNodes.isEmpty()) {
            this.refNodesByKey.put(key, addedRefNodes.toArray(Node[]::new));
         } else {
            this.refNodesByKey.put(key, SEEN_KEY);
         }
      }
   }

   private boolean removeData(SubString wordSubString, T value) {
      Node<T> currentNode = this.root;

      while (!wordSubString.isEmpty()) {
         Node<T> currentEdge = currentNode.getEdge(wordSubString);
         if (currentEdge == null) {
            return false;
         }

         int lenToMatch = Math.min(wordSubString.length(), currentEdge.length());
         if (!currentEdge.startsWith(wordSubString, lenToMatch)) {
            return false;
         }

         currentNode = currentEdge;
         if (lenToMatch == wordSubString.length()) {
            return currentNode.removeData(value);
         }

         wordSubString = wordSubString.subSequence(lenToMatch);
      }

      return false;
   }

   private static <T> void testAndSplit(
      Node<T> startNode,
      SubString searchString,
      char t,
      SubString remainder,
      T value,
      @Nullable List<Node<T>> addedRefNodes,
      GeneralizedSuffixTree.SplitResult<T> result,
      GeneralizedSuffixTree.ActivePoint<T> canonizeResult
   ) {
      assert !remainder.isEmpty();
      assert remainder.charAt(0) == t;
      canonize(startNode, searchString, canonizeResult);
      startNode = canonizeResult.node;
      searchString = canonizeResult.string;
      if (!searchString.isEmpty()) {
         Node<T> g = startNode.getEdge(searchString);
         assert g != null;
         if (g.length() > searchString.length() && g.charAt(searchString.length()) == t) {
            result.set(true, startNode);
         } else {
            Node<T> newNode = splitNode(startNode, g, searchString);
            result.set(false, newNode);
         }
      } else {
         Node<T> e = startNode.getEdge(remainder);
         if (e == null) {
            result.set(false, startNode);
         } else if (e.startsWith(remainder)) {
            if (e.length() == remainder.length()) {
               e.addRef(value, addedRefNodes);
               result.set(true, startNode);
            } else {
               Node<T> newNode = splitNode(startNode, e, remainder);
               newNode.addRef(value, addedRefNodes);
               result.set(false, startNode);
            }
         } else {
            result.set(true, startNode);
         }
      }
   }

   private static <T> Node<T> splitNode(Node<T> s, Node<T> e, SubString splitFirstPart) {
      assert e == s.getEdge(splitFirstPart);
      assert e.startsWith(splitFirstPart);
      assert e.length() > splitFirstPart.length();
      SubString splitSecondPart = e.subSequence(splitFirstPart.length());
      Node<T> r = new Node<>(splitFirstPart);
      s.addEdge(r);
      e.set(splitSecondPart);
      r.addEdge(e);
      return r;
   }

   private static <T> void canonize(Node<T> s, SubString input, GeneralizedSuffixTree.ActivePoint<T> result) {
      Node<T> currentNode = s;
      SubString remainder = input;

      while (!remainder.isEmpty()) {
         Node<T> nextEdge = currentNode.getEdge(remainder);
         if (nextEdge == null || !remainder.startsWith(nextEdge)) {
            break;
         }

         currentNode = nextEdge;
         remainder = remainder.subSequence(nextEdge.length());
      }

      result.set(currentNode, remainder);
   }

   private void update(
      Node<T> s,
      SubString stringPart,
      char newChar,
      SubString rest,
      T value,
      @Nullable List<Node<T>> addedRefNodes,
      GeneralizedSuffixTree.ActivePoint<T> result
   ) {
      assert !rest.isEmpty();
      assert rest.charAt(0) == newChar;
      SubString k = stringPart.extend(newChar);
      Node<T> oldRoot = this.root;
      testAndSplit(s, stringPart, newChar, rest, value, addedRefNodes, this.splitResult, this.canonizeResult);
      Node<T> r = this.splitResult.node;

      for (boolean endpoint = this.splitResult.endpoint; !endpoint; r = this.splitResult.node) {
         Node<T> tempEdge = r.getEdge(newChar);
         Node<T> leaf;
         if (tempEdge != null) {
            leaf = tempEdge;
         } else {
            leaf = new Node<>(rest);
            leaf.addRef(value, addedRefNodes);
            r.addEdge(leaf);
         }

         if (this.activeLeaf != this.root) {
            this.activeLeaf.setSuffix(leaf);
         }

         this.activeLeaf = leaf;
         if (oldRoot != this.root) {
            oldRoot.setSuffix(r);
         }

         oldRoot = r;
         if (null == s.getSuffix()) {
            assert this.root == s;
            k = k.subSequence(1);
         } else {
            char nextChar = k.charAt(k.length() - 1);
            canonize(s.getSuffix(), k.shorten(1), this.canonizeResult);
            s = this.canonizeResult.node;
            k = this.canonizeResult.string.extend(nextChar);
         }

         testAndSplit(s, k.shorten(1), newChar, rest, value, addedRefNodes, this.splitResult, this.canonizeResult);
         endpoint = this.splitResult.endpoint;
      }

      if (oldRoot != this.root) {
         oldRoot.setSuffix(r);
      }

      canonize(s, k, result);
   }

   private static <T> Node<T>[] cachedRefNodes(Object keyState) {
      return (Node<T>[])keyState;
   }

   public String statistics() {
      return "GeneralizedSuffixTree:\nNode size stats: \n" + this.root.nodeSizeStats() + "\nNode edge stats: \n" + this.root.nodeEdgeStats();
   }

   public void printTree(PrintWriter out, boolean includeSuffixLinks) {
      this.root.printTree(out, includeSuffixLinks);
   }

   private static final class ActivePoint<T> {
      private Node<T> node;
      private SubString string;

      private void set(Node<T> node, SubString string) {
         this.node = node;
         this.string = string;
      }
   }

   private static final class SplitResult<T> {
      private boolean endpoint;
      private Node<T> node;

      private void set(boolean endpoint, Node<T> node) {
         this.endpoint = endpoint;
         this.node = node;
      }
   }
}
