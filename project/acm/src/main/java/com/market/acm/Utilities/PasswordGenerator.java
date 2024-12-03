package com.market.acm.Utilities;

import java.io.*;
import java.util.*;

public class PasswordGenerator {

    private static final Map<Character, List<String>> mapper = new HashMap<>();
    private static final Random random = new Random();

    static {
        mapper.put('a', Arrays.asList("A", "a", "@", "4"));
        mapper.put('b', Arrays.asList("B", "b", "8"));
        mapper.put('c', Arrays.asList("C", "c"));
        mapper.put('d', Arrays.asList("D", "d"));
        mapper.put('e', Arrays.asList("E", "e", "3"));
        mapper.put('f', Arrays.asList("F", "f"));
        mapper.put('g', Arrays.asList("G", "g", "6"));
        mapper.put('h', Arrays.asList("H", "h", "#"));
        mapper.put('i', Arrays.asList("I", "i", "1", "!"));
        mapper.put('j', Arrays.asList("J", "j"));
        mapper.put('k', Arrays.asList("K", "k"));
        mapper.put('l', Arrays.asList("L", "l", "1"));
        mapper.put('m', Arrays.asList("M", "m"));
        mapper.put('n', Arrays.asList("N", "n"));
        mapper.put('o', Arrays.asList("O", "o", "0"));
        mapper.put('p', Arrays.asList("P", "p"));
        mapper.put('q', Arrays.asList("Q", "q", "9"));
        mapper.put('r', Arrays.asList("R", "r"));
        mapper.put('s', Arrays.asList("S", "s", "5", "$"));
        mapper.put('t', Arrays.asList("T", "t", "7"));
        mapper.put('u', Arrays.asList("U", "u"));
        mapper.put('v', Arrays.asList("V", "v"));
        mapper.put('w', Arrays.asList("W", "w"));
        mapper.put('x', Arrays.asList("X", "x"));
        mapper.put('y', Arrays.asList("Y", "y"));
        mapper.put('z', Arrays.asList("Z", "z", "2"));
    }

    public static String generatePassword() {
        StringBuilder password = new StringBuilder();
        List<String> wordsList = new ArrayList<>();
        try {
            int wordListNumber = random.nextInt(1, 25);
            FileReader fileReader = new FileReader("project/acm/src/main/java/com/market/acm/Utilities/Wordlists/wordlist_" + wordListNumber + ".txt");
            BufferedReader bufferedReader = new BufferedReader(fileReader);

            String line;
            while ((line = bufferedReader.readLine()) != null) {
                wordsList.add(line.trim());
            }
            bufferedReader.close();
            fileReader.close();
        } catch (IOException exception) {
            System.err.println(exception.getMessage());
            return "";
        }
        int passowrdLength = 16;
        while (password.length() < passowrdLength) {
            password.append(wordsList.get(random.nextInt(wordsList.size())));
        }

        password.setLength(passowrdLength);

        StringBuilder shuffledPassword = new StringBuilder();
        for (int i = 0; i < password.length(); i++) {
            char ch = password.charAt(i);
            List<String> replacements = mapper.get(ch);
            String replacement = replacements.get(random.nextInt(replacements.size()));
            shuffledPassword.append(replacement);
        }

        return "ACM@" + shuffledPassword.toString();
    }
}
