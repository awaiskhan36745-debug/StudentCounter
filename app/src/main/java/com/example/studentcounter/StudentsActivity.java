package com.example.studentcounter;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class StudentsActivity extends AppCompatActivity {

    private ListView studentsList;
    private TextView emptyMessage;
    private ArrayAdapter<String> adapter;
    private final List<String> rows = new ArrayList<>();
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_students);

        db = FirebaseFirestore.getInstance();
        studentsList = findViewById(R.id.listStudents);
        emptyMessage = findViewById(R.id.textEmpty);

        adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, rows);
        studentsList.setAdapter(adapter);

        loadStudents();
    }

    private void loadStudents() {
        emptyMessage.setVisibility(View.VISIBLE);
        emptyMessage.setText("Loading students...");

        db.collection("students")
                .orderBy(com.google.firebase.firestore.FieldPath.documentId())
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    rows.clear();

                    for (DocumentSnapshot document : querySnapshot.getDocuments()) {
                        String name = document.getString("name");
                        String section = document.getString("section");

                        rows.add("Document ID: " + document.getId()
                                + "\nName: " + (name == null ? "" : name)
                                + "\nSection: " + (section == null ? "" : section));
                    }

                    adapter.notifyDataSetChanged();

                    if (rows.isEmpty()) {
                        emptyMessage.setText("No student records found.");
                        emptyMessage.setVisibility(View.VISIBLE);
                    } else {
                        emptyMessage.setVisibility(View.GONE);
                    }
                })
                .addOnFailureListener(e -> {
                    emptyMessage.setText("Unable to load students.");
                    emptyMessage.setVisibility(View.VISIBLE);
                    Toast.makeText(this, "Read failed: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    private String Query_DOCUMENT_ID() {
        return com.google.firebase.firestore.FieldPath.documentId().toString();
    }
}
