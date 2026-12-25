package com.example.app;

import java.util.ArrayList;
import java.util.List;

public class Database_Input {
    private static final String FORBIDDEN_KEY_CHARACTERS = ".*[.#$\\[\\]/\\p{Cntrl}].*";

    //Firebase throws an exception when a key contains one of these characters
    public static boolean isValidKey(String key) {
        return !key.isEmpty() && !key.matches(FORBIDDEN_KEY_CHARACTERS);
    }

    public static List<String> parsePrerequisites(String input) {
        List<String> prerequisites = new ArrayList<>();
        for (String part : input.split(",")) {
            String prerequisite = part.trim();
            if (!prerequisite.isEmpty() && !prerequisites.contains(prerequisite)) {
                prerequisites.add(prerequisite);
            }
        }
        return prerequisites;
    }
}
