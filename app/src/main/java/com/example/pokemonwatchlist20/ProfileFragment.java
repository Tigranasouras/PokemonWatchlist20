package com.example.pokemonwatchlist20;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;


public class ProfileFragment extends Fragment {

    private ImageView pokemonImage;
    private TextView nameText, idText, heightText,
            weightText, baseXPText, moveText, abilityText;

    private PokeViewModel vm;

    public ProfileFragment() { }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        vm = new ViewModelProvider(requireActivity())
                .get(PokeViewModel.class);

        bindViews(view);
        observeViewModel();
    }

    private void bindViews(View v) {
        pokemonImage = v.findViewById(R.id.pokemon_image);
        nameText     = v.findViewById(R.id.name_text);
        idText       = v.findViewById(R.id.id_text);
        heightText   = v.findViewById(R.id.height_text);
        weightText   = v.findViewById(R.id.weight_text);
        baseXPText   = v.findViewById(R.id.basexp_text);
        moveText     = v.findViewById(R.id.move_text);
        abilityText  = v.findViewById(R.id.ability_text);
    }

    private void observeViewModel() {
        vm.getSelectedPokemon().observe(getViewLifecycleOwner(),
                new Observer<Pokemon>() {
                    @Override
                    public void onChanged(Pokemon p) {
                        if (p == null) {
                            clearProfile();
                        } else {
                            showPokemonProfile(p);
                        }
                    }
                });
    }

    private void clearProfile() {
        pokemonImage.setImageDrawable(null);
        nameText.setText("Name:");
        idText.setText("ID:");
        heightText.setText("Height:");
        weightText.setText("Weight:");
        baseXPText.setText("Base XP:");
        moveText.setText("Move:");
        abilityText.setText("Ability:");
    }

    private void showPokemonProfile(Pokemon p) {
        nameText.setText("Name: " + p.name);
        idText.setText("ID: " + p.id);
        heightText.setText("Height: " + p.height);
        weightText.setText("Weight: " + p.weight);
        baseXPText.setText("Base XP: " + p.baseXP);
        moveText.setText("Move: " + p.move);
        abilityText.setText("Ability: " + p.ability);

        if (!TextUtils.isEmpty(p.imageUrl)) {
            loadImageFromUrl(p.imageUrl);
        } else {
            pokemonImage.setImageDrawable(null);
        }
    }

    private void loadImageFromUrl(String urlStr) { //This was annoying
        new Thread(() -> {
            HttpURLConnection conn = null;
            try {
                URL url = new URL(urlStr);
                conn = (HttpURLConnection) url.openConnection();
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);
                conn.setDoInput(true);
                conn.connect();

                InputStream is = conn.getInputStream();
                Bitmap bmp = BitmapFactory.decodeStream(is);
                is.close();

                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        pokemonImage.setImageBitmap(bmp);
                    });
                }
            } catch (Exception e) {
                e.printStackTrace();
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        pokemonImage.setImageDrawable(null);
                    });
                }
            } finally {
                if (conn != null) conn.disconnect();
            }
        }).start();
    }
}
