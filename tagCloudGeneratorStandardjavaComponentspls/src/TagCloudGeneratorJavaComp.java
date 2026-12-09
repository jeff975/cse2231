import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import components.simplewriter.SimpleWriter;
import components.sortingmachine.SortingMachine;
import components.sortingmachine.SortingMachine1L;

/**
 * This program inputs a text from a given file and outputs a file containing a
 * generated tag cloud in alphabetical order.
 *
 * @author Brisy Villalobos and Joshua Anderson
 */
public final class TagCloudGeneratorJavaComp {

    /**
     * No argument constructor--private to prevent instantiation.
     */
    private TagCloudGeneratorJavaComp() {
        // no code needed here
        //you sure about that.
    }

    /**
     * Compare {@code key}s in lexicographic order.
     */
    private static final class MapEntryKeyLT
            implements Comparator<Map.Entry<String, Integer>> {
        @Override
        public int compare(Map.Entry<String, Integer> o1, Map.Entry<String, Integer> o2) {
            return o1.getKey().compareToIgnoreCase(o2.getKey());
        }
    }

    /**
     * Compare {@code key}s in numeric order.
     */
    private static final class MapPairValueLT
            implements Comparator<Map.Entry<String, Integer>> {
        @Override
        public int compare(Map.Entry<String, Integer> o1, Map.Entry<String, Integer> o2) {
            //B.V:I changed this to take care of cases where two words have the same count
            int result = o2.getValue().compareTo(o1.getValue()); //B.V: was backwards~ now fixed
            if (result == 0) {
                result = o1.getKey().compareTo(o2.getKey());
            }
            return result;
        }
    }

    /**
     * Creates and returns a set containing all separator characters used to
     * distinguish words in the input text.
     *
     * @return a set of separator characters
     */
    private static HashSet<Character> separatorSet() {
        HashSet<Character> sep = new HashSet<Character>();
        char[] separators = { '\t', '\n', '\r', ',', '.', ':', ';', '-', '_', '!', '?',
                '"', '(', ')', '[', ']', '{', '}', '*', '/', ' ', '`', '|' };
        //B.V~  added more separators
        for (int i = 0; i < separators.length; i++) {
            sep.add(separators[i]);
        }
        return sep;
    }

    /**
     * Returns the next word or separator substring in the given text starting
     * at position i.
     *
     * @param text
     *            the full line of text being processed
     *
     * @param i
     *            the starting index within {@code text}
     *
     * @param separators
     *            the set of separator characters
     *
     * @return the next maximal word or separator substring beginning at
     *         {@code i}
     *
     */
    private static String nextWordOrSeparator(String text, int i,
            HashSet<Character> separators) {
        int j = i;
        boolean isSeparator = separators.contains(text.charAt(i));
        while (j < text.length() && separators.contains(text.charAt(j)) == isSeparator) {
            j++;
        }
        return text.substring(i, j);
    }

    /**
     * Checks if the given number meets the criteria if not reports the error.
     *
     * @param targetNum
     *            the number to check
     *
     * @param input
     *            the input stream
     *
     * @return a valid number
     *
     */
    public static int isValidNum(int targetNum, BufferedReader input) {
        //B.V~simplified

        int validNum = targetNum;
        while (validNum <= 0) {
            System.out.println(
                    "Invalid number. Enter a positive integer less than 65535: ");

            try {
                validNum = input.read();
            } catch (IOException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
        }

        return validNum;
    }

    /**
     * Reads the inputFille and returns a map of words to the number of how many
     * times that word appears.
     *
     * @param inputFile
     *            path to the wordCounter input file
     *
     * @return map containing the word and word count.
     *
     */
    private static Map<String, Integer> wordTracker(BufferedReader inputFile) {
        Map<String, Integer> wordCounter = new HashMap<>();

        HashSet<Character> separators = separatorSet();

        String s = null;
        try {
            s = inputFile.readLine();
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        while (s != null) {
            int i = 0;

            while (i < s.length()) {
                String token = nextWordOrSeparator(s, i, separators);
                if (!separators.contains(token.charAt(0))) {
                    token = token.toLowerCase(); //B.V added
                    if (wordCounter.containsKey(token)) {
                        int count = wordCounter.get(token);
                        wordCounter.replace(token, count + 1);
                    } else {
                        wordCounter.put(token, 1);
                    }
                }
                i += token.length();
            }
            try {
                s = inputFile.readLine();
            } catch (IOException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
        }

        return wordCounter;

    }

    /**
     * Outputs the "opening" tags in the generated HTML file. These are the
     * expected elements generated by this method: <pre>
     *
     * <!DOCTYPE html>
     * <html lang="en">
     * <head>
     *  <title>the name of the input file /title>
     * </head>
     * <body>
     *  <h1> the tag cloud </h1>
     *
     * </pre> Note: pre open & close tags are just for formatting this comment.
     * Method output should not include pre tags.
     *
     * @param inputFile
     *            the file containing the words
     * @param outFile
     *            the output stream
     * @param num
     *            the number of words to generate a tag cloud
     * @updates out.content
     * @ensures out.content = #out.content * [the HTML "opening" tags]
     */
    private static void outputHeader(PrintWriter outputFile, String inputFile, int num) {
        assert inputFile != null : "Violation of: file is not null";

        String title = inputFile;

        outputFile.write("<!DOCTYPE html>\n");
        outputFile.write("<html lang=\"en\">\n");
        outputFile.write("<head>\n");
        outputFile.write(" <title> Top" + num + "words in " + title + "</title>\n");
        outputFile
                .write("<link href=\"https://cse22x1.engineering.osu.edu/2231/assignments"
                        + "/projects/tag-cloud-generator/data/tagcloud.css\""
                        + " rel=\"stylesheet\" type=\"text/css\">\n");
        outputFile.write(
                "<link href=\"tagcloud.css\" rel=\"stylesheet\" type=\"text/css\">\n");
        outputFile.write("</head>\n");
        outputFile.write("<body>\n");
        outputFile.write("<h2> Top " + num + " words in " + title + "</h2>\n");
        outputFile.write("<hr>\n");
        outputFile.write("<div class=\"cdiv\">\n");
        outputFile.write("<p class =\"cbox\">\n");
    }

    /**
     * Selects the N most frequent words and return them sorted alphabetically.
     *
     * @param wordMap
     *            Map containing each word and its occurrence
     * @param n
     *            the number of words to include in tag cloud
     * @return sorting machine containing top N words in alphabetical order
     */
    private static SortingMachine<Map.Entry<String, Integer>> getTopWords(
            Map<String, Integer> wordMap, int n) {

        //TODO
        if (wordMap.hasKey("'")) {
            wordMap.remove("'");
        }

        SortingMachine<Pair<String, Integer>> byCount = new SortingMachine1L<>(
                new MapPairValueLT());

        SortingMachine<Pair<String, Integer>> byWord = new SortingMachine1L<>(
                new MapPairKeyLT());

        while (wordMap.size() > 0) {
            byCount.add(wordMap.removeAny());
        }

        byCount.changeToExtractionMode();

        int limit = Math.min(n, byCount.size());

        for (int i = 0; i < limit; i++) {
            byWord.add(byCount.removeFirst());
        }

        byWord.changeToExtractionMode();

        return byWord;
    }

    /**
     * Finds the font size for a given word in a map. Then adds the font size to
     *
     * @param count
     *            the count of words
     * @param minCount
     *            the amount of time the last word appears
     * @param maxCount
     *            the amount of times the first word appears
     * @return the font size of the word
     */
    private static int fontSize(int count, int minCount, int maxCount) {

        final int minFont = 11;
        final int maxFont = 48;
        int result = 0;

        if (maxCount == minCount) {
            result = maxFont;
        } else {
            result = minFont
                    + ((count - minCount) * (maxFont - minFont)) / (maxCount - minCount);
        }
        return result;

    }

    /**
     * Outputs all words in the tag cloud with font size proportional to their
     * occurrence counts.
     *
     * @param out
     *            output stream
     * @param words
     *            words sorted alphabetically
     * @updates out.content
     * @ensures out.content = #out.content * [tag cloud html]
     */
    private static void outputTagCloud(SimpleWriter out,
            SortingMachine<Pair<String, Integer>> words) {
        SortingMachine<Map.Entry<String, Integer><String, Integer>> temp = new SortingMachine1L<>(
                new MapPairKeyLT());
        int minCount = Integer.MAX_VALUE;
        int maxCount = 0;
        /*
         * Get the min and max values
         */

        while (words.size() > 0) {
            Pair<String, Integer> p = words.removeFirst();
            int count = p.value();

            if (count < minCount) {
                minCount = count;
            }
            if (count > maxCount) {
                maxCount = count;
            }
            temp.add(p);

        }

        temp.changeToExtractionMode();

        while (temp.size() > 0) {
            Pair<String, Integer> p = temp.removeFirst();
            String word = p.key();
            int count = p.value();

            int size = fontSize(count, minCount, maxCount);

            out.println("<span style=\"cursor:default\" " + "class=\"f" + size
                    + "\" title=\"" + count + " occurrences\">" + word + "</span>");
        }
    }

    /**
     * Output the "ending" tags These are the expected elements generated by
     * this method: <pre>
     *
     * @param outputFile
     */
    private static void outputFooter(PrintWriter outputFile) {
        outputFile.write("</p>\n");
        outputFile.write("</div>\n");
        outputFile.write("</body>\n");
        outputFile.write("</html>\n");
    }

    /**
     * Main method.
     *
     * @param args
     *            the command line arguments; unused here
     */
    public static void main(String[] args) {
        BufferedReader input = new BufferedReader(new InputStreamReader(System.in));
        PrintWriter outFile = null;

        String inputFileName;
        String outputFileName;

        /*
         * Input file from user and name of output file.
         */
        System.out.println("Enter a file to generate tag cloud: ");
        inputFileName = input.readLine();

        System.out.println("Enter a name for the output file: ");
        outputFileName = input.readLine();

        //check to see if we can open the given files names
        try {
            input = new BufferedReader(new FileReader(inputFileName));
            outFile = new PrintWriter(new FileWriter(outputFileName));
        } catch (IOException e) {
            System.err.println("Error 1");
        }

        /*
         * Get a number of words included in the generated tag cloud. Check if
         * it is a valid number.
         */
        System.out.println("Enter the number of words to be included in the tag cloud: ");
        int userNumber = 0;
        userNumber = input.read();

        /*
         * Check for invalid input.
         */
        userNumber = isValidNum(userNumber, input);

        //makes the map of all of the words in the file
        //add try catch to this function
        Map<String, Integer> words = wordTracker(input);

        //fix this
        SortingMachine<Pair<String, Integer>> topWords = getTopWords(words, userNumber);

        /*
         * Output generate tag cloud
         */

        outputHeader(outFile, inputFileName, userNumber);
        outputTagCloud(outFile, topWords);
        outputFooter(outFile);

        try {
            input.close();
            outFile.close();
        } catch (IOException e) {
            System.err.println("Error closing file");
        }
    }

}
