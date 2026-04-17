package com.pedrox.onedayatatime;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class CheckinActivity extends AppCompatActivity {

    TextInputEditText editText;
    MaterialButton btnSalvar;

    FirebaseAuth mAuth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkin);

        editText = findViewById(R.id.editSentimento);
        btnSalvar = findViewById(R.id.btnSalvar);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        btnSalvar.setOnClickListener(v -> salvar());
    }

    private void salvar() {

        String texto = editText.getText().toString();
        String uid = mAuth.getCurrentUser().getUid();

        db.collection("usuarios").document(uid)
                .get()
                .addOnSuccessListener(doc -> {

                    Date last = doc.getDate("lastCheckin");
                    Long streak = doc.getLong("streak");

                    if (streak == null) streak = 0L;

                    Date hoje = new Date();

                    int diff = diferencaDias(last, hoje);

                    if (diff == 0) {
                        Toast.makeText(this, "Já fez hoje", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (diff == 1) streak++;
                    else streak = 1L;

                    Map<String, Object> update = new HashMap<>();
                    update.put("streak", streak);
                    update.put("lastCheckin", hoje);
                    update.put("totalCheckins", FieldValue.increment(1));

                    db.collection("usuarios")
                            .document(uid)
                            .set(update, com.google.firebase.firestore.SetOptions.merge())
                            .addOnSuccessListener(unused -> {

                                Toast.makeText(this,
                                        "Check-in salvo!",
                                        Toast.LENGTH_SHORT).show();

                                startActivity(new Intent(this, HomeActivity.class));
                                finish();
                            });
                });
    }

    private int diferencaDias(Date d1, Date d2) {

        if (d1 == null) return 999;

        Calendar c1 = Calendar.getInstance();
        Calendar c2 = Calendar.getInstance();

        c1.setTime(d1);
        c2.setTime(d2);

        c1.set(Calendar.HOUR_OF_DAY, 0);
        c1.set(Calendar.MINUTE, 0);
        c1.set(Calendar.SECOND, 0);

        c2.set(Calendar.HOUR_OF_DAY, 0);
        c2.set(Calendar.MINUTE, 0);
        c2.set(Calendar.SECOND, 0);

        return (int) ((c2.getTimeInMillis() - c1.getTimeInMillis())
                / (1000 * 60 * 60 * 24));
    }
}
