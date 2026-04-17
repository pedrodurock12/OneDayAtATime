package com.pedrox.onedayatatime;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.auth.api.signin.*;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.common.SignInButton;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.*;
import com.google.firebase.firestore.FirebaseFirestore;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class LoginActivity extends AppCompatActivity {

    TextInputLayout layoutEmail, layoutSenha;
    TextInputEditText email, senha;
    MaterialButton btnLogin;
    SignInButton btnGoogle;
    TextView btnCriarConta;

    FirebaseAuth mAuth;
    FirebaseFirestore db;
    GoogleSignInClient googleSignInClient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        layoutEmail = findViewById(R.id.layoutEmail);
        layoutSenha = findViewById(R.id.layoutSenha);

        email = findViewById(R.id.email);
        senha = findViewById(R.id.senha);

        btnLogin = findViewById(R.id.btnLogin);
        btnGoogle = findViewById(R.id.btnGoogle);
        btnCriarConta = findViewById(R.id.btnCriarConta);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(
                GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();

        googleSignInClient = GoogleSignIn.getClient(this, gso);

        Toast.makeText(this, getString(R.string.default_web_client_id), Toast.LENGTH_LONG).show();

        btnLogin.setOnClickListener(v -> validarCampos());

        btnGoogle.setOnClickListener(v -> {
            Intent intent = googleSignInClient.getSignInIntent();
            startActivityForResult(intent, 100);
        });

        btnCriarConta.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
    }

    private void validarCampos() {

        String emailStr = email.getText().toString().trim();
        String senhaStr = senha.getText().toString().trim();

        boolean valido = true;

        if (emailStr.isEmpty()) {
            layoutEmail.setError("Digite seu email");
            valido = false;
        } else {
            layoutEmail.setError(null);
        }

        if (senhaStr.length() < 6) {
            layoutSenha.setError("Mínimo 6 caracteres");
            valido = false;
        } else {
            layoutSenha.setError(null);
        }

        if (valido) {
            fazerLogin(emailStr, senhaStr);
        }
    }

    private void fazerLogin(String email, String senha) {

        mAuth.signInWithEmailAndPassword(email, senha)
                .addOnCompleteListener(task -> {

                    if (task.isSuccessful()) {
                        startActivity(new Intent(this, AppRouterActivity.class));
                        finish();
                    } else {
                        Toast.makeText(this, "Erro no login", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 100) {

            Task<GoogleSignInAccount> task =
                    GoogleSignIn.getSignedInAccountFromIntent(data);

            try {
                GoogleSignInAccount account = task.getResult(ApiException.class);
                firebaseAuthWithGoogle(account.getIdToken());

            } catch (Exception e) {
                Toast.makeText(this, e.toString(), Toast.LENGTH_LONG).show();
            }
        }
    }

    private void firebaseAuthWithGoogle(String idToken) {

        AuthCredential credential =
                GoogleAuthProvider.getCredential(idToken, null);

        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(task -> {

                    if (task.isSuccessful()) {

                        String uid = mAuth.getCurrentUser().getUid();
                        String email = mAuth.getCurrentUser().getEmail();

                        db.collection("usuarios").document(uid).get()
                                .addOnSuccessListener(doc -> {

                                    if (!doc.exists()) {

                                        Map<String, Object> user = new HashMap<>();
                                        user.put("email", email);
                                        user.put("streak", 0);
                                        user.put("criadoEm", new Date());

                                        db.collection("usuarios")
                                                .document(uid)
                                                .set(user);
                                    }

                                    startActivity(new Intent(this, AppRouterActivity.class));
                                    finish();
                                });

                    } else {
                        Toast.makeText(this, task.getException().toString(), Toast.LENGTH_LONG).show();
                    }
                });
    }
}