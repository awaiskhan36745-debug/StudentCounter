package com.example.studentcounter;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.Transaction;

import java.util.HashMap;
import java.util.Map;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText nameInput, sectionInput;
    private Button saveButton, viewButton;
    private FirebaseFirestore db;

    // A single counter document coordinates ID allocation across app restarts.
    private static final String COUNTER_PATH = "metadata/studentCounter";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = FirebaseFirestore.getInstance();

        nameInput = findViewById(R.id.editStudentName);
        sectionInput = findViewById(R.id.editSection);
        saveButton = findViewById(R.id.buttonSave);
        viewButton = findViewById(R.id.buttonView);

        saveButton.setOnClickListener(v -> saveStudent());

        viewButton.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, StudentsActivity.class)));
    }

    private void saveStudent() {
        String name = nameInput.getText().toString().trim();
        String section = sectionInput.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            nameInput.setError("Please enter student name");
            nameInput.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(section)) {
            sectionInput.setError("Please enter section");
            sectionInput.requestFocus();
            return;
        }

        saveButton.setEnabled(false);

        DocumentReference counterRef = db.document(COUNTER_PATH);

        db.runTransaction((Transaction.Function<String>) transaction -> {
            com.google.firebase.firestore.DocumentSnapshot counterSnapshot =
                    transaction.get(counterRef);

            // nextNumber means the next ID available to allocate.
            long nextNumber = 1;
            if (counterSnapshot.exists() && counterSnapshot.contains("nextNumber")) {
                Long storedValue = counterSnapshot.getLong("nextNumber");
                if (storedValue != null && storedValue > 0) {
                    nextNumber = storedValue;
                }
            }

            String studentId = String.format(Locale.US, "Student-%02d", nextNumber);

            DocumentReference studentRef = db.collection("students").document(studentId);
            Map<String, Object> student = new HashMap<>();
            student.put("name", name);
            student.put("section", section);

            transaction.set(studentRef, student);

            Map<String, Object> updatedCounter = new HashMap<>();
            updatedCounter.put("nextNumber", nextNumber + 1);
            transaction.set(counterRef, updatedCounter);

            return studentId;
        }).addOnSuccessListener(studentId -> {
            saveButton.setEnabled(true);
            Toast.makeText(this, "Saved successfully: " + studentId,
                    Toast.LENGTH_LONG).show();
            nameInput.setText("");
            sectionInput.setText("");
            nameInput.requestFocus();
        }).addOnFailureListener(e -> {
            saveButton.setEnabled(true);
            Toast.makeText(this, "Could not save student: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        });
    }
}
