package com.example.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;

import com.google.firebase.database.DataSnapshot;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CourseEditUnitTests {
    private final DataSnapshot root = createSnapshot(null, Map.of(
            "Courses", Map.of(
                    "CSCA48", Map.of("Course Name", "Intro II", "prerequisites", Map.of("0", "CSCA08")),
                    "CSCB07", Map.of("Course Name", "Design", "prerequisites", Map.of("0", "CSCA48"))),
            "User Database", Map.of(
                    "s1001", Map.of("Completed Courses", Map.of("CSCA48", true)),
                    "s1002", Map.of("name", "Amara"))));

    private static DataSnapshot createSnapshot(String key, Object value) {
        DataSnapshot snapshot = mock(DataSnapshot.class);
        Map<?, ?> fields = value instanceof Map ? (Map<?, ?>) value : Collections.emptyMap();
        List<DataSnapshot> children = new ArrayList<>();
        fields.forEach((childKey, childValue) -> children.add(createSnapshot((String) childKey, childValue)));
        lenient().when(snapshot.getKey()).thenReturn(key);
        lenient().when(snapshot.getValue()).thenReturn(value);
        lenient().when(snapshot.getChildren()).thenReturn(children);
        lenient().when(snapshot.hasChild(anyString())).thenAnswer(call -> fields.containsKey(call.getArgument(0)));
        lenient().when(snapshot.child(anyString())).thenAnswer(call -> children.stream()
                .filter(child -> child.getKey().equals(call.getArgument(0)))
                .findFirst()
                .orElseGet(() -> createSnapshot(call.getArgument(0), null)));
        return snapshot;
    }

    @Test
    public void sameCodeOnlySavesTheChangedFields() {
        Course_Edit edit = new Course_Edit("CSCA48", "CSCA48");
        assertFalse(edit.isRename());
        assertEquals(Map.of("Courses/CSCA48/Course Name", "New name"),
                edit.createUpdates(root, Map.of("Course Name", "New name")));
    }

    @Test
    public void renameMovesTheCourseAndEverythingThatPointsToIt() {
        Course_Edit edit = new Course_Edit("CSCA48", "CSCA49");
        Map<String, Object> expected = new HashMap<>();
        expected.put("Courses/CSCA48", null);
        expected.put("Courses/CSCA49/Course Name", "New name");
        expected.put("Courses/CSCA49/prerequisites", Map.of("0", "CSCA08"));
        expected.put("Courses/CSCB07/prerequisites/0", "CSCA49");
        expected.put("User Database/s1001/Completed Courses/CSCA48", null);
        expected.put("User Database/s1001/Completed Courses/CSCA49", true);
        assertTrue(edit.isRename());
        assertEquals(expected, edit.createUpdates(root, Map.of("Course Name", "New name")));
    }
}
