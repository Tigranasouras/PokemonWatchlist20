package com.example.pokemonwatchlist20;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

public class WatchlistFragment extends Fragment {

    private EditText searchInput;
    private Button addBtn;
    private Button clearProfileBtn;
    private Button clearListBtn;
    private ListView watchlistLv;

    private ArrayAdapter<Pokemon> adapter;
    private PokeViewModel vm;

    public WatchlistFragment() { }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_watchlist, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        vm = new ViewModelProvider(requireActivity())
                .get(PokeViewModel.class);

        bindViews(view);
        setupListView();
        setupButtons();
        observeViewModel();
    }

    private void bindViews(View v) {
        searchInput      = v.findViewById(R.id.search_input);
        addBtn           = v.findViewById(R.id.add_btn);
        clearProfileBtn  = v.findViewById(R.id.clear_profile_btn);
        clearListBtn     = v.findViewById(R.id.clear_list_btn);
        watchlistLv      = v.findViewById(R.id.watchlist_listview);
    }

    private void setupListView() {
        adapter = new ArrayAdapter<>(
                requireContext(),
                R.layout.row_pokemon,
                R.id.row_text,
                new ArrayList<Pokemon>()
        );
        watchlistLv.setAdapter(adapter);

        watchlistLv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent,
                                    View view, int position, long id) {
                Pokemon p = adapter.getItem(position);
                if (p != null) {
                    vm.selectPokemon(p);
                }
            }
        });
    }

    private void setupButtons() {
        addBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String query = searchInput.getText().toString().trim();
                if (!isValidInput(query)) {
                    Toast.makeText(requireContext(),
                            "Invalid Pokémon name or id",
                            Toast.LENGTH_SHORT).show();
                    return;
                }
                fetchPokemon(query.toLowerCase());
            }
        });

        clearProfileBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                searchInput.setText("");
                vm.clearSelectedPokemon();
            }
        });

        clearListBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vm.clearWatchlist();
                searchInput.setText("");
            }
        });
    }

    private void observeViewModel() {
        vm.getWatchlist().observe(getViewLifecycleOwner(),
                new Observer<ArrayList<Pokemon>>() {
                    @Override
                    public void onChanged(ArrayList<Pokemon> pokemons) {
                        adapter.clear();
                        if (pokemons != null) {
                            adapter.addAll(pokemons);
                        }
                        adapter.notifyDataSetChanged();
                    }
                });
    }

    private boolean isValidInput(String value) {
        if (TextUtils.isEmpty(value)) return false;

        String forbidden = "%&*()@!;:<>";

        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (forbidden.indexOf(c) != -1) {
                return false;
            }
        }

        if (value.matches("\\d+")) {
            try {
                int id = Integer.parseInt(value);
                if (id <= 0 || id > 1010) return false;
            } catch (NumberFormatException e) {
                return false;
            }
        }

        return true;
    }
    private void fetchPokemon(String query) { //Hated this
        final String urlStr = "https://pokeapi.co/api/v2/pokemon/" + query;

        new Thread(() -> {
            HttpURLConnection conn = null;
            try {
                URL url = new URL(urlStr);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);

                int code = conn.getResponseCode();
                if (code != HttpURLConnection.HTTP_OK) {
                    showToastOnUi("Invalid Pokémon name or id");
                    return;
                }

                InputStream is = conn.getInputStream();
                BufferedReader br = new BufferedReader(new InputStreamReader(is));
                StringBuilder sb = new StringBuilder();
                String line;

                while ((line = br.readLine()) != null) {
                    sb.append(line);
                }
                br.close();

                JSONObject response = new JSONObject(sb.toString());
                Pokemon p = parsePokemon(response);

                //ViewModel on UI thread
                runOnUiThread(() -> vm.addPokemon(p));

            } catch (Exception e) {
                e.printStackTrace();
                showToastOnUi("Network error or invalid Pokémon");
            } finally {
                if (conn != null) conn.disconnect();
            }
        }).start();
    }

    private void runOnUiThread(Runnable r) {
        if (getActivity() != null) {
            getActivity().runOnUiThread(r);
        }
    }

    private void showToastOnUi(String msg) {
        runOnUiThread(() ->
                Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
        );
    }

    private Pokemon parsePokemon(JSONObject response) throws JSONException {
        int id = response.getInt("id");
        String name = response.getString("name");
        int height = response.getInt("height");
        int weight = response.getInt("weight");
        int baseXP = response.getInt("base_experience");

        //1st move
        String moveName = "";
        JSONArray movesArray = response.getJSONArray("moves");
        if (movesArray.length() > 0) {
            JSONObject moveObj = movesArray.getJSONObject(0)
                    .getJSONObject("move");
            moveName = moveObj.getString("name");
        }

        //1st ability
        String abilityName = "";
        JSONArray abilitiesArray = response.getJSONArray("abilities");
        if (abilitiesArray.length() > 0) {
            JSONObject abilityObj = abilitiesArray.getJSONObject(0)
                    .getJSONObject("ability");
            abilityName = abilityObj.getString("name");
        }

        //High-res sprite using padded ID (extra credit)
        String paddedId = String.format("%03d", id);
        String highResUrl =
                "https://raw.githubusercontent.com/HybridShivam/Pokemon/master/assets/images/"
                        + paddedId + ".png";

        return new Pokemon(id, name, height, weight,
                baseXP, moveName, abilityName, highResUrl);
    }
}
