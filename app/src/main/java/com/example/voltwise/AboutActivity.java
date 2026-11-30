
package com.example.voltwise;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    Button buttonAboutBack;
    TextView textGithub;
    TextView textStudentName;
    TextView textStudentId;
    ImageView imageStudent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        // Connect the XML components
        buttonAboutBack = findViewById(R.id.buttonAboutBack);
        textGithub = findViewById(R.id.textGithub);
        textStudentName = findViewById(R.id.textStudentName);
        textStudentId = findViewById(R.id.textStudentId);
        imageStudent = findViewById(R.id.imageStudent);

        // Set student information
        textStudentName.setText("Nurin Batrisyia binti Mohd Sukuran");
        textStudentId.setText("Student ID: 2024413988");

        // Load student picture
        imageStudent.setImageResource(R.drawable.profilepic);

        // Back button
        buttonAboutBack.setOnClickListener(v -> finish());

        // GitHub repository link
        textGithub.setOnClickListener(v -> {

            String githubUrl = "https://github.com/nurinbatrisyia93/VoltWise";

            Intent intent = new Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(githubUrl)
            );

            startActivity(intent);
        });
    }
}
