
package api;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.Gson;

import dto.estatisticaDTO;

public class estatisticaApiService {

    private final HttpClient cliente = HttpClient.newHttpClient();
    private final Gson gson = new Gson();

    // Mantém a busca antiga pelo OU
    public estatisticaDTO buscarEstatisticas()
            throws IOException, InterruptedException {

        return buscarPorFormato("ou");
    }

    // Busca automaticamente os cinco formatos
    public List<estatisticaDTO> buscarTodasEstatisticas()
            throws IOException, InterruptedException {

        String[] formatos = {
            "championssingles",
            "ou",
            "champions",
            "doublesou",
            "vgc"
        };

        List<estatisticaDTO> resultados = new ArrayList<>();

        for (String formato : formatos) {

            estatisticaDTO dados = buscarPorFormato(formato);

            resultados.add(dados);

            System.out.println(
                "Formato carregado: " + dados.getFormat()
            );
        }

        return resultados;
    }

    // Faz a requisição de um formato específico
    private estatisticaDTO buscarPorFormato(String formato)
            throws IOException, InterruptedException {

        String url = "https://poke.itlibra.com/opendata/usage-"
                + formato + ".json";

        HttpRequest requisicao = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpResponse<String> resposta = cliente.send(
                requisicao,
                HttpResponse.BodyHandlers.ofString()
        );

        if (resposta.statusCode() != 200) {
            throw new IOException(
                "Erro ao buscar formato " + formato
                + ". Código: " + resposta.statusCode()
            );
        }

        return gson.fromJson(
            resposta.body(),
            estatisticaDTO.class
        );
    }
}
