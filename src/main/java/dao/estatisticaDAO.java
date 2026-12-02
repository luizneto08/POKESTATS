
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import dto.rankingPokemonDTO;
import util.conexao;
import java.util.List;
import java.util.Map;
import dto.rankingPokemonDTO;
import model.pokemon;
import java.util.LinkedHashMap;

public class estatisticaDAO {

    public boolean existe(int pokemonId, String formato, String mes)
            throws SQLException {

        String sql = "SELECT id FROM estatistica_competitiva "
                   + "WHERE pokemon_id = ? AND formato = ? "
                   + "AND mes_referencia = ?";

        try (Connection conn = conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, pokemonId);
            stmt.setString(2, formato);
            stmt.setString(3, mes);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }
    public Map<Integer, Double> buscarPercentuais(
            String formato, String mes) throws SQLException {

        String sql = "SELECT pokemon_id, percentual_uso "
                   + "FROM estatistica_competitiva "
                   + "WHERE formato = ? AND mes_referencia = ?";

        Map<Integer, Double> percentuais = new HashMap<>();

        try (Connection conn = conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, formato);
            stmt.setString(2, mes);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {

                    int id = rs.getInt("pokemon_id");
                    double uso = rs.getDouble("percentual_uso");

                    percentuais.put(id, uso);
                }
            }
        }

        return percentuais;
    }
    

    // Busca o mes mais recente de um Pokemon em determinado formato
    public String buscarUltimoMes(int pokemonId, String formato)
            throws SQLException {

        String sql = "SELECT mes_referencia FROM estatistica_competitiva "
                   + "WHERE pokemon_id = ? AND formato = ? "
                   + "ORDER BY mes_referencia DESC LIMIT 1";

        try (Connection conn = conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, pokemonId);
            stmt.setString(2, formato);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("mes_referencia");
                }
            }
        }

        return null;
    }

    // Busca o percentual de utilizacao do Pokemon
    public Double buscarPercentualPokemon(
            int pokemonId, String formato, String mes)
            throws SQLException {

        String sql = "SELECT percentual_uso FROM estatistica_competitiva "
                   + "WHERE pokemon_id = ? AND formato = ? "
                   + "AND mes_referencia = ?";

        try (Connection conn = conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, pokemonId);
            stmt.setString(2, formato);
            stmt.setString(3, mes);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("percentual_uso");
                }
            }
        }

        return null;
    }
    public List<rankingPokemonDTO> listarRanking(
            String formato, String mes, int limite) throws SQLException {

        String sql = "SELECT p.nome, e.formato, e.mes_referencia, "
                   + "e.percentual_uso "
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

                    rankingPokemonDTO pokemon = new rankingPokemonDTO(
                        rs.getString("nome"),
                        rs.getString("formato"),
                        rs.getString("mes_referencia"),
                        rs.getDouble("percentual_uso")
                    );

                    ranking.add(pokemon);
                }
            }
        }

        return ranking;
    }
    
    // Busca os ataques e seus percentuais
    public Map<String, Double> buscarMovimentos(
            int pokemonId, String formato, String mes)
            throws SQLException {

        String sql = "SELECT movimento_id, percentual_uso "
                   + "FROM estatistica_movimento "
                   + "WHERE pokemon_id = ? AND formato = ? "
                   + "AND mes_referencia = ? "
                   + "ORDER BY percentual_uso DESC";

        Map<String, Double> movimentos = new LinkedHashMap<>();

        try (Connection conn = conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, pokemonId);
            stmt.setString(2, formato);
            stmt.setString(3, mes);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {

                    String nome = rs.getString("movimento_id");
                    double uso = rs.getDouble("percentual_uso");

                    movimentos.put(nome, uso);
                }
            }
        }

        return movimentos;
    }

    
    public boolean movimentoExiste(
            int pokemonId,
            String movimentoId,
            String formato,
            String mes) throws SQLException {

        String sql = "SELECT id FROM estatistica_movimento "
                   + "WHERE pokemon_id = ? AND movimento_id = ? "
                   + "AND formato = ? AND mes_referencia = ?";

        try (Connection conn = conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, pokemonId);
            stmt.setString(2, movimentoId);
            stmt.setString(3, formato);
            stmt.setString(4, mes);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

	    public void cadastrarMovimento(
	            int pokemonId,
	            String movimentoId,
	            String formato,
	            String mes,
	            double percentualUso,
	            String fonte) throws SQLException {
	
	        String sql = "INSERT INTO estatistica_movimento "
	                   + "(pokemon_id, movimento_id, formato, "
	                   + "mes_referencia, percentual_uso, fonte) "
	                   + "VALUES (?, ?, ?, ?, ?, ?)";
	
	        try (Connection conn = conexao.conectar();
	             PreparedStatement stmt = conn.prepareStatement(sql)) {
	
	            stmt.setInt(1, pokemonId);
	            stmt.setString(2, movimentoId);
	            stmt.setString(3, formato);
	            stmt.setString(4, mes);
	            stmt.setDouble(5, percentualUso);
	            stmt.setString(6, fonte);
	
	            stmt.executeUpdate();
	        }
	    }

    
    public Map<Integer, Integer> buscarPosicoes(
            String formato, String mes) throws SQLException {

        String sql = "SELECT pokemon_id FROM estatistica_competitiva "
                   + "WHERE formato = ? AND mes_referencia = ? "
                   + "ORDER BY percentual_uso DESC";

        Map<Integer, Integer> posicoes = new HashMap<>();

        try (Connection conn = conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, formato);
            stmt.setString(2, mes);

            try (ResultSet rs = stmt.executeQuery()) {

                int posicao = 1;

                while (rs.next()) {
                    int pokemonId = rs.getInt("pokemon_id");

                    posicoes.put(pokemonId, posicao);

                    posicao++;
                }
            }
        }

        return posicoes;
    }
    
    public void cadastrar(int pokemonId, String formato,
                          String mes, double percentualUso,
                          String fonte) throws SQLException {

        String sql = "INSERT INTO estatistica_competitiva "
                   + "(pokemon_id, formato, mes_referencia, "
                   + "percentual_uso, percentual_vitoria, fonte) "
                   + "VALUES (?, ?, ?, ?, NULL, ?)";

        try (Connection conn = conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, pokemonId);
            stmt.setString(2, formato);
            stmt.setString(3, mes);
            stmt.setDouble(4, percentualUso);
            stmt.setString(5, fonte);

            stmt.executeUpdate();
        }
    }
}
