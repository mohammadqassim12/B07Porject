package com.example.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

public class DatabaseInputUnitTests {
    @Test
    public void ordinaryCodeIsAValidKey() {
        assertTrue(Database_Input.isValidKey("CSCB07"));
    }

    @Test
    public void emptyTextIsNotAValidKey() {
        assertFalse(Database_Input.isValidKey(""));
    }

    @Test
    public void forbiddenCharactersAreNotValidInAKey() {
        for (String character : Arrays.asList(".", "#", "$", "[", "]", "/")) {
            assertFalse(character, Database_Input.isValidKey("CSC" + character + "B07"));
        }
    }

    @Test
    public void prerequisitesAreTrimmedAndListedOnce() {
        assertEquals(Arrays.asList("CSCA08", "CSCA48"), Database_Input.parsePrerequisites("CSCA08, CSCA48 ,,CSCA08"));
    }

    @Test
    public void blankTextHasNoPrerequisites() {
        assertEquals(Collections.emptyList(), Database_Input.parsePrerequisites(""));
        assertEquals(Collections.emptyList(), Database_Input.parsePrerequisites(" , "));
    }
}
