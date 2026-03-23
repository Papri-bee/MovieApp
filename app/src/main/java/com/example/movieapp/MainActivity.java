package com.example.movieapp;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TextView errorTextView;
    private MovieAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerView);
        errorTextView = findViewById(R.id.errorTextView);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        try {
            List<Movie> movies = JSONUtility.loadMovies(this);
            if (movies != null && !movies.isEmpty()) {
                adapter = new MovieAdapter(movies);
                recyclerView.setAdapter(adapter);
                recyclerView.setVisibility(View.VISIBLE);
                errorTextView.setVisibility(View.GONE);
            } else {
                showError("No valid movies found in the database. Ensure the JSON format allows entries to be parsed.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            // This captures file missing or entire json malformed globally
            showError("A global error occurred: Could not load or parse the master movie list file. (" + e.getMessage() + ")");
        }
    }
    
    private void showError(String message) {
        recyclerView.setVisibility(View.GONE);
        errorTextView.setVisibility(View.VISIBLE);
        errorTextView.setText(message);
    }
}