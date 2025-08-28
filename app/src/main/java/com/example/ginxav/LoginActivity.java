package com.example.ginxav;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class LoginActivity extends AppCompatActivity {

    private EditText emailEditTextLogin, passwordEditTextLogin;
    private TextInputLayout emailInputLayoutLogin, passwordInputLayoutLogin;
    private TextView forgotPasswordLink;
    private ImageButton googleSignInButton, facebookSignInButton;

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        emailEditTextLogin = findViewById(R.id.emailEditTextLogin);
        passwordEditTextLogin = findViewById(R.id.passwordEditTextLogin);
        emailInputLayoutLogin = findViewById(R.id.emailInputLayoutLogin);
        passwordInputLayoutLogin = findViewById(R.id.passwordInputLayoutLogin);

        TextView registerLink = findViewById(R.id.registerLink);
        forgotPasswordLink = findViewById(R.id.forgotPasswordLink);
        Button loginButton = findViewById(R.id.loginButton);
        googleSignInButton = findViewById(R.id.googleSignInButton);
        facebookSignInButton = findViewById(R.id.facebookSignInButton);

        mAuth = FirebaseAuth.getInstance();

        registerLink.setOnClickListener(v -> startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));

        loginButton.setOnClickListener(v -> loginUser());

        forgotPasswordLink.setOnClickListener(v -> Toast.makeText(LoginActivity.this, "Funcionalidade Esqueceu a Senha em breve!", Toast.LENGTH_SHORT).show());
    }

    private void loginUser() {
        emailInputLayoutLogin.setError(null);
        passwordInputLayoutLogin.setError(null);

        String email = emailEditTextLogin.getText().toString().trim();
        String password = passwordEditTextLogin.getText().toString().trim();

        boolean isValid = true;

        if (TextUtils.isEmpty(email)) {
            emailInputLayoutLogin.setError("Email é obrigatório");
            isValid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailInputLayoutLogin.setError("Insira um email válido");
            isValid = false;
        }

        if (TextUtils.isEmpty(password)) {
            passwordInputLayoutLogin.setError("Senha é obrigatória");
            isValid = false;
        }

        if (!isValid) return;

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        Toast.makeText(LoginActivity.this, "Login bem-sucedido!", Toast.LENGTH_LONG).show();
                        startActivity(new Intent(LoginActivity.this, Menu_Activity.class));
                        finish();
                    } else {
                        Toast.makeText(LoginActivity.this, "Falha no login: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }
}
