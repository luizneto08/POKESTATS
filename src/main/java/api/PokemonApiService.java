
package api;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import dto.PokemonDTO;
import java.util.Map;

public class PokemonApiService {

    private final HttpClient cliente = HttpClient.newHttpClient();

    public PokemonDTO buscarPokemon(String nome)
            throws IOException, InterruptedException {

        String nomeFormatado = URLEncoder.encode(
            nome.trim().toLowerCase(),
            StandardCharsets.UTF_8
        ).replace("+", "%20");

        String endereco = "https://pokeapi.co/api/v2/pokemon/"
                + nomeFormatado;

        HttpRequest requisicao = HttpRequest.newBuilder()
                .uri(URI.create(endereco))
                .GET()
                .build();

        HttpResponse<String> resposta = cliente.send(
                requisicao,
                HttpResponse.BodyHandlers.ofString()
        );

        if (resposta.statusCode() != 200) {
            throw new IOException("Pokemon nao encontrado!");
        }
        
        
        
        JsonObject dados = JsonParser.parseString(resposta.body())
                .getAsJsonObject();

        PokemonDTO pokemon = new PokemonDTO();

        pokemon.setId(dados.get("id").getAsInt());
        pokemon.setNome(dados.get("name").getAsString());
        pokemon.setAltura(dados.get("height").getAsInt());
        pokemon.setPeso(dados.get("weight").getAsInt());

        // Buscar tipos

        List<String> tipos = new ArrayList<>();

        JsonArray tiposJson = dados.getAsJsonArray("types");

        for (int i = 0; i < tiposJson.size(); i++) {

            JsonObject tipo = tiposJson.get(i)
                    .getAsJsonObject()
                    .getAsJsonObject("type");

            tipos.add(tipo.get("name").getAsString());
        }

        pokemon.setTipos(tipos);

        // Buscar atributos

        Map<String, Integer> atributos = new LinkedHashMap<>();

        JsonArray stats = dados.getAsJsonArray("stats");

        for (int i = 0; i < stats.size(); i++) {

            JsonObject stat = stats.get(i).getAsJsonObject();

            String nomeAtributo = stat.getAsJsonObject("stat")
                    .get("name").getAsString();

            int valor = stat.get("base_stat").getAsInt();

            atributos.put(nomeAtributo, valor);
        }

        pokemon.setAtributos(atributos);
        
        // Buscar imagem

        JsonObject sprites = dados.getAsJsonObject("sprites");

        pokemon.setImagemUrl(
            sprites.get("front_default").getAsString()
        );

        return pokemon;
    }

public Map<String, Double> buscarFraquezas(String nomePokemon)
        throws IOException, InterruptedException {

    PokemonDTO dados = buscarPokemon(nomePokemon);

    Map<String, Double> multiplicadores = new LinkedHashMap<>();

    String[] todosTipos = {
        "normal", "fire", "water", "electric",
        "grass", "ice", "fighting", "poison",
        "ground", "flying", "psychic", "bug",
        "rock", "ghost", "dragon", "dark",
        "steel", "fairy"
    };

    // Todas as fraquezas começam com dano neutro (1x)
    for (String tipo : todosTipos) {
        multiplicadores.put(tipo, 1.0);
    }

    // Consulta as relações de cada tipo defensivo do Pokemon
    for (String tipoDefesa : dados.getTipos()) {

        String endereco = "https://pokeapi.co/api/v2/type/" + tipoDefesa;

        HttpRequest requisicao = HttpRequest.newBuilder()
                .uri(URI.create(endereco))
                .GET()
                .build();

        HttpResponse<String> resposta = cliente.send(
                requisicao,
                HttpResponse.BodyHandlers.ofString()
        );

        if (resposta.statusCode() != 200) {
            throw new IOException("Erro ao buscar relacoes do tipo " + tipoDefesa);
        }

        JsonObject tipoJson = JsonParser.parseString(
                resposta.body()
        ).getAsJsonObject();

        JsonObject relacoes = tipoJson.getAsJsonObject("damage_relations");

        aplicarMultiplicador(
                relacoes.getAsJsonArray("double_damage_from"),
                multiplicadores,
                2.0
        );

        aplicarMultiplicador(
                relacoes.getAsJsonArray("half_damage_from"),
                multiplicadores,
                0.5
        );

        aplicarMultiplicador(
                relacoes.getAsJsonArray("no_damage_from"),
                multiplicadores,
                0.0
        );
    }

    return multiplicadores;
}

private void aplicarMultiplicador(
        JsonArray tipos,
        Map<String, Double> multiplicadores,
        double valor) {

    for (int i = 0; i < tipos.size(); i++) {

        String tipoAtaque = tipos.get(i)
                .getAsJsonObject()
                .get("name")
                .getAsString();

        double atual = multiplicadores.get(tipoAtaque);

        multiplicadores.put(tipoAtaque, atual * valor);
    }
}


    public List<PokemonDTO> listarPokemons() 
            throws IOException, InterruptedException {

        String endereco = "https://pokeapi.co/api/v2/pokemon-species?limit=2000";

        HttpRequest requisicao = HttpRequest.newBuilder()
                .uri(URI.create(endereco))
                .GET()
                .build();

        HttpResponse<String> resposta = cliente.send(
                requisicao,
                HttpResponse.BodyHandlers.ofString()
        );

        if (resposta.statusCode() != 200) {
            throw new IOException("Erro ao buscar a Pokédex!");
        }

        JsonObject dados = JsonParser.parseString(resposta.body())
                .getAsJsonObject();

        JsonArray resultados = dados.getAsJsonArray("results");

        List<PokemonDTO> pokemons = new ArrayList<>();

        for (int i = 0; i < resultados.size(); i++) {

            JsonObject item = resultados.get(i).getAsJsonObject();

            String nome = item.get("name").getAsString();
            String url = item.get("url").getAsString();

            String[] partes = url.split("/");
            int id = Integer.parseInt(partes[partes.length - 1]);

            PokemonDTO pokemon = new PokemonDTO();

            pokemon.setId(id);
            pokemon.setNome(nome);

            pokemons.add(pokemon);
        }

        return pokemons;
    }
}
