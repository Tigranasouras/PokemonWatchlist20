package com.example.pokemonwatchlist20;
public class Pokemon {
    public int id;
    public String name;
    public int height;
    public int weight;
    public int baseXP;
    public String move;
    public String ability;
    public String imageUrl;

    public Pokemon(int id, String name, int height, int weight,
                   int baseXP, String move, String ability,
                   String imageUrl) {
        this.id = id;
        this.name = name;
        this.height = height;
        this.weight = weight;
        this.baseXP = baseXP;
        this.move = move;
        this.ability = ability;
        this.imageUrl = imageUrl;
    }

    @Override
    public String toString() {
        //"001 - bulbasaur"
        return String.format("%03d - %s", id, name);
    }
}
