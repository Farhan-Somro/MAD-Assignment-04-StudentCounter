package edu.uol.studentcounter;

import android.app.Activity;
import android.os.Bundle;
import android.widget.*;
import com.google.firebase.FirebaseApp;
import com.google.firebase.firestore.DocumentSnapshot;
import java.util.ArrayList;

public class MainActivity extends Activity {
    private EditText name, section;
    private Button save, view;
    private TextView status;
    private ArrayAdapter<String> rows;
    private StudentStore store;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.main);
        name = findViewById(R.id.name);
        section = findViewById(R.id.section);
        save = findViewById(R.id.save);
        view = findViewById(R.id.view);
        status = findViewById(R.id.status);
        ListView list = findViewById(R.id.list);
        rows = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, new ArrayList<>());
        list.setAdapter(rows);
        if (FirebaseApp.initializeApp(this) != null) store = new StudentStore();
        ready();
        save.setOnClickListener(v -> saveStudent());
        view.setOnClickListener(v -> showStudents());
    }

    private boolean ready() {
        if (store != null) return true;
        status.setText("Add app/google-services.json and rebuild to connect Firebase.");
        return false;
    }

    private void busy(boolean active) {
        save.setEnabled(!active);
        view.setEnabled(!active);
        name.setEnabled(!active);
        section.setEnabled(!active);
    }

    private void saveStudent() {
        String n = name.getText().toString().trim();
        String s = section.getText().toString().trim();
        if (n.isEmpty() || s.isEmpty()) {
            EditText missing = n.isEmpty() ? name : section;
            missing.requestFocus();
            missing.setError(n.isEmpty() ? "Enter the student name" : "Enter the section");
            status.setText("Name and section are required.");
            return;
        }
        if (!ready()) return;
        busy(true);
        status.setText("Saving...");
        store.save(n,s).addOnCompleteListener(task -> {
            busy(false);
            if (task.isSuccessful()) {
                name.setText("");
                section.setText("");
                rows.clear();
                status.setText("Saved " + task.getResult() + ". Tap View Students to refresh.");
            } else status.setText("Save failed. Check your connection and Firestore permissions.");
        });
    }

    private void showStudents() {
        if (!ready()) return;
        busy(true);
        rows.clear();
        status.setText("Loading students...");
        store.all().addOnCompleteListener(task -> {
            busy(false);
            if (!task.isSuccessful()) {
                status.setText("Cannot load students. Check your connection and Firestore permissions.");
                return;
            }
            for (DocumentSnapshot student : task.getResult()) {
                rows.add(student.getId() + "   |   Section " + student.getString("section")
                         + "\n" + student.getString("name"));
            }
            status.setText(rows.isEmpty() ? "No students saved yet." : "Students displayed: " + rows.getCount());
        });
    }
}
