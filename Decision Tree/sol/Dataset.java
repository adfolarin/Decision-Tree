package sol;

import java.util.*;
import java.util.Random;

import src.AttributeSelection;
import src.IDataset;
import src.Row;

/**
 * A class representing a training dataset for the decision tree
 */
public class Dataset  implements IDataset {
    private List<String> attributeList;
    private List<Row> dataObjects;
    private AttributeSelection selectionType;

    /**
     * Constructor for a Dataset object
     *
     * @param attributeList      - a list of attributes
     * @param dataObjects        -  a list of rows
     * @param attributeSelection - an enum for which way to select attributes
     **/
    public Dataset(List<String> attributeList, List<Row> dataObjects, AttributeSelection attributeSelection) {

        this.attributeList = attributeList;
        this.dataObjects = dataObjects;
        this.selectionType = attributeSelection;
    }

    /**
     * Size Method
     * returns the size of a list of rows
     **/
    @Override
    public int size() {
        return this.dataObjects.size();
    }

    /**
     * Method to get default target of each dataset
     *
     * @param targetatt - attribute to get default value of
     *                  returns a string
     **/
    public String getDefault(String targetatt) {
        List<Dataset> test = this.splitData(targetatt);
        int counter = 0;
        String defaultValue = null;
        for (Dataset d : test) {
            if (d.size() > counter) {
                counter = d.size();
                defaultValue = d.getValue(targetatt);
            }
        }
        return defaultValue;
    }

    /**
     * Method to remove attribute from a list
     *
     * @param attr      - attribute to be removed
     *Returns a list of string with removed attribute
    /**
     * Helper for Split data
     *
     * @param attr attribute to check
     *             Returns list of strings of rows with that specific attribute
     **/
    private List<String> getAllValues(String attr) {
        List<String> stringlist = new ArrayList<>();
        String checkloc;
        for (Row row : this.dataObjects) {
            checkloc = row.getAttributeValue(attr);
            if (!stringlist.contains(checkloc)) {
                stringlist.add(checkloc);
            }
        }
        return stringlist;
    }

    /**
     * Helper to get first row attribute value
     *
     * @param init - attribute type
     *             Returns string of the value
     **/
    public String getValue(String init) {
        return this.dataObjects.get(0).getAttributeValue(init);
    }

    /**
     * Method that partitions the dataset on a specific attribute
     *
     * @param attribute - attribute to split on
     *                  Returns dataset which is like a subset of possible values in that attribute
     **/
    public List<Dataset> splitData(String attribute) {
        List<Dataset> subset = new ArrayList<>();
        List<String> lesslist = new ArrayList<>(this.attributeList);
        lesslist.remove(attribute);
        for (String st : this.getAllValues(attribute)) {
            List<Row> data = new ArrayList<>();
            for (Row r : this.dataObjects) {
                if (r.getAttributeValue(attribute).equals(st)) {
                    ;
                    data.add(r);
                }
            }
            Dataset fin = new Dataset(lesslist, data, this.selectionType);
            subset.add(fin);
        }
        return subset;
    }

    /**
     * Method that checks if attribute values of all the rows are the same for an input attribute type
     *
     * @param attributeValue - String of the attribute type to check
     *                       Returns Boolean
     **/
    public boolean isSameAttribute(String attributeValue) {
        String value = this.dataObjects.get(0).getAttributeValue(attributeValue);
        for (Row r : this.dataObjects) {
            if (!r.getAttributeValue(attributeValue).equals(value)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Method that determines whether there are exists at least one type of attributes in the data set
     *
     * @return Boolean indicating if attributeList is empty
     */
    public boolean isAttributeListEmpty() {
        return (this.attributeList.isEmpty());
    }

    /**
     * Method that creates a random search criteria
     */
    private int getRandom() {
        Random random = new Random();
        int rand = 0;
        int rando = this.attributeList.size();

        rand = random.nextInt(rando);

        return rand;
    }

    /**
     * Method that gets Attribute List
     */
    public List<String> getAttributeList() {
        return this.attributeList;
    }


    /**
     * Null Method to get DataObjects
     */
    @Override
    public List<Row> getDataObjects() {
        return this.dataObjects;
    }

    /**
     * Null Method to get Attribute Selection
     */
    @Override
    public AttributeSelection getSelectionType() {
        return this.selectionType;
    }

    /**
     * Measures how "mixed" the target attribute's values are across this dataset.
     * Returns 0.0 when every row shares one target value (perfectly pure) and
     * approaches its maximum as the values become evenly split.
     *
     * @param targetAttribute - the attribute whose disorder we are measuring
     * @return the entropy of the target attribute, in bits (log base 2)
     */
    public double entropy(String targetAttribute) {
        int total = this.size();
        if (total == 0) {
            return 0.0;
        }
        double entropy = 0.0;
        // splitData groups the rows by target value, so each group's size
        // is the count of one label. proportion p = groupSize / total.
        for (Dataset group : this.splitData(targetAttribute)) {
            double p = (double) group.size() / total;
            if (p > 0) {
                entropy -= p * (Math.log(p) / Math.log(2));
            }
        }
        return entropy;
    }

    /**
     * Measures how much splitting on splitAttribute reduces the disorder of the
     * target attribute. A higher value means the split separates the target
     * values more cleanly, so it is a more useful question to ask.
     *
     * @param splitAttribute  - the attribute we are considering splitting on
     * @param targetAttribute - the attribute we are ultimately trying to predict
     * @return the information gain: entropy before the split minus the weighted
     *         entropy after it
     */
    public double informationGain(String splitAttribute, String targetAttribute) {
        int total = this.size();
        if (total == 0) {
            return 0.0;
        }
        // Disorder remaining after we split, weighting each child group by its
        // share of the rows (a group with more rows counts for more).
        double weightedChildEntropy = 0.0;
        for (Dataset child : this.splitData(splitAttribute)) {
            double weight = (double) child.size() / total;
            weightedChildEntropy += weight * child.entropy(targetAttribute);
        }
        return this.entropy(targetAttribute) - weightedChildEntropy;
    }

    /**
     * Chooses which attribute to split on, according to this dataset's
     * selection strategy. The target attribute is only needed by the
     * INFORMATION_GAIN strategy; the others ignore it.
     *
     * @param targetAttribute - the attribute the tree is trying to predict
     * @return the name of the attribute to split on
     */
    public String getAttributeToSplitOn(String targetAttribute) {
        switch (this.selectionType) {
            case ASCENDING_ALPHABETICAL -> {
                return this.attributeList.stream().sorted().toList().get(0);
            }
            case DESCENDING_ALPHABETICAL -> {
                return this.attributeList.stream().sorted().toList()
                        .get(this.attributeList.size() - 1);
            }
            case RANDOM -> {
                return this.attributeList.get(this.getRandom());
            }
            case INFORMATION_GAIN -> {
                String bestAttribute = null;
                double bestGain = -1.0;
                // Sorted so ties always break the same way -> deterministic tree.
                for (String attribute : this.attributeList.stream().sorted().toList()) {
                    double gain = this.informationGain(attribute, targetAttribute);
                    if (gain > bestGain) {
                        bestGain = gain;
                        bestAttribute = attribute;
                    }
                }
                return bestAttribute;
            }
        }
        throw new RuntimeException("Non-Exhaustive Switch Case");
    }
}