package com.example.ginxav;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;

public class RegisterActivity extends AppCompatActivity {

    private ImageView profileImageView;
    private ActivityResultLauncher<Intent> imagePickerLauncher;
    private Uri selectedImageUri;

    private EditText fullNameEditText, emailEditTextRegister, passwordEditTextRegister, confirmPasswordEditText;
    private TextInputLayout fullNameInputLayout, emailInputLayoutRegister, passwordInputLayoutRegister, confirmPasswordInputLayout;

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        profileImageView = findViewById(R.id.profileImageView);
        Button registerButton = findViewById(R.id.registerButton);
        TextView loginLink = findViewById(R.id.loginLinkFromRegister);

        fullNameEditText = findViewById(R.id.fullNameEditText);
        emailEditTextRegister = findViewById(R.id.emailEditTextRegister);
        passwordEditTextRegister = findViewById(R.id.passwordEditTextRegister);
        confirmPasswordEditText = findViewById(R.id.confirmPasswordEditText);

        fullNameInputLayout = findViewById(R.id.fullNameInputLayout);
        emailInputLayoutRegister = findViewById(R.id.emailInputLayoutRegister);
        passwordInputLayoutRegister = findViewById(R.id.passwordInputLayoutRegister);
        confirmPasswordInputLayout = findViewById(R.id.confirmPasswordInputLayout);

        mAuth = FirebaseAuth.getInstance();

        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        selectedImageUri = result.getData().getData();
                        profileImageView.setImageURI(selectedImageUri);
                    }
                }
        );

        profileImageView.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            imagePickerLauncher.launch(intent);
        });

        loginLink.setOnClickListener(v -> {
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        });

        registerButton.setOnClickListener(v -> validateAndRegisterUser());
    }

    private void validateAndRegisterUser() {
        fullNameInputLayout.setError(null);
        emailInputLayoutRegister.setError(null);
        passwordInputLayoutRegister.setError(null);
        confirmPasswordInputLayout.setError(null);

        String name = fullNameEditText.getText().toString().trim();
        String email = emailEditTextRegister.getText().toString().trim();
        String password = passwordEditTextRegister.getText().toString().trim();
        String confirmPassword = confirmPasswordEditText.getText().toString().trim();

        boolean isValid = true;

        if (TextUtils.isEmpty(name)) {
            fullNameInputLayout.setError("Nome completo é obrigatório");
            isValid = false;
        }

        if (TextUtils.isEmpty(email)) {
            emailInputLayoutRegister.setError("Email é obrigatório");
            isValid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailInputLayoutRegister.setError("Insira um email válido");
            isValid = false;
        }

        if (TextUtils.isEmpty(password)) {
            passwordInputLayoutRegister.setError("Senha é obrigatória");
            isValid = false;
        } else if (password.length() < 6) {
            passwordInputLayoutRegister.setError("Senha deve ter pelo menos 6 caracteres");
            isValid = false;
        }

        if (TextUtils.isEmpty(confirmPassword)) {
            confirmPasswordInputLayout.setError("Confirme a senha");
            isValid = false;
        } else if (!password.equals(confirmPassword)) {
            confirmPasswordInputLayout.setError("As senhas não coincidem");
            isValid = false;
        }

        if (!isValid) return;

        // Criar usuário no Firebase
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            UserProfileChangeRequest profileUpdates;
                            if (selectedImageUri != null) {
                                profileUpdates = new UserProfileChangeRequest.Builder()
                                        .setDisplayName(name)
                                        .setPhotoUri(selectedImageUri)
                                        .build();
                            } else {
                                profileUpdates = new UserProfileChangeRequest.Builder()
                                        .setDisplayName(name)
                                        .build();
                            }
                            user.updateProfile(profileUpdates)
                                    .addOnCompleteListener(profileTask -> {
                                        Toast.makeText(RegisterActivity.this, "Registro bem-sucedido!", Toast.LENGTH_LONG).show();
                                        startActivity(new Intent(RegisterActivity.this, Menu_Activity.class));
                                        finish();
                                    });
                        }
                    } else {
                        Toast.makeText(RegisterActivity.this, "Erro ao registrar: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }
}
