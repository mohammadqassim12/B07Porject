package com.example.app;

import com.google.firebase.database.DataSnapshot;

import java.util.HashMap;
import java.util.Map;

public class Course_Edit {
    private final String oldCode;
    private final String newCode;

    public Course_Edit(String oldCode, String newCode) {
        this.oldCode = oldCode;
        this.newCode = newCode;
    }

    public boolean isRename() {
        return !oldCode.equals(newCode);
    }

    //Every path that has to change, so the edit is saved completely or not at all
    public Map<String, Object> createUpdates(DataSnapshot root, Map<String, Object> changedFields) {
        Map<String, Object> updates = new HashMap<>();
        for (Map.Entry<String, Object> field : changedFields.entrySet()) {
            updates.put("Courses/" + newCode + "/" + field.getKey(), field.getValue());
        }
        if (isRename()) {
            addUnchangedFields(updates, root.child("Courses").child(oldCode), changedFields);
            updates.put("Courses/" + oldCode, null);
            renamePrerequisites(updates, root.child("Courses"));
            renameCompletedCourses(updates, root.child("User Database"));
        }
        return updates;
    }

    private void addUnchangedFields(Map<String, Object> updates, DataSnapshot course, Map<String, Object> changedFields) {
        for (DataSnapshot field : course.getChildren()) {
            if (!changedFields.containsKey(field.getKey())) {
                updates.put("Courses/" + newCode + "/" + field.getKey(), field.getValue());
            }
        }
    }

    private void renamePrerequisites(Map<String, Object> updates, DataSnapshot courses) {
        for (DataSnapshot course : courses.getChildren()) {
            if (course.getKey().equals(oldCode)) {
                continue;
            }
            for (DataSnapshot prerequisite : course.child("prerequisites").getChildren()) {
                if (oldCode.equals(prerequisite.getValue())) {
                    updates.put("Courses/" + course.getKey() + "/prerequisites/" + prerequisite.getKey(), newCode);
                }
            }
        }
    }

    private void renameCompletedCourses(Map<String, Object> updates, DataSnapshot users) {
        for (DataSnapshot user : users.getChildren()) {
            if (user.child("Completed Courses").hasChild(oldCode)) {
                String completedCourses = "User Database/" + user.getKey() + "/Completed Courses/";
                updates.put(completedCourses + oldCode, null);
                updates.put(completedCourses + newCode, true);
            }
        }
    }
}
