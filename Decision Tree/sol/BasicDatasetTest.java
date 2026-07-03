package sol;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import src.AttributeSelection;
import src.DecisionTreeCSVParser;
import src.Row;

import java.util.ArrayList;
import java.util.List;

/**
 * Basic tests for the decision tree, trained on the songs dataset.
 * The training data encodes the rule:
 *   isPopular = Yes  if genre is Pop, OR genre is Rock and tempo is Fast
 *   isPopular = No   otherwise
 */
public class BasicDatasetTest {

    private static final String TRAINING_PATH = "data/songs/training.csv";
    private static final String TARGET = "isPopular";

    /** Tolerance for comparing floating-point (double) results. */
    private static final double DELTA = 0.0001;

    private TreeGenerator generator;

    /**
     * Builds a new decision tree from the songs training data before each test.
     */
    @Before
    public void buildTreeForTest() {
        List<Row> rows = DecisionTreeCSVParser.parse(TRAINING_PATH);
        List<String> attributes = new ArrayList<>(rows.get(0).getAttributes());
        Dataset training =
                new Dataset(attributes, rows, AttributeSelection.ASCENDING_ALPHABETICAL);
        this.generator = new TreeGenerator();
        this.generator.generateTree(training, TARGET);
    }

    /** Helper: loads the songs training data into a Dataset with the given strategy. */
    private Dataset songsDataset(AttributeSelection selection) {
        List<Row> rows = DecisionTreeCSVParser.parse(TRAINING_PATH);
        List<String> attributes = new ArrayList<>(rows.get(0).getAttributes());
        return new Dataset(attributes, rows, selection);
    }

    /** A Pop song should be classified as popular, regardless of its other features. */
    @Test
    public void testPopSongIsPopular() {
        Row song = new Row("test: pop song");
        song.setAttributeValue("genre", "Pop");
        song.setAttributeValue("tempo", "Slow");
        song.setAttributeValue("hasVocals", "No");
        Assert.assertEquals("Yes", this.generator.getDecision(song));
    }

    /** A fast Rock song should be classified as popular. */
    @Test
    public void testFastRockIsPopular() {
        Row song = new Row("test: fast rock");
        song.setAttributeValue("genre", "Rock");
        song.setAttributeValue("tempo", "Fast");
        song.setAttributeValue("hasVocals", "No");
        Assert.assertEquals("Yes", this.generator.getDecision(song));
    }

    /** A slow Rock song should be classified as not popular. */
    @Test
    public void testSlowRockIsNotPopular() {
        Row song = new Row("test: slow rock");
        song.setAttributeValue("genre", "Rock");
        song.setAttributeValue("tempo", "Slow");
        song.setAttributeValue("hasVocals", "Yes");
        Assert.assertEquals("No", this.generator.getDecision(song));
    }

    /** A Jazz song should be classified as not popular. */
    @Test
    public void testJazzIsNotPopular() {
        Row song = new Row("test: jazz");
        song.setAttributeValue("genre", "Jazz");
        song.setAttributeValue("tempo", "Fast");
        song.setAttributeValue("hasVocals", "Yes");
        Assert.assertEquals("No", this.generator.getDecision(song));
    }

    // --- entropy tests ---

    /** The songs data is a perfectly even 6 Yes / 6 No split, so entropy is 1.0 bit. */
    @Test
    public void testEntropyOfEvenSplitIsOne() {
        Dataset data = this.songsDataset(AttributeSelection.INFORMATION_GAIN);
        Assert.assertEquals(1.0, data.entropy(TARGET), DELTA);
    }

    /** A group where every row shares the target value has zero disorder. */
    @Test
    public void testEntropyOfPureGroupIsZero() {
        List<Row> rows = DecisionTreeCSVParser.parse(TRAINING_PATH);
        List<Row> popOnly = new ArrayList<>();
        for (Row r : rows) {
            if (r.getAttributeValue("genre").equals("Pop")) {  // all Pop songs are popular
                popOnly.add(r);
            }
        }
        List<String> attributes = new ArrayList<>(popOnly.get(0).getAttributes());
        Dataset pure = new Dataset(attributes, popOnly, AttributeSelection.INFORMATION_GAIN);
        Assert.assertEquals(0.0, pure.entropy(TARGET), DELTA);
    }

    // --- information gain tests ---

    /** Splitting on genre yields two pure children and one mixed one: gain = 0.6667. */
    @Test
    public void testInformationGainOfGenre() {
        Dataset data = this.songsDataset(AttributeSelection.INFORMATION_GAIN);
        Assert.assertEquals(0.6667, data.informationGain("genre", TARGET), DELTA);
    }

    /** hasVocals leaves both children evenly split, so it removes no disorder. */
    @Test
    public void testInformationGainOfVocalsIsZero() {
        Dataset data = this.songsDataset(AttributeSelection.INFORMATION_GAIN);
        Assert.assertEquals(0.0, data.informationGain("hasVocals", TARGET), DELTA);
    }

    /** Genre is strictly more informative than either other attribute. */
    @Test
    public void testGenreIsMostInformative() {
        Dataset data = this.songsDataset(AttributeSelection.INFORMATION_GAIN);
        double genre = data.informationGain("genre", TARGET);
        Assert.assertTrue(genre > data.informationGain("tempo", TARGET));
        Assert.assertTrue(genre > data.informationGain("hasVocals", TARGET));
    }

    /** With INFORMATION_GAIN, the tree splits on genre first (target removed, as in training). */
    @Test
    public void testInformationGainSelectsGenre() {
        List<Row> rows = DecisionTreeCSVParser.parse(TRAINING_PATH);
        List<String> attributes = new ArrayList<>(rows.get(0).getAttributes());
        attributes.remove(TARGET);  // the tree never splits on the answer itself
        Dataset data = new Dataset(attributes, rows, AttributeSelection.INFORMATION_GAIN);
        Assert.assertEquals("genre", data.getAttributeToSplitOn(TARGET));
    }
}