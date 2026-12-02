
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import model.pokemon;
import util.conexao;

public class pokemonDAO {

    public int contarPokemonDaEquipe(int equipeId) throws Exception {

        String sql = "SELECT COUNT(*) FROM equipe_pokemon WHERE equipe_id = ?";

        try (Connection conn = conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, equipeId);

            try (ResultSet rs = stmt.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }
    

	public ArrayList<pokemon> listarPorEquipe(int equipeId) throws Exception {
	
	    ArrayList<pokemon> lista = new ArrayList<>();
	
	    String sql = "SELECT p.id, p.nome, p.altura, p.peso, p.imagem_url " +
	                 "FROM pokemon p " +
	                 "INNER JOIN equipe_pokemon ep ON p.id = ep.pokemon_id " +
	                 "WHERE ep.equipe_id = ? " +
	                 "ORDER BY p.id ASC";
	
	    try (Connection conn = conexao.conectar();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {
	
	        stmt.setInt(1, equipeId);
	
	        try (ResultSet rs = stmt.executeQuery()) {
	
	            while (rs.next()) {
	
	                pokemon p = new pokemon(
	                    rs.getInt("id"),
	                    rs.getString("nome"),
	                    rs.getDouble("altura"),
	                    rs.getDouble("peso"),
	                    rs.getString("imagem_url")
	                );
	
	                lista.add(p);
	            }
	        }
	    }
	
	    return lista;
	}


	public void removerDaEquipe(int equipeId, int pokemonId) throws Exception {
	
	    String sql = "DELETE FROM equipe_pokemon WHERE equipe_id = ? AND pokemon_id = ?";
	
	    try (Connection conn = conexao.conectar();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {
	
	        stmt.setInt(1, equipeId);
	        stmt.setInt(2, pokemonId);
	
	        int linhasAfetadas = stmt.executeUpdate();
	
	        if (linhasAfetadas == 0) {
	            throw new Exception("Pokemon nao encontrado nessa equipe!");
	        }
	    }
	}

    public pokemon buscarPorId(int id) throws Exception {

        String sql = "SELECT * FROM pokemon WHERE id = ?";

        try (Connection conn = conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return new pokemon(
                        rs.getInt("id"),
                        rs.getString("nome"),
                        rs.getDouble("altura"),
                        rs.getDouble("peso"),
                        rs.getString("imagem_url")
                    );
                }
            }
        }

        return null;
    }

	public void substituirNaEquipe(int equipeId, int pokemonAntigoId, pokemon novoPokemon) throws Exception {
	
	    String inserirPokemon =
	        "INSERT INTO pokemon (id, nome, altura, peso, imagem_url) VALUES (?, ?, ?, ?, ?)";
	
	    String atualizarEquipe =
	        "UPDATE equipe_pokemon SET pokemon_id = ? WHERE equipe_id = ? AND pokemon_id = ?";
	
	    try (Connection conn = conexao.conectar()) {
	
	        conn.setAutoCommit(false);
	
	        try {
	
	            // Verifica se o novo Pokemon ja existe no catalogo
	            pokemon existente = buscarPorId(conn, novoPokemon.getId());
	
	            if (existente == null) {
	
	                try (PreparedStatement stmt = conn.prepareStatement(inserirPokemon)) {
	
	                    stmt.setInt(1, novoPokemon.getId());
	                    stmt.setString(2, novoPokemon.getNome());
	                    stmt.setDouble(3, novoPokemon.getAltura());
	                    stmt.setDouble(4, novoPokemon.getPeso());
	                    stmt.setString(5, novoPokemon.getImagem_url());
	
	                    stmt.executeUpdate();
	                }
	            }
	
	            try (PreparedStatement stmt = conn.prepareStatement(atualizarEquipe)) {
	
	                stmt.setInt(1, novoPokemon.getId());
	                stmt.setInt(2, equipeId);
	                stmt.setInt(3, pokemonAntigoId);
	
	                int linhasAfetadas = stmt.executeUpdate();
	
	                if (linhasAfetadas == 0) {
	                    throw new Exception("Pokemon antigo nao encontrado na equipe!");
	                }
	            }
	
	            conn.commit();
	
	        } catch (Exception e) {
	
	            conn.rollback();
	            throw e;
	
	        } finally {
	            conn.setAutoCommit(true);
	        }
	    }
	}

    public void adicionarNaEquipe(int equipeId, pokemon p) throws Exception {

        String inserirPokemon =
            "INSERT INTO pokemon (id, nome, altura, peso, imagem_url) " +
            "VALUES (?, ?, ?, ?, ?)";

        String inserirEquipe =
            "INSERT INTO equipe_pokemon (equipe_id, pokemon_id) VALUES (?, ?)";

        String verificarDuplicado =
            "SELECT COUNT(*) FROM equipe_pokemon " +
            "WHERE equipe_id = ? AND pokemon_id = ?";

        try (Connection conn = conexao.conectar()) {

            conn.setAutoCommit(false);

            try {

                if (contarPokemonDaEquipe(conn, equipeId) >= 5) {
                    throw new Exception("A equipe ja possui 5 Pokemon!");
                }

                try (PreparedStatement stmt = conn.prepareStatement(verificarDuplicado)) {

                    stmt.setInt(1, equipeId);
                    stmt.setInt(2, p.getId());

                    try (ResultSet rs = stmt.executeQuery()) {
                        rs.next();

                        if (rs.getInt(1) > 0) {
                            throw new Exception("Esse Pokemon ja esta na equipe!");
                        }
                    }
                }

                if (buscarPorId(conn, p.getId()) == null) {

                    try (PreparedStatement stmt = conn.prepareStatement(inserirPokemon)) {

                        stmt.setInt(1, p.getId());
                        stmt.setString(2, p.getNome());
                        stmt.setDouble(3, p.getAltura());
                        stmt.setDouble(4, p.getPeso());
                        stmt.setString(5, p.getImagem_url());

                        stmt.executeUpdate();
                    }
                }

                try (PreparedStatement stmt = conn.prepareStatement(inserirEquipe)) {

                    stmt.setInt(1, equipeId);
                    stmt.setInt(2, p.getId());

                    stmt.executeUpdate();
                }

                conn.commit();

            } catch (Exception e) {

                conn.rollback();
                throw e;

            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

	public pokemon buscarPorNome(String nome) throws Exception {
	
	    String sql = "SELECT * FROM pokemon WHERE nome = ?";
	
	    try (Connection conn = conexao.conectar();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {
	
	        stmt.setString(1, nome.toLowerCase());
	
	        try (ResultSet rs = stmt.executeQuery()) {
	
	            if (rs.next()) {
	                return new pokemon(
	                    rs.getInt("id"),
	                    rs.getString("nome"),
	                    rs.getDouble("altura"),
	                    rs.getDouble("peso"),
	                    rs.getString("imagem_url")
	                );
	            }
	        }
	    }
	
	    return null;
	}

    private int contarPokemonDaEquipe(Connection conn, int equipeId) throws Exception {

        String sql = "SELECT COUNT(*) FROM equipe_pokemon WHERE equipe_id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, equipeId);

            try (ResultSet rs = stmt.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public void cadastrarNoCatalogo(pokemon p) throws Exception {

        // Verifica se o Pokemon ja existe
        if (buscarPorId(p.getId()) != null) {
            return;
        }

        String sql = "INSERT INTO pokemon "
                   + "(id, nome, altura, peso, imagem_url) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, p.getId());
            stmt.setString(2, p.getNome());
            stmt.setDouble(3, p.getAltura());
            stmt.setDouble(4, p.getPeso());
            stmt.setString(5, p.getImagem_url());

            stmt.executeUpdate();
        }
    }

    private pokemon buscarPorId(Connection conn, int id) throws Exception {

        String sql = "SELECT * FROM pokemon WHERE id = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return new pokemon(
                        rs.getInt("id"),
                        rs.getString("nome"),
                        rs.getDouble("altura"),
                        rs.getDouble("peso"),
                        rs.getString("imagem_url")
                    );
                }
            }
        }

        return null;
    }
}
