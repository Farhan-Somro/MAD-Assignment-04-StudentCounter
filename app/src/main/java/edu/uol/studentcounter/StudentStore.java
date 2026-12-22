package edu.uol.studentcounter;

import com.google.firebase.firestore.*;
import com.google.android.gms.tasks.Task;
import java.util.*;

final class StudentStore {
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private final CollectionReference students = db.collection("students");
    private final DocumentReference counter = db.document("counters/students");

    Task<String> save(String name, String section) {
        return db.runTransaction(tx -> {
            DocumentSnapshot state = tx.get(counter);
            long next = state.exists() ? Objects.requireNonNull(state.getLong("next")) : 1L;
            if (next < 1 || next == Long.MAX_VALUE) throw new IllegalStateException("Invalid counter");
            String id = String.format(Locale.US, "Student-%02d", next);
            DocumentReference record = students.document(id);
            if (tx.get(record).exists()) throw new IllegalStateException("ID already exists");
            Map<String,Object> data = new HashMap<>();
            data.put("name", name);
            data.put("section", section);
            data.put("number", next);
            tx.set(record, data);
            tx.set(counter, Collections.singletonMap("next", next + 1));
            return id;
        });
    }

    Task<QuerySnapshot> all() {
        return students.orderBy("number").get(Source.SERVER);
    }
}
