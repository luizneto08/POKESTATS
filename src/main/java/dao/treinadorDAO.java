
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

import model.treinador;
import util.conexao;

public class treinadorDAO {

    public void cadastrar(treinador treinador) {

        String sql = "INSERT INTO treinador (nome, regiao) VALUES (?, ?)";

        try (Connection conn = conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, treinador.getNome());
            stmt.setString(2, treinador.getRegiao());

            stmt.executeUpdate();

            System.out.println("Treinador cadastrado com sucesso!");

        } catch (Exception e) {
            System.out.println("Erro ao cadastrar treinador:");
            e.printStackTrace();
        }
    }

    public ArrayList<treinador> listar() {

        ArrayList<treinador> treinadores = new ArrayList<>();

        String sql = "SELECT * FROM treinador";

        try (Connection conn = conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                treinador treinador = new treinador(
                    rs.getInt("id"),
                    rs.getString("nome"),
                    rs.getString("regiao")
                );

                treinadores.add(treinador);
            }

        } catch (Exception e) {
            System.out.println("Erro ao listar treinadores:");
            e.printStackTrace();
        }

        return treinadores;
    }
}
