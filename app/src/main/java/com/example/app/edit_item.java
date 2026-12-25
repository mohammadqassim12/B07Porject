package com.example.app;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class edit_item extends AppCompatActivity {

    private TextView submit;
    CheckBox checkFall, checkSummer, checkWinter;

    public void getIncomingIntent(){
        if(getIntent().hasExtra("course_code")) {
            String courseCode = getIntent().getStringExtra("course_code");
            setData(courseCode);
        }
    }

    public void setData(String courseCode) {

        submit = (TextView) findViewById(R.id.edit_submit_course);
        submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String courseCodeInput = ((EditText) findViewById(R.id.edit_courseCodeInput)).getText().toString();
                String courseNameInput = ((EditText) findViewById(R.id.edit_courseNameInput)).getText().toString();
                String coursePrerequisiteInput = ((EditText) findViewById(R.id.edit_prerequisitesInput)).getText().toString();
                List<String> preList = Database_Input.parsePrerequisites(coursePrerequisiteInput);

                checkFall = (CheckBox)findViewById(R.id.checkFall);
                checkWinter = (CheckBox)findViewById(R.id.checkWinter);
                checkSummer = (CheckBox)findViewById(R.id.checkSummer);

                String newCode = courseCodeInput.isEmpty() ? courseCode : courseCodeInput;
                if(!Database_Input.isValidKey(newCode)) {
                    Snackbar.make(v, "Please enter a course code without . # $ [ ] /", 5000).show();
                    return;
                }
                if(!checkFall.isChecked() && !checkSummer.isChecked() && !checkWinter.isChecked()) {
                    Snackbar.make(v, "Please select at least one session", 5000).show();
                    return;
                }

                Map<String, Object> changedFields = new HashMap<>();
                if(!courseNameInput.isEmpty()) {
                    changedFields.put("Course Name", courseNameInput);
                }
                if(!preList.isEmpty()) {
                    changedFields.put("prerequisites", preList);
                }
                Map<String, Object> sessionOffered = new HashMap<>();
                sessionOffered.put("Fall", checkFall.isChecked());
                sessionOffered.put("Winter", checkWinter.isChecked());
                sessionOffered.put("Summer", checkSummer.isChecked());
                changedFields.put("sessionOffered", sessionOffered);

                saveCourse(v, new Course_Edit(courseCode, newCode), newCode, changedFields);
            }
        });
    }

    private void saveCourse(View v, Course_Edit edit, String newCode, Map<String, Object> changedFields) {
        DatabaseReference root = FirebaseDatabase.getInstance().getReference();
        root.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if(edit.isRename() && snapshot.child("Courses").hasChild(newCode)) {
                    Snackbar.make(v, "A course with this code already exists", 5000).show();
                    return;
                }
                root.updateChildren(edit.createUpdates(snapshot, changedFields));
                startActivity(new Intent(edit_item.this, admin_home.class));
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.w("testing", "Failed to read value.", error.toException());
            }
        });
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.edit_item);
        getIncomingIntent();
    }
}