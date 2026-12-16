package pl.warcaby.common.model;

import java.util.ArrayList;
import java.util.List;

public class Alphabet {
    public static final List<String> LETTERS = getAlphabetLetters(26);
    public static final List<String> CAPITALS = getAlphabetLetters(26, 'A');

    public static List<String> getAlphabetLetters(int count) {
        return getAlphabetLetters(count, 'A');
    }

    private static List<String> getAlphabetLetters(int count, char firstLetter) {
        List<String> letters = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            letters.add(String.valueOf((char) (firstLetter + i)));
        }
        return letters;
    }
}
