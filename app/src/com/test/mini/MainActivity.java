package com.test.mini;

import android.os.Bundle;
import android.content.Context;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Example usage of Context
        Context context = this;
        Toast.makeText(context, "Welcome to the test app!", Toast.LENGTH_SHORT).show();
    }
}
