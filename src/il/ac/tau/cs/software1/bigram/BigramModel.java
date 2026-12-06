package il.ac.tau.cs.software1.bigram;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Array;
import java.util.Arrays;
import java.util.Locale;

import java.io.BufferedWriter;
import java.io.FilterWriter;
import java.io.File;
public class BigramModel {
    public static final int MAX_VOCABULARY_SIZE = 14500;
    public static final String VOC_FILE_SUFFIX = ".voc";
    public static final String COUNTS_FILE_SUFFIX = ".counts";
    public static final String SOME_NUM = "some_num";
    public static final int ELEMENT_NOT_FOUND = -1;

    String[] mVocabulary;
    int[][] mBigramCounts;

    // DO NOT CHANGE THIS !!!
    public void initModel(String fileName) throws IOException {
        mVocabulary = buildVocabularyIndex(fileName);
        mBigramCounts = buildCountsArray(fileName, mVocabulary);
    }

    ///////////////////////////////////////////////////////////////////////////
    // Helper methods - already implemented for you. Use them!
    ///////////////////////////////////////////////////////////////////////////

    /*
     * Converts a single token (a whitespace-free piece of text from the file)
     * into the form in which it is stored in the vocabulary:
     *   - a token with at least one English letter  -> the token in lowercase
     *   - a token made only of digits (an integer)  -> SOME_NUM
     *   - anything else is not a legal word         -> null
     *
     * @pre: token != null
     */
    public static String normalizeWord(String token) {
        boolean hasLetter = false;
        boolean allDigits = !token.isEmpty();
        for (int i = 0; i < token.length(); i++) {
            char c = token.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')) {
                hasLetter = true;
            }
            if (c < '0' || c > '9') {
                allDigits = false;
            }
        }
        if (hasLetter) {
            return token.toLowerCase(Locale.ROOT);
        }
        if (allDigits) {
            return SOME_NUM;
        }
        return null;
    }

    /*
     * @pre: vocabulary != null
     * @post: $ret = the index of word in vocabulary, or ELEMENT_NOT_FOUND if
     * word is null or does not appear in it
     */
    public static int findIndex(String[] vocabulary, String word) {
        if (word == null) {
            return ELEMENT_NOT_FOUND;
        }
        for (int i = 0; i < vocabulary.length; i++) {
            if (word.equals(vocabulary[i])) {
                return i;
            }
        }
        return ELEMENT_NOT_FOUND;
    }

    ///////////////////////////////////////////////////////////////////////////
    // Questions 1 - 5: implement these
    ///////////////////////////////////////////////////////////////////////////

    /*
     * @post: mVocabulary = prev(mVocabulary)
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public String[] buildVocabularyIndex(String fileName) throws IOException { // Question 1
        String[] vocabulary=new String[MAX_VOCABULARY_SIZE];
        BufferedReader reader=new BufferedReader(new FileReader(fileName));
        String line;
        int arrSize=0;
        while((line=reader.readLine())!=null && arrSize<MAX_VOCABULARY_SIZE){
            String[] words=line.trim().split("\\s+");
            for (int i=0 ; i<words.length && arrSize<MAX_VOCABULARY_SIZE; i++){

            String word=normalizeWord(words[i]);
            if (word==null){
                continue;
            }
            if(findIndex(vocabulary, word)==ELEMENT_NOT_FOUND){
                vocabulary[arrSize]=word;
                arrSize++;
            }

        }


        }
         reader.close();
           return Arrays.copyOf(vocabulary, arrSize);

    }

    /*
     * @post: mVocabulary = prev(mVocabulary)
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public int[][] buildCountsArray(String fileName, String[] vocabulary) throws IOException { // Question 2
        int [][]counts=new int[vocabulary.length][vocabulary.length];
        BufferedReader reader=new BufferedReader(new FileReader(fileName));
           String line;
        while((line=reader.readLine())!=null ){
            String[] words=line.trim().split("\\s+");
            for (int i=0 ; i<words.length-1; i++){


            String word1=normalizeWord(words[i]);
            String word2=normalizeWord(words[i+1]);
            if (word1==null || word2==null){
                continue;
            }
            int indx1=findIndex(vocabulary, word1);
            int indx2=findIndex(vocabulary, word2);
            
            if(indx1!=ELEMENT_NOT_FOUND && indx2!=ELEMENT_NOT_FOUND){
            counts[indx1][indx2]++;
            }
        }
    }
    reader.close();
        return counts;
    }

    /*
     * @pre: the method initModel was called (the language model is initialized)
     * @pre: fileName is a legal file path
     */
    public void saveModel(String fileName) throws IOException { // Question 3
        File tofile1=new File(fileName+ VOC_FILE_SUFFIX);
        BufferedWriter bufferedWriter=new BufferedWriter(new FileWriter(tofile1));
        bufferedWriter.write(mVocabulary.length+" words"+ System.lineSeparator());
        for (int i=0;i<mVocabulary.length;i++){
            bufferedWriter.write(i+","+mVocabulary[i] + System.lineSeparator());
        }
        bufferedWriter.close();


          File tofile2=new File(fileName+ COUNTS_FILE_SUFFIX);
        BufferedWriter bufferedWriter2=new BufferedWriter(new FileWriter(tofile2));
        for (int i=0;i<mVocabulary.length;i++){
            for (int j=0;j<mVocabulary.length;j++){
                if (mBigramCounts[i][j]!=0){
                    bufferedWriter2.write(i+","+j+":"+mBigramCounts[i][j] + System.lineSeparator());

                }
        }
    }
        bufferedWriter2.close();
        
    }

    /*
     * @pre: fileName is a legal file path
     */
    public void loadModel(String fileName) throws IOException { // Question 4
        File fromFile1=new File(fileName+VOC_FILE_SUFFIX);
        BufferedReader reader=new BufferedReader(new FileReader(fromFile1));
        String line=reader.readLine();
        String[] words=line.split(" ");
        int length=Integer.parseInt(words[0]);
        String[] vocabulary=new String[length];
        int [][]counts=new int[length][length];
        while((line=reader.readLine())!=null ){
            String[] components=line.split(",",2);

            int indx=Integer.parseInt(components[0]);
            vocabulary[indx]=components[1];

        }
        reader.close();
        mVocabulary=vocabulary;

        File fromFile2=new File(fileName+COUNTS_FILE_SUFFIX);
        BufferedReader reader2=new BufferedReader(new FileReader(fromFile2));
        String line2;
        while((line2=reader2.readLine())!=null ){
            String[] components2=line2.split("[,:]");
            int indx1=Integer.parseInt(components2[0]);
            int indx2=Integer.parseInt(components2[1]);
            int val=Integer.parseInt(components2[2]);
            counts[indx1][indx2]=val;

        }
        reader2.close();
        mBigramCounts=counts;


    }

    /*
     * @pre: sentence is in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @pre: each two words in the sentence are separated with a single space
     * @post: if sentence is probable, according to the model, $ret = true, else, $ret = false
     */
    public boolean isLegalSentence(String sentence) { // Question 5
        if (sentence.isEmpty()){
            return true;
        }
        String[] words=sentence.split(" ");
        if (words.length==1){
            return getWordIndex(words[0])!=ELEMENT_NOT_FOUND;
        }
        for (int i=0;i<words.length-1;i++){
            if(getBigramCount(words[i], words[i+1])==0){
                return false;
            }

        }
        return true;
    }

    ///////////////////////////////////////////////////////////////////////////
    // Queries on the model - already implemented for you.
    // They start working once Questions 1 - 2 are done.
    ///////////////////////////////////////////////////////////////////////////

    /*
     * @pre: word is in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = -1 if word is not in vocabulary, otherwise $ret = the index of word in vocabulary
     */
    public int getWordIndex(String word) {
        return findIndex(mVocabulary, word);
    }

    /*
     * @pre: word1, word2 are in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = the count for the bigram <word1, word2>. if one of the words does not
     * exist in the vocabulary, $ret = 0
     */
    public int getBigramCount(String word1, String word2) {
        int index1 = getWordIndex(word1);
        int index2 = getWordIndex(word2);
        if (index1 == ELEMENT_NOT_FOUND || index2 == ELEMENT_NOT_FOUND) {
            return 0;
        }
        return mBigramCounts[index1][index2];
    }

    /*
     * @pre: word is in lowercase, and is in mVocabulary
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = the word with the lowest vocabulary index that appears most frequently after word
     * (if a bigram starting with word was never seen, $ret will be null)
     */
    public String getMostFrequentProceeding(String word) {
        int[] row = mBigramCounts[getWordIndex(word)];
        int best = ELEMENT_NOT_FOUND;
        for (int i = 0; i < row.length; i++) {
            if (row[i] > 0 && (best == ELEMENT_NOT_FOUND || row[i] > row[best])) {
                best = i;
            }
        }
        return best == ELEMENT_NOT_FOUND ? null : mVocabulary[best];
    }

    /*
     * @pre: arr1.length = arr2.length
     * @post: if arr1 or arr2 are only filled with zeros, $ret = -1, otherwise calculates CosineSim
     */
    public static double calcCosineSim(int[] arr1, int[] arr2) {
        double dot = 0;
        double norm1 = 0;
        double norm2 = 0;
        for (int i = 0; i < arr1.length; i++) {
            dot += (double) arr1[i] * arr2[i];
            norm1 += (double) arr1[i] * arr1[i];
            norm2 += (double) arr2[i] * arr2[i];
        }
        if (norm1 == 0 || norm2 == 0) {
            return -1;
        }
        return dot / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }

    /*
     * @pre: word is in vocabulary
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = w implies that w is the word with the largest cosineSimilarity(vector for word, vector for w)
     * among all the other words in vocabulary (the lowest index wins a tie)
     */
    public String getClosestWord(String word) {
        int wordIndex = getWordIndex(word);
        int best = ELEMENT_NOT_FOUND;
        double bestSim = 0;
        for (int i = 0; i < mVocabulary.length; i++) {
            if (i == wordIndex) {
                continue;
            }
            double sim = calcCosineSim(mBigramCounts[wordIndex], mBigramCounts[i]);
            if (best == ELEMENT_NOT_FOUND || sim > bestSim) {
                best = i;
                bestSim = sim;
            }
        }
        // A vocabulary with a single word: the closest word is the word itself
        return best == ELEMENT_NOT_FOUND ? word : mVocabulary[best];
    }
}
