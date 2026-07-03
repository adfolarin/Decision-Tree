# Decision Tree

A decision tree classifier written in Java. Given a table of labelled examples,
it learns a tree of yes/no-style questions that predicts a chosen target
attribute for new, unseen rows.

## What it does

The test data - Training data is a CSV where each column is an attribute and each row is one
example. You pick one column as the **target**. The
tree learns from the other columns by repeatedly splitting the data on the
attribute that best separates the target values, until each branch reaches a
pure (or unsplittable) group. A new row is then classified by following the
questions from the root of the tree down to a leaf.

## How an attribute is chosen

At each split the tree must decide *which* attribute to ask about. That choice
is controlled by the `AttributeSelection` strategy passed in when the dataset is
built:

- ASCENDING_ALPHABETICAL / DESCENDING_ALPHABETICAL — pick attributes by name
  order. Simple but not based on how useful the attribute is.
- RANDOM — pick an attribute at random. Because the tree differs run to run,
  accuracy is usually measured as an average over many runs.
- INFORMATION_GAIN — pick the attribute that most reduces the disorder of the
  target. This is the standard ID3 approach: it asks the most *informative*
  question first, and produces the same tree every time (deterministic).

INFORMATION_GAIN is built on two measures in Dataset:

- **Entropy** — randomness / how mixed the target values are in a group. `0.0` means every
  row shares one target value (pure); the value rises as the split becomes more
  even.
- **Information gain** — the entropy before a split minus the weighted entropy
  of the child groups after it. The higher the gain, the cleaner the split.

## Project layout

```
Decision Tree/
├── src/                     interfaces, enums, and shared utilities
│   ├── AttributeSelection.java   the four split strategies
│   ├── Row.java                  one example (a map of attribute -> value)
│   ├── DecisionTreeCSVParser.java  reads a CSV into a list of Rows
│   ├── DecisionTreeTester.java   runnable: measures accuracy (has main)
│   └── I*.java                   interfaces
├── sol/                     the decision tree implementation
│   ├── Dataset.java              rows + attributes; entropy, gain, splitting
│   ├── TreeGenerator.java        builds the tree recursively
│   ├── AttributeNode.java        an internal question node
│   ├── DecisionLeaf.java         a leaf holding a final answer
│   ├── ValueEdge.java            a branch for one attribute value
│   └── BasicDatasetTest.java     JUnit tests (no main)
├── lib/                     required JARs (commons-csv, junit, hamcrest)
└── data/
    └── songs/               sample dataset predicting "isPopular"
        ├── training.csv
        └── testing.csv
```

## How to run

All paths are **relative**, so run every command from inside the
`Decision Tree` folder (the one that contains `data/`).

```
cd "Decision Tree"
CP="lib/commons-csv-1.8.jar:lib/junit-4.13.2.jar:lib/hamcrest-core-1.3.jar"
```

On Windows use `;` instead of `:` as the classpath separator.

Compile everything into a `build/` folder:

```bash
javac -cp "$CP" -d build src/*.java sol/*.java
```

Run the accuracy tester (this file has a `main`):

```bash
java -cp "build:$CP" src.DecisionTreeTester
```

Run the unit tests (JUnit is launched via its runner, since tests have no
`main`):

```bash
java -cp "build:$CP" org.junit.runner.JUnitCore sol.BasicDatasetTest
```

Passing tests print a row of dots and `OK (10 tests)`.

### Choosing the strategy

`DecisionTreeTester.makeDataset` decides which `AttributeSelection` the datasets
use. Change that argument to `AttributeSelection.INFORMATION_GAIN` to run the
tree with information gain, or `AttributeSelection.RANDOM` for random splits.