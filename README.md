# Assignment 2: Document Similarity using MapReduce

**Name:** Uday Kiran Reddy K.

**Student ID:** 801427329

## Approach and Implementation

### Mapper Design

The Mapper reads the input dataset line by line. The input key is a `LongWritable` representing the byte offset, and the value is a `Text` object containing a single document's ID and its content. To enable pairwise comparisons across the entire dataset, the Mapper is designed to emit a static, constant key (`new Text("1")`) for every input record, passing the original document string as the value. This "Single Reducer" pattern forces the Hadoop framework to route all documents to one Reducer node.

### Reducer Design

The Reducer receives the constant key `"1"` and an `Iterable<Text>` containing all the document strings. It first iterates through these values and caches them in an in-memory `ArrayList`. Next, it utilizes a nested loop yielding an  time complexity to generate every unique document pair. For each pair, it separates the Document ID from the text and calculates the Jaccard Similarity (the intersection of unique words divided by the union of unique words). Finally, it sorts the Document IDs alphabetically for consistent formatting and emits the formatted result string as the key alongside a `NullWritable` value to prevent the framework from appending a default trailing tab character.

### Overall Data Flow

1. **Input Phase:** The text file is read from HDFS line by line.
2. **Map Phase:** The Mapper assigns the identical key `"1"` to every line of text.
3. **Shuffle & Sort:** The Hadoop framework groups all records under the key `"1"`.
4. **Reduce Phase:** A single Reducer receives the grouped data, loads the documents into a list, generates combinations, and computes the mathematically correct Jaccard Similarity for each unique pair.
5. **Output Phase:** The Reducer writes the final formatted strings directly to the designated HDFS output directory.

---

## Setup and Execution

### 1. **Start the Hadoop Cluster**

Run the following command to start the Hadoop cluster:

```bash
docker compose up -d

```

### 2. **Build the Code**

Build the Java code using Maven to generate the executable JAR file:

```bash
mvn clean package

```

### 3. **Copy JAR to Docker Container**

Copy the compiled JAR file to the Hadoop ResourceManager container:

```bash
docker cp target/DocumentSimilarity-0.0.1-SNAPSHOT.jar resourcemanager:/opt/hadoop-3.2.1/share/hadoop/mapreduce/

```

### 4. **Move Dataset to Docker Container**

Copy the dataset to the Hadoop ResourceManager container:

```bash
docker cp shared-folder/input/data/small_dataset.txt resourcemanager:/opt/hadoop-3.2.1/share/hadoop/mapreduce/

```

### 5. **Connect to Docker Container**

Access the Hadoop ResourceManager container:

```bash
docker exec -it resourcemanager /bin/bash

```

Navigate to the Hadoop directory:

```bash
cd /opt/hadoop-3.2.1/share/hadoop/mapreduce/

```

### 6. **Set Up HDFS**

Create a folder in HDFS for the input dataset:

```bash
hadoop fs -mkdir -p /input/data

```

Copy the input dataset to the HDFS folder:

```bash
hadoop fs -put ./small_dataset.txt /input/data/

```

*(Optional: If re-running the job, delete the existing output directory to prevent errors)*

```bash
hadoop fs -rm -r /output1

```

### 7. **Execute the MapReduce Job**

Run the MapReduce job using the correct Driver class and updated JAR name:

```bash
hadoop jar DocumentSimilarity-0.0.1-SNAPSHOT.jar com.example.controller.Controller /input/data/small_dataset.txt /output1

```

### 8. **View the Output**

To view the output of your MapReduce job directly in HDFS, use:

```bash
hadoop fs -cat /output1/*

```

### 9. **Copy Output from HDFS to Local OS**

To copy the output from HDFS to your local machine:

1. Use the following command to copy from HDFS to the container's local file system:
```bash
hadoop fs -get /output1 /opt/hadoop-3.2.1/share/hadoop/mapreduce/

```


2. Exit the Docker container:
```bash
exit 

```


3. Use Docker to copy the extracted output folder from the container to your local Windows machine:
```bash
docker cp resourcemanager:/opt/hadoop-3.2.1/share/hadoop/mapreduce/output1/ shared-folder/output/

```



---

## Challenges and Solutions

**1. Generating Pair-wise Comparisons in MapReduce**

* **Challenge:** The core difficulty was algorithm design. MapReduce inherently processes records in isolation, making cross-comparisons (comparing every document to every other document) challenging without generating a massive Cartesian product during the Map phase.
* **Solution:** For this specific dataset, I implemented a "Single Reducer" pattern. The Mapper emits a constant, static key (e.g., `"1"`) for every parsed document line. This forces the Hadoop framework to shuffle and sort all documents into a single `Iterable` list on one Reducer. The Reducer then loads the documents into an `ArrayList` and utilizes a nested loop to generate unique pairs and calculate the mathematical Jaccard Similarity (Intersection over Union).

**2. Bypassing Default Hadoop Output Formatting**

* **Challenge:** By default, Hadoop's `TextOutputFormat` inserts a tab character `\t` between the Key and Value in the final `part-r-00000` output file. This conflicted with the strict requirement of the Sample Output formatting. Furthermore, due to the parallel nature of the framework, Document IDs could print in reverse order, breaking the requested layout.
* **Solution:** I overcame this implementation detail by concatenating the entire final string (including the similarity calculation) into a single MapReduce `Text` Key, and configuring the job to use `NullWritable` as the output Value class. This cleanly prevented Hadoop from appending trailing tabs. Additionally, I implemented alphabetical sorting logic on the Document IDs within the Reducer before formatting the final string to guarantee consistent, ordered output.

**3. Maven Project Structure and Runtime Executions**

* **Challenge:** During deployment to the Docker container, executing the Hadoop job resulted in a `ClassNotFoundException`. The Java code was written, but the compiled JAR file was missing the target classes.
* **Solution:** This environment issue was resolved by correcting the local repository's directory architecture to strictly adhere to Maven conventions. By nesting the package under `src/main/java/com/example/...`, Maven successfully compiled the driver, mapper, and reducer classes into the target JAR, allowing the Hadoop ResourceManager to successfully execute the job.

---

## Sample Input

**Input from `small_dataset.txt**`

```
Document1 This is a sample document containing words
Document2 Another document that also has words
Document3 Sample text with different words

```

## Sample Output

**Output from `small_dataset.txt**`
*(Note: The assignment's Sample Output utilized dummy values. The Obtained Output below represents the mathematically accurate Jaccard Similarities for the provided strings).*

## Obtained Output

```text
"Document1, Document2 Similarity: 0.18"
"Document1, Document3 Similarity: 0.20"
"Document2, Document3 Similarity: 0.10"

```