package com.pedrox.onedayatatime;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    TextInputLayout layoutEmail, layoutSenha, layoutConfirmar;
    TextInputEditText email, senha, confirmarSenha;
    MaterialButton btnRegistrar;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        layoutEmail = findViewById(R.id.layoutEmail);
        layoutSenha = findViewById(R.id.layoutSenha);
        layoutConfirmar = findViewById(R.id.layoutConfirmar);

        email = findViewById(R.id.email);
        senha = findViewById(R.id.senha);
        confirmarSenha = findViewById(R.id.confirmarSenha);

        btnRegistrar = findViewById(R.id.btnRegistrar);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        btnRegistrar.setOnClickListener(v -> validarCampos());
    }

    private void validarCampos() {

        String userEmail = email.getText().toString().trim();
        String userSenha = senha.getText().toString().trim();
        String confirmSenha = confirmarSenha.getText().toString().trim();

        boolean valido = true;

        if (userEmail.isEmpty()) {
            layoutEmail.setError("Digite o email");
            valido = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(userEmail).matches()) {
            layoutEmail.setError("Email inválido");
            valido = false;
        } else {
            layoutEmail.setError(null);
        }

        if (userSenha.isEmpty()) {
            layoutSenha.setError("Digite a senha");
            valido = false;
        } else if (userSenha.length() < 6) {
            layoutSenha.setError("Mínimo 6 caracteres");
            valido = false;
        } else {
            layoutSenha.setError(null);
        }

        if (confirmSenha.isEmpty()) {
            layoutConfirmar.setError("Confirme a senha");
            valido = false;
        } else if (!userSenha.equals(confirmSenha)) {
            layoutConfirmar.setError("Senhas não coincidem");
            valido = false;
        } else {
            layoutConfirmar.setError(null);
        }

        if (valido) {
            criarConta(userEmail, userSenha);
        }
    }

    private void criarConta(String email, String senha) {

        mAuth.createUserWithEmailAndPassword(email, senha)
                .addOnCompleteListener(task -> {

                    if (task.isSuccessful()) {

                        String uid = mAuth.getCurrentUser().getUid();

                        Map<String, Object> user = new HashMap<>();
                        user.put("email", email);
                        user.put("criadoEm", new Date());
                        user.put("streak", 0);
                        user.put("lastCheckin", null);

                        db.collection("usuarios")
                                .document(uid)
                                .set(user)
                                .addOnSuccessListener(unused -> {

                                    Toast.makeText(this,
                                            "Conta criada com sucesso! 🎉",
                                            Toast.LENGTH_SHORT).show();

                                    startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
                                    finish();
                                })
                                .addOnFailureListener(e ->
                                        Toast.makeText(this,
                                                "Erro ao salvar dados",
                                                Toast.LENGTH_SHORT).show()
                                );

                    } else {
                        Toast.makeText(this,
                                "Erro: " + task.getException().getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }
}
