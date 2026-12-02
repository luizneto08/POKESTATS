
package dao;

import java.util.ArrayList;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import model.equipe;
import util.conexao;

public class equipeDAO {

    public void cadastrar(equipe equipe) {

        String sql = "INSERT INTO equipe (nome, treinador_id) VALUES (?, ?)";

        try (Connection conn = conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, equipe.getNome());
            stmt.setInt(2, equipe.getTreinador_id());

            stmt.executeUpdate();

            System.out.println("Equipe cadastrada com sucesso!");

        } catch (Exception e) {

            System.out.println("Erro ao cadastrar equipe:");
            e.printStackTrace();

        }
    }
    		

		public void excluir(int equipeId) throws Exception {
		
		    String sqlPokemon = "DELETE FROM equipe_pokemon WHERE equipe_id = ?";
		    String sqlEquipe = "DELETE FROM equipe WHERE id = ?";
		
		    try (Connection conn = conexao.conectar()) {
		
		        conn.setAutoCommit(false);
		
		        try {
		
		            // Remove os Pokemon associados a equipe
		            try (PreparedStatement stmt = conn.prepareStatement(sqlPokemon)) {
		                stmt.setInt(1, equipeId);
		                stmt.executeUpdate();
		            }
		
		            // Remove a equipe
		            try (PreparedStatement stmt = conn.prepareStatement(sqlEquipe)) {
		                stmt.setInt(1, equipeId);
		
		                int linhasAfetadas = stmt.executeUpdate();
		
		                if (linhasAfetadas == 0) {
		                    throw new Exception("Equipe nao encontrada!");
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

    
		public void atualizarNome(int equipeId, String novoNome) throws Exception {
		
		    String sql = "UPDATE equipe SET nome = ? WHERE id = ?";
		
		    try (Connection conn = conexao.conectar();
		         PreparedStatement stmt = conn.prepareStatement(sql)) {
		
		        stmt.setString(1, novoNome);
		        stmt.setInt(2, equipeId);
		
		        int linhasAfetadas = stmt.executeUpdate();
		
		        if (linhasAfetadas == 0) {
		            throw new Exception("Equipe nao encontrada!");
		        }
		    }
		}

	public ArrayList<equipe> listarPorTreinador1(int treinadorId) throws Exception {
	
	    ArrayList<equipe> equipes = new ArrayList<>();
	
	    String sql = "SELECT * FROM equipe WHERE treinador_id = ?";
	
	    try (Connection conn = conexao.conectar();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {
	
	        stmt.setInt(1, treinadorId);
	
	        try (ResultSet rs = stmt.executeQuery()) {
	
	            while (rs.next()) {
	
	                equipe e = new equipe(
	                    rs.getInt("id"),
	                    rs.getString("nome"),
	                    rs.getInt("treinador_id")
	                );
	
	                equipes.add(e);
	            }
	        }
	    }
	
	    return equipes;
	}

	public ArrayList<equipe> listarPorTreinador(int treinadorId) throws Exception {
	
	    ArrayList<equipe> equipes = new ArrayList<>();
	
	    String sql = "SELECT * FROM equipe WHERE treinador_id = ?";
	
	    try (Connection conn = conexao.conectar();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {
	
	        stmt.setInt(1, treinadorId);
	
	        try (ResultSet rs = stmt.executeQuery()) {
	
	            while (rs.next()) {
	
	                equipe e = new equipe(
	                    rs.getInt("id"),
	                    rs.getString("nome"),
	                    rs.getInt("treinador_id")
	                );
	
	                equipes.add(e);
	            }
	        }
	    }
	
	    return equipes;
}

    public equipe buscarPorTreinador(int treinadorId) {

        String sql = "SELECT * FROM equipe WHERE treinador_id = ?";

        try (Connection conn = conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, treinadorId);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {

                    return new equipe(
                        rs.getInt("id"),
                        rs.getString("nome"),
                        rs.getInt("treinador_id")
                    );

                }
            }

        } catch (Exception e) {

            System.out.println("Erro ao buscar equipe:");
            e.printStackTrace();

        }

        return null;
    }
}
