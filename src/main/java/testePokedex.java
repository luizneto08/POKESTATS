import api.PokemonApiService;
import dto.PokemonDTO;

import java.util.List;

public class testePokedex {

    public static void main(String[] args) {

        try {
            PokemonApiService api = new PokemonApiService();

            List<PokemonDTO> pokemons = api.listarPokemons();

            System.out.println("Total de Pokemon: " + pokemons.size());

            for (PokemonDTO p : pokemons) {
                System.out.println(p.getId() + " - " + p.getNome());
            }

        } catch (Exception e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }
}