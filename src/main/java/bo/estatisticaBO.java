
package bo;

import java.util.List;

import api.estatisticaApiService;
import api.PokemonApiService;
import java.util.HashMap;
import java.util.Map;
import dao.estatisticaDAO;
import dao.pokemonDAO;
import dto.movimentoEstatisticaDTO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;


import dto.pokemonRankingCompletoDTO;
import dto.estatisticaDTO;
import dto.pokemonEstatisticaDTO;
import dto.rankingPokemonDTO;
import dto.PokemonDTO;

import model.pokemon;
import util.conexao;

public class estatisticaBO {

    private estatisticaDAO dao = new estatisticaDAO();
    private pokemonDAO pokemonDao = new pokemonDAO();

    private estatisticaApiService api = new estatisticaApiService();
    private PokemonApiService pokemonApi = new PokemonApiService();



public void importarEstatisticas() throws Exception {

    List<estatisticaDTO> todosFormatos =
            api.buscarTodasEstatisticas();

    int totalImportados = 0;
    int totalIgnorados = 0;
    int totalMovimentos = 0;
    int totalMovimentosIgnorados = 0;
    int totalFalhas = 0;

    System.out.println("\n===== IMPORTACAO COMPETITIVA =====");

    for (estatisticaDTO dados : todosFormatos) {

        String formato = dados.getFormat();
        String mes = dados.getMonth();

        List<pokemonEstatisticaDTO> lista = dados.getPokemon();

        System.out.println("\nFormato: " + formato);
        System.out.println("Mes: " + mes);

        for (pokemonEstatisticaDTO p : lista) {

            try {

                int pokemonId = p.getNum();

                if (pokemonId <= 0) {
                    continue;
                }

                // Verifica se o Pokemon existe no catalogo
                pokemon existente = pokemonDao.buscarPorId(pokemonId);

                if (existente == null) {

                    PokemonDTO dadosPokemon =
                            pokemonApi.buscarPokemon(
                                    String.valueOf(pokemonId)
                            );

                    pokemon novoPokemon = new pokemon(
                            dadosPokemon.getId(),
                            dadosPokemon.getNome(),
                            dadosPokemon.getAltura() / 10.0,
                            dadosPokemon.getPeso() / 10.0,
                            dadosPokemon.getImagemUrl()
                    );

                    pokemonDao.cadastrarNoCatalogo(novoPokemon);
                }

                // Importa a estatistica competitiva, se ainda nao existir
                if (!dao.existe(pokemonId, formato, mes)) {

                    dao.cadastrar(
                            pokemonId,
                            formato,
                            mes,
                            p.getUsage(),
                            "Smogon / Pokemon Showdown via PokeKit"
                    );

                    totalImportados++;

                } else {
                    totalIgnorados++;
                }

                // Importa os movimentos do Pokemon
                List<movimentoEstatisticaDTO> movimentos =
                        p.getMoves();

                if (movimentos != null) {

                    for (movimentoEstatisticaDTO movimento : movimentos) {

                        String movimentoId = movimento.getId();

                        if (movimentoId == null || movimentoId.isBlank()) {
                            continue;
                        }

                        if (!dao.movimentoExiste(
                                pokemonId,
                                movimentoId,
                                formato,
                                mes)) {

                            dao.cadastrarMovimento(
                                    pokemonId,
                                    movimentoId,
                                    formato,
                                    mes,
                                    movimento.getPct(),
                                    "Smogon / Pokemon Showdown via PokeKit"
                            );

                            totalMovimentos++;

                        } else {
                            totalMovimentosIgnorados++;
                        }
                    }
                }

            } catch (Exception e) {

                totalFalhas++;

                System.out.println(
                        "Falha ao importar " + p.getName()
                        + ": " + e.getMessage()
                );
            }
        }
    }

    System.out.println("\n===== IMPORTACAO GERAL CONCLUIDA =====");
    System.out.println("Formatos processados: " + todosFormatos.size());
    System.out.println("Estatisticas novas: " + totalImportados);
    System.out.println("Estatisticas ja existentes: " + totalIgnorados);
    System.out.println("Movimentos importados: " + totalMovimentos);
    System.out.println("Movimentos ja existentes: " + totalMovimentosIgnorados);
    System.out.println("Falhas: " + totalFalhas);
}


    
    public void exibirRankingCompleto(String formato, String mes)
            throws Exception {

        // Busca todos os Pokemon na PokeAPI
        List<PokemonDTO> pokemons = pokemonApi.listarPokemons();

        // Busca as estatisticas existentes no MySQL
        Map<Integer, Double> percentuais =
                dao.buscarPercentuais(formato, mes);

        List<pokemonRankingCompletoDTO> ranking = new ArrayList<>();

        // Junta as duas fontes
        for (PokemonDTO p : pokemons) {

            Double uso = percentuais.get(p.getId());

            ranking.add(new pokemonRankingCompletoDTO(
                p.getId(),
                p.getNome(),
                uso
            ));
        }

        // Ordena por percentual de uso, deixando os sem dados no final
        ranking.sort(
            Comparator.comparing(
                pokemonRankingCompletoDTO::getPercentualUso,
                Comparator.nullsLast(Comparator.reverseOrder())
            )
        );

        System.out.println("\n===== RANKING COMPLETO =====");
        System.out.println("Formato: " + formato.toUpperCase());
        System.out.println("Mes: " + mes);
        System.out.println("Total de Pokemon: " + ranking.size());
        System.out.println("---------------------------------------------");

        int posicao = 1;

        for (pokemonRankingCompletoDTO p : ranking) {

            if (p.possuiEstatistica()) {
                System.out.printf(
                    "%d - #%d %-20s | Uso: %.2f%%%n",
                    posicao,
                    p.getId(),
                    p.getNome(),
                    p.getPercentualUso()
                );
            } else {
                System.out.printf(
                    "%d - #%d %-20s | Sem dados competitivos%n",
                    posicao,
                    p.getId(),
                    p.getNome()
                );
            }

            posicao++;
        }
    }
    public void analisarEquipe(List<pokemon> pokemons, String formato, String mes)
            throws Exception {

        Map<Integer, Double> percentuais = dao.buscarPercentuais(formato, mes);
        Map<Integer, Integer> posicoes = dao.buscarPosicoes(formato, mes);
        
        System.out.println("\n===== ANALISE COMPETITIVA DA EQUIPE =====");
        System.out.println("Formato: " + formato.toUpperCase());
        System.out.println("Mes: " + mes);
        System.out.println("---------------------------------------------");

        double somaUso = 0;
        int quantidadeComDados = 0;

        for (pokemon p : pokemons) {

            Double uso = percentuais.get(p.getId());

            if (uso != null) {

                Integer posicao = posicoes.get(p.getId());

                System.out.printf(
                    "%-20s | Ranking: %dº | Uso: %.2f%%%n",
                    p.getNome(),
                    posicao,
                    uso
                );

                somaUso += uso;
                quantidadeComDados++;

            } else {

                System.out.printf(
                    "%-20s | Sem dados competitivos%n",
                    p.getNome()
                );
            }        
        }

        System.out.println("---------------------------------------------");

        if (quantidadeComDados > 0) {
            double media = somaUso / quantidadeComDados;

            System.out.printf("Media de uso da equipe: %.2f%%%n", media);
        } else {
            System.out.println("Nenhum Pokemon possui dados competitivos nesse formato.");
        }
    }

	public void analisarFraquezasEquipe(List<pokemon> pokemons)
	        throws Exception {
	
	    System.out.println("\n===== ANALISE DE FRAQUEZAS DA EQUIPE =====");
	
	    Map<String, Integer> fraquezasCompartilhadas = new HashMap<>();
	
	    for (pokemon p : pokemons) {
	
	        Map<String, Double> fraquezas =
	                pokemonApi.buscarFraquezas(String.valueOf(p.getId()));
	
	        System.out.println("\nPokemon: " + p.getNome());
	        boolean possuiFraqueza = false;
	
	        for (Map.Entry<String, Double> entrada : fraquezas.entrySet()) {
	
	            String tipo = entrada.getKey();
	            double multiplicador = entrada.getValue();
	
	            if (multiplicador > 1.0) {
	
	                possuiFraqueza = true;
	
	                System.out.printf(
	                    "Fraqueza: %-12s | Dano: %.0fx%n",
	                    tipo,
	                    multiplicador
	                );
	
	                fraquezasCompartilhadas.put(
	                    tipo,
	                    fraquezasCompartilhadas.getOrDefault(tipo, 0) + 1
	                );
	            }
	        }
	
	        if (!possuiFraqueza) {
	            System.out.println("Nenhuma fraqueza identificada!");
	        }
	    }

    System.out.println("\n===== FRAQUEZAS COMPARTILHADAS =====");

    boolean encontrouCompartilhada = false;

    for (Map.Entry<String, Integer> entrada :
            fraquezasCompartilhadas.entrySet()) {

        if (entrada.getValue() >= 2) {

            encontrouCompartilhada = true;

            System.out.printf(
                "Tipo %-12s | Atinge %d Pokemon da equipe%n",
                entrada.getKey(),
                entrada.getValue()
            );
        }
    }

    if (!encontrouCompartilhada) {
        System.out.println("Nenhuma fraqueza compartilhada encontrada!");
    }
	}


    public List<rankingPokemonDTO> listarRanking(
            String formato, String mes, int limite) throws SQLException {

        String sql = "SELECT p.nome, e.formato, "
                   + "e.mes_referencia, e.percentual_uso "
                   + "FROM estatistica_competitiva e "
                   + "INNER JOIN pokemon p ON p.id = e.pokemon_id "
                   + "WHERE e.formato = ? AND e.mes_referencia = ? "
                   + "ORDER BY e.percentual_uso DESC "
                   + "LIMIT ?";

        List<rankingPokemonDTO> ranking = new ArrayList<>();

        try (Connection conn = conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, formato);
            stmt.setString(2, mes);
            stmt.setInt(3, limite);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {

                    ranking.add(new rankingPokemonDTO(
                        rs.getString("nome"),
                        rs.getString("formato"),
                        rs.getString("mes_referencia"),
                        rs.getDouble("percentual_uso")
                    ));
                }
            }
        }

        return ranking;
    }
    public void analisarTiposEquipe(List<pokemon> pokemons) throws Exception {

        System.out.println("\n===== ANALISE DE TIPOS DA EQUIPE =====");

        for (pokemon p : pokemons) {

            PokemonDTO dados = pokemonApi.buscarPokemon(
                String.valueOf(p.getId())
            );

            System.out.println("\nPokemon: " + p.getNome());

            System.out.print("Tipos: ");

            for (int i = 0; i < dados.getTipos().size(); i++) {

                System.out.print(dados.getTipos().get(i));

                if (i < dados.getTipos().size() - 1) {
                    System.out.print(" / ");
                }
            }

            System.out.println();
        }
    }
    
    public void exibirRanking(String formato, String mes, int limite)
            throws Exception {

        List<rankingPokemonDTO> ranking =
                dao.listarRanking(formato, mes, limite);

        if (ranking.isEmpty()) {
            System.out.println("Nenhuma estatistica encontrada!");
            return;
        }

        System.out.println("\n===== RANKING COMPETITIVO =====");
        System.out.println("Formato: " + formato.toUpperCase());
        System.out.println("Mes: " + mes);

        System.out.println("---------------------------------------------");

        int posicao = 1;

        for (rankingPokemonDTO p : ranking) {

            System.out.printf(
                "%d - %-20s | Uso: %.2f%%%n",
                posicao,
                p.getNome(),
                p.getPercentualUso()
            );

            posicao++;
        }

        System.out.println("---------------------------------------------");
    }
}
