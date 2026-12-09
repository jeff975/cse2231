import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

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
            int result = o2.getValue().compareTo(o1.getValue());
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

        int validNum = targetNum;
        final int max = 65535;
        while (validNum <= 0 || validNum >= max) {
            System.out.println(
                    "Invalid number. Enter a positive integer less than 65535: ");

            try {
                validNum = Integer.parseInt(input.readLine());
            } catch (NumberFormatException e) {
                validNum = -1;
                System.out.println("Please enter a valid integer.");
            } catch (IOException e) {
                System.err.println("Error reading input.");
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
            System.err.println("Error reading input file.");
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
                System.err.println("Error reading input file.");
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
     * @param outputFile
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
        outputFile.write(" <title> Top " + num + " words in " + title + "</title>\n");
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
     * @return list containing top N words in alphabetical order
     */
    private static List<Map.Entry<String, Integer>> getTopWords(
            Map<String, Integer> wordMap, int n) {

        List<Map.Entry<String, Integer>> entries = new ArrayList<>(wordMap.entrySet());
        
        wordMap.remove("'");

        /*
         * Sort by count first(highest to lowest)
         */
        entries.sort(new MapPairValueLT());

        /*
         * Copy only the top N entries
         */
        int limit = Math.min(n, entries.size());

        List<Map.Entry<String, Integer>> topWords = new ArrayList<>();

        for (int i = 0; i < limit; i++) {
            topWords.add(entries.get(i));
        }
        /*
         * Sort the selected words alphebtically
         */
        topWords.sort(new MapEntryKeyLT());

        return topWords;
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
    private static void outputTagCloud(PrintWriter out,
            List<Map.Entry<String, Integer>> words) {

        int minCount = Integer.MAX_VALUE;
        int maxCount = Integer.MIN_VALUE;

        /*
         * Get the min and max values
         */
        for (Map.Entry<String, Integer> entry : words) {

            int count = entry.getValue();

            if (count < minCount) {
                minCount = count;
            }
            if (count > maxCount) {
                maxCount = count;
            }
        }

        /*
         * output each word
         */
        for (Map.Entry<String, Integer> entry : words) {

            String word = entry.getKey();
            int count = entry.getValue();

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
        /*
         * Initialize variables
         */
        BufferedReader console = new BufferedReader(new InputStreamReader(System.in));
        BufferedReader inputFile = null;
        PrintWriter outFile = null;

        try {

            /*
             * Get file names from user
             */
            System.out.print("Enter a file to generate tag cloud: ");
            String inputFileName = console.readLine();

            System.out.print("Enter a name for the output file: ");
            String outputFileName = console.readLine();

            /*
             * open files
             */
            inputFile = new BufferedReader(new FileReader(inputFileName));
            outFile = new PrintWriter(new FileWriter(outputFileName));
            
            System.out.print("Enter the number of words to be included in the tag: ");
            int userNumber = Integer.parseInt(console.readLine());
            userNumber = isValidNum(userNumber, console);

            /*
             * Build word map.
             */
            Map<String, Integer> words = wordTracker(inputFile);
            
            /*
             * Get top N words
             */
            List<Map.Entry<String, Integer>> topWords = getTopWords(words, userNumber);
            

            /*
             * Generate output file.
             */
            outputHeader(outFile, inputFileName, userNumber);
            outputTagCloud(outFile, topWords);
            outputFooter(outFile);
            System.out.print("Tag cloud successfully generated.");
        } catch (IOException e) {

            System.err.println("Error: unable to read or write one of the files.");

        } catch (NumberFormatException e) {
            System.err.println("Error: number of words must be a valid integer.");

        } finally {
            try {
                if (inputFile != null) {
                    inputFile.close();
                }
            } catch (IOException e) {
                System.err.println("Error: closing input file");
            }

            if (outFile != null) {
                outFile.close();
            }
            try {
                console.close();
            } catch (IOException e) {
                System.err.println("Error: closing concole input.");
            }
        }
    }
}
