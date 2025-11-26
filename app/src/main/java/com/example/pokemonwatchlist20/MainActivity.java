package com.example.pokemonwatchlist20;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.watchlist_container, new WatchlistFragment())
                    .replace(R.id.profile_container, new ProfileFragment())
                    .commit();
        }
    }
}