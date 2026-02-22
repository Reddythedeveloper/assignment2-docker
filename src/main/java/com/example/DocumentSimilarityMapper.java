package com.example.controller;

import java.io.IOException;
import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;

public class DocumentSimilarityMapper extends Mapper<LongWritable, Text, Text, Text> {
    // Constant key to route all records to a single reducer
    private final static Text ONE_KEY = new Text("1");

    @Override
    protected void map(LongWritable key, Text value, Context context) throws IOException, InterruptedException {
        // Output: Key="1", Value="Document1 This is a sample..."
        context.write(ONE_KEY, value);
    }
}