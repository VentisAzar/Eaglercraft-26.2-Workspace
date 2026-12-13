package net.caffeinemc.mods.sodium.client.config.search;

import it.unimi.dsi.fastutil.objects.Object2IntLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2ReferenceMap;
import it.unimi.dsi.fastutil.objects.Object2ReferenceOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import it.unimi.dsi.fastutil.objects.ReferenceLinkedOpenHashSet;
import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import org.jspecify.annotations.NonNull;

public class BigramSearchIndex extends SourceStoringIndex {
   private final Object2ReferenceMap<String, BigramSearchIndex.BigramSources> bigramIndex = new Object2ReferenceOpenHashMap();
   private static final Pattern NON_WORD = Pattern.compile("[\\W_]+", 256);

   public BigramSearchIndex(Runnable registerCallback) {
      super(registerCallback);
   }

   @Override
   public void rebuildIndex() {
      this.bigramIndex.clear();

      for (TextSource source : this.sources) {
         String text = source.getText();
         if (text != null) {
            if (text.isBlank()) {
               throw new IllegalStateException("Text source " + source + " returned blank text");
            }

            text = conditionText(text).trim();
            ObjectIterator var4 = countBigrams(text).object2IntEntrySet().iterator();

            while (var4.hasNext()) {
               Entry<String> entry = (Entry<String>)var4.next();
               String bigram = (String)entry.getKey();
               int count = entry.getIntValue();
               BigramSearchIndex.BigramSources list = (BigramSearchIndex.BigramSources)this.bigramIndex
                  .computeIfAbsent(bigram, k -> new BigramSearchIndex.BigramSources());
               list.counts.add(new BigramSearchIndex.SourceBigramCount(source, count));
            }
         }
      }

      ObjectIterator var9 = this.bigramIndex.values().iterator();

      while (var9.hasNext()) {
         BigramSearchIndex.BigramSources bigramSources = (BigramSearchIndex.BigramSources)var9.next();
         bigramSources.prevalenceInv = (float)this.sources.size() / bigramSources.counts.size();
      }
   }

   private static String conditionText(String text) {
      text = text.toLowerCase(Locale.ROOT);
      return NON_WORD.matcher(text).replaceAll(" ");
   }

   private static @NonNull Object2IntMap<String> countBigrams(String text) {
      int length = text.length();
      Object2IntLinkedOpenHashMap<String> bigramCounts = new Object2IntLinkedOpenHashMap(length + 1);
      addLeadingBigram(text, bigramCounts);
      addInnerBigrams(text, bigramCounts);
      addTrailingBigram(text, length, bigramCounts);
      return bigramCounts;
   }

   private static void addInnerBigrams(String text, Object2IntMap<String> bigramCounts) {
      int length = text.length();

      for (int i = 0; i < length - 1; i++) {
         String bigram = text.substring(i, i + 2);
         bigramCounts.put(bigram, bigramCounts.getInt(bigram) + 1);
      }
   }

   private static void addTrailingBigram(String text, int length, Object2IntLinkedOpenHashMap<String> bigramCounts) {
      String trailingBigram = text.charAt(length - 1) + " ";
      bigramCounts.put(trailingBigram, bigramCounts.getInt(trailingBigram) + 1);
   }

   private static void addLeadingBigram(String text, Object2IntLinkedOpenHashMap<String> bigramCounts) {
      String leadingBigram = " " + text.charAt(0);
      bigramCounts.put(leadingBigram, bigramCounts.getInt(leadingBigram) + 1);
   }

   @Override
   protected SearchQuerySession createQuery() {
      return new BigramSearchIndex.BigramSearchQuerySession();
   }

   private class BigramSearchQuerySession implements SearchQuerySession {
      @Override
      public List<? extends TextSource> getSearchResults(String query) {
         query = BigramSearchIndex.conditionText(query);
         if (query.isEmpty()) {
            return List.of();
         }

         Object2IntLinkedOpenHashMap<String> queryBigrams = new Object2IntLinkedOpenHashMap(query.length());
         BigramSearchIndex.addLeadingBigram(query, queryBigrams);
         BigramSearchIndex.addInnerBigrams(query, queryBigrams);
         float queryBigramTotalInv = 1.0F / (query.length() + 1);
         ReferenceLinkedOpenHashSet<TextSource> scoredSources = new ReferenceLinkedOpenHashSet();
         float maxScore = 0.0F;
         ObjectBidirectionalIterator scoreCutoff = queryBigrams.object2IntEntrySet().iterator();

         while (scoreCutoff.hasNext()) {
            Entry<String> entry = (Entry<String>)scoreCutoff.next();
            String bigram = (String)entry.getKey();
            int queryCount = entry.getIntValue();
            float queryBigramDensity = queryCount * queryBigramTotalInv;
            BigramSearchIndex.BigramSources bigramSources = (BigramSearchIndex.BigramSources)BigramSearchIndex.this.bigramIndex.get(bigram);
            if (bigramSources != null) {
               float prevalenceInv = bigramSources.prevalenceInv;

               for (BigramSearchIndex.SourceBigramCount sourceBigramCount : bigramSources.counts) {
                  TextSource source = sourceBigramCount.source;
                  int sourceCount = sourceBigramCount.count;
                  float score = queryBigramDensity * ((float)Math.log(sourceCount) + 1.0F) * prevalenceInv;
                  if (source.getText().toLowerCase(Locale.ROOT).startsWith(query.trim())) {
                     score *= 3.0F;
                  } else if (source.getText().toLowerCase(Locale.ROOT).contains(query.trim())) {
                     score *= 2.0F;
                  }

                  if (queryCount > sourceCount) {
                     score *= (float)sourceCount / (sourceCount + 2 * (queryCount - sourceCount));
                  }

                  if (scoredSources.add(source)) {
                     source.setScore(score);
                     maxScore = Math.max(maxScore, score);
                  } else {
                     float newScore = source.getScore() + score;
                     source.setScore(newScore);
                     maxScore = Math.max(maxScore, newScore);
                  }
               }
            }
         }

         float scoreCutoffx = maxScore * 0.2F;
         ObjectList<TextSource> results = new ObjectArrayList(scoredSources.size());
         ObjectListIterator var22 = scoredSources.iterator();

         while (var22.hasNext()) {
            TextSource source = (TextSource)var22.next();
            if (source.getScore() >= scoreCutoffx) {
               results.add(source);
            }
         }

         results.sort(Comparator.comparing(TextSource::getScore).reversed());
         if (results.size() > 10) {
            results = results.subList(0, 10);
         }

         return results;
      }
   }

   private static class BigramSources {
      public final List<BigramSearchIndex.SourceBigramCount> counts = new ObjectArrayList();
      public float prevalenceInv;
   }

   private record SourceBigramCount(TextSource source, int count) {
   }
}
