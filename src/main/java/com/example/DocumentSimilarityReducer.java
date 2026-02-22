package com.example.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.apache.hadoop.io.NullWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Reducer;

public class DocumentSimilarityReducer extends Reducer<Text, Text, Text, NullWritable> {

    @Override
    protected void reduce(Text key, Iterable<Text> values, Context context) throws IOException, InterruptedException {
        List<String> documents = new ArrayList<>();

        // 1. Collect all documents into memory
        for (Text val : values) {
            documents.add(val.toString());
        }

        // 2. Generate unique pairs using a nested loop
        for (int i = 0; i < documents.size(); i++) {
            for (int j = i + 1; j < documents.size(); j++) {
                String doc1Line = documents.get(i);
                String doc2Line = documents.get(j);

                // Split at the first space to separate DocumentID from the actual text
                String[] doc1Parts = doc1Line.split("\\s+", 2);
                String[] doc2Parts = doc2Line.split("\\s+", 2);

                if (doc1Parts.length < 2 || doc2Parts.length < 2) continue;

                String doc1Id = doc1Parts[0];
                String doc2Id = doc2Parts[0];

                // Ensure Document IDs are always printed in alphabetical order (e.g., Document1 before Document2)
                if (doc1Id.compareTo(doc2Id) > 0) {
                    String temp = doc1Id; 
                    doc1Id = doc2Id; 
                    doc2Id = temp;
                }

                // 3. Calculate similarity (case-insensitive)
                // Note: Jaccard similarity is symmetric, so the order of the text doesn't matter
                double similarity = calculateJaccardSimilarity(
                    doc1Parts[1].toLowerCase(), 
                    doc2Parts[1].toLowerCase()
                );

                // 4. Format exactly like the sample output
                String resultStr = String.format("\"%s, %s Similarity: %.2f\"", doc1Id, doc2Id, similarity);
                
                // Write out the formatted string as the Key, and Null as the Value
                context.write(new Text(resultStr), NullWritable.get());
            }
        }
    }

    // Helper method to calculate Jaccard Similarity (Intersection over Union)
    private double calculateJaccardSimilarity(String text1, String text2) {
        String[] words1 = text1.split("\\W+");
        String[] words2 = text2.split("\\W+");

        Set<String> set1 = new HashSet<>();
        for (String w : words1) {
            if (!w.isEmpty()) set1.add(w);
        }

        Set<String> set2 = new HashSet<>();
        for (String w : words2) {
            if (!w.isEmpty()) set2.add(w);
        }

        Set<String> intersection = new HashSet<>(set1);
        intersection.retainAll(set2);

        Set<String> union = new HashSet<>(set1);
        union.addAll(set2);

        if (union.isEmpty()) return 0.0;

        return (double) intersection.size() / union.size();
    }
}