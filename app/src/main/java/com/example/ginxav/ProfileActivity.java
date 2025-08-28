package com.example.ginxav;

import android.content.Intent; // Added for Intent
import android.os.Bundle;
import android.view.View;
import androidx.constraintlayout.widget.ConstraintLayout;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class ProfileActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profile);

        // Find the back button layout
        ConstraintLayout backButton = findViewById(R.id.backButtonLayout);

        // Set OnClickListener for back button
        if (backButton != null) {
            backButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    finish(); // Close the current activity
                }
            });
        }

        // Find the logout layout
        ConstraintLayout logoutButton = findViewById(R.id.logoutLayout);

        // Set OnClickListener for logout button
        if (logoutButton != null) {
            logoutButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // Create Intent to go to MainActivity
                    Intent intent = new Intent(ProfileActivity.this, MainActivity.class);
                    // Clear the activity stack and start MainActivity as a new task
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish(); // Close ProfileActivity
                }
            });
        }

        // Find the share layout
        ConstraintLayout shareButton = findViewById(R.id.shareLayout);

        // Set OnClickListener for share button
        if (shareButton != null) {
            shareButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent shareIntent = new Intent(Intent.ACTION_SEND); // Create an intent to share content
                    shareIntent.setType("text/plain"); // Set the type of content to share
                    // Prepare the message to share
                    String shareMessage = "\uD83D\uDDDE\uFE0F GinoNews chegou para mudar a forma como você se informa!\n" +
                            "Notícias confiáveis, rápidas e do seu jeito — tudo em um só lugar.\n" +
                            "Não perca tempo com fake news.\n" +
                            "\n" +
                            "\uD83D\uDCA1 Baixe agora e esteja sempre um passo à frente!\n" +
                            "\uD83D\uDC49 [Xavier Ilacinho]"; // link to the app can be added here
                    shareIntent.putExtra(Intent.EXTRA_TEXT, shareMessage); // Add the message to the intent
                    shareIntent.putExtra(Intent.EXTRA_SUBJECT, "GinoNews App"); // Optional: Subject for email apps
                    startActivity(Intent.createChooser(shareIntent, "Share app via")); // Start the share intent
                }
            });
        }

        // Find the notifications layout
        ConstraintLayout notificationsLayout = findViewById(R.id.notificationsLayout);

        // Set OnClickListener for notifications layout
        if (notificationsLayout != null) {
            notificationsLayout.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(ProfileActivity.this, NoficicationActivity.class);
                    startActivity(intent);
                }
            });
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}
