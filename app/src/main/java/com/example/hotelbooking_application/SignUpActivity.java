package com.example.hotelbooking_application;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SignUpActivity extends AppCompatActivity {

    private EditText firstNameEditText, lastNameEditText, mobileEditText, emailEditText, passwordEditText, addressEditText;
    private Button signUpButton;
    private DBHelper dbHelper; // Database helper

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

        // Initialize UI elements and database helper
        firstNameEditText = findViewById(R.id.firstName);
        lastNameEditText = findViewById(R.id.lastName);
        mobileEditText = findViewById(R.id.mobile);
        emailEditText = findViewById(R.id.email);
        passwordEditText = findViewById(R.id.password);
        addressEditText = findViewById(R.id.address);
        signUpButton = findViewById(R.id.signUpButton);
        dbHelper = new DBHelper(this);

        // Set up the sign-up button click event
        signUpButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String firstName = firstNameEditText.getText().toString().trim();
                String lastName = lastNameEditText.getText().toString().trim();
                String mobile = mobileEditText.getText().toString().trim();
                String email = emailEditText.getText().toString().trim();
                String password = passwordEditText.getText().toString().trim();
                String address = addressEditText.getText().toString().trim();

                // Validate inputs
                if (firstName.isEmpty() || lastName.isEmpty() || mobile.isEmpty() || email.isEmpty() || password.isEmpty() || address.isEmpty()) {
                    Toast.makeText(SignUpActivity.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                } else if (mobile.length() != 10) {
                    Toast.makeText(SignUpActivity.this, "Mobile number must be 10 digits", Toast.LENGTH_SHORT).show();
                } else if (!email.endsWith("@gmail.com")) {
                    Toast.makeText(SignUpActivity.this, "Email must be a Gmail address", Toast.LENGTH_SHORT).show();
                } else {
                    // Insert data into the database
                    boolean isInserted = dbHelper.insertUser(firstName, lastName, mobile, email, password, address);
                    if (isInserted) {
                        Toast.makeText(SignUpActivity.this, "Account created successfully!", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(SignUpActivity.this, LoginActivity.class);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(SignUpActivity.this, "Failed to create account", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });
    }
}
