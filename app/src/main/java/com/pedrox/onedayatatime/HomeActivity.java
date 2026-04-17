package com.pedrox.onedayatatime;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class HomeActivity extends AppCompatActivity {

    FirebaseAuth mAuth;
    FirebaseFirestore db;

    TextView txtStreak;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        txtStreak = findViewById(R.id.txtStreakBig);

        carregarStreak();
    }

    private void carregarStreak() {

        String uid = mAuth.getCurrentUser().getUid();

        db.collection("usuarios")
                .document(uid)
                .get()
                .addOnSuccessListener(doc -> {

                    Long streak = doc.getLong("streak");

                    if (streak == null) streak = 0L;

                    txtStreak.setText("🔥 " + streak + " dias");
                });
    }
}
