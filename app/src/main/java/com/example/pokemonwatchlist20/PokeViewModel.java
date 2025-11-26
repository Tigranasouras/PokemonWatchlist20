package com.example.pokemonwatchlist20;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.ArrayList;

public class PokeViewModel extends ViewModel {

    private final MutableLiveData<ArrayList<Pokemon>> watchlist =
            new MutableLiveData<>(new ArrayList<Pokemon>());

    private final MutableLiveData<Pokemon> selectedPokemon =
            new MutableLiveData<>();

    public LiveData<ArrayList<Pokemon>> getWatchlist() {
        return watchlist;
    }

    public LiveData<Pokemon> getSelectedPokemon() {
        return selectedPokemon;
    }

    public void addPokemon(Pokemon p) {
        ArrayList<Pokemon> current = watchlist.getValue();
        if (current == null) {
            current = new ArrayList<>();
        }

        //handles duplicate Id
        for (Pokemon existing : current) {
            if (existing.id == p.id) {
                selectedPokemon.setValue(p);
                return;
            }
        }

        current.add(p);
        watchlist.setValue(current);
        selectedPokemon.setValue(p);
    }

    public void clearWatchlist() {
        ArrayList<Pokemon> empty = new ArrayList<>();
        watchlist.setValue(empty);
        selectedPokemon.setValue(null);
    }

    public void selectPokemon(Pokemon p) {
        selectedPokemon.setValue(p);
    }

    public void clearSelectedPokemon() {
        selectedPokemon.setValue(null);
    }
}