
package bo;

import java.util.ArrayList;

import dao.equipeDAO;
import model.equipe;

public class equipeBO {

    private equipeDAO dao = new equipeDAO();

    public void cadastrar(equipe novaEquipe) {

        if (novaEquipe == null) {
            throw new IllegalArgumentException("Equipe invalida!");
        }

        if (novaEquipe.getNome() == null ||
            novaEquipe.getNome().trim().length() < 3) {

            throw new IllegalArgumentException(
                "O nome da equipe precisa ter pelo menos 3 caracteres!"
            );
        }

        if (novaEquipe.getTreinador_id() <= 0) {
            throw new IllegalArgumentException("Treinador invalido!");
        }

        novaEquipe.setNome(novaEquipe.getNome().trim());

        dao.cadastrar(novaEquipe);
    }

    public equipe buscarPorTreinador(int treinadorId) {

        if (treinadorId <= 0) {
            throw new IllegalArgumentException("ID invalido!");
        }

        return dao.buscarPorTreinador(treinadorId);
    }
    

	public void excluir(int equipeId) {
	
	    if (equipeId <= 0) {
	        throw new IllegalArgumentException("ID da equipe invalido!");
	    }
	
	    try {
	        dao.excluir(equipeId);
	
	    } catch (Exception e) {
	        throw new RuntimeException(
	            "Erro ao excluir equipe: " + e.getMessage()
	        );
	    }
	}

    
	public void atualizarNome(int equipeId, String novoNome) {
	
	    if (equipeId <= 0) {
	        throw new IllegalArgumentException("ID da equipe invalido!");
	    }
	
	    if (novoNome == null || novoNome.trim().length() < 3) {
	        throw new IllegalArgumentException(
	            "O nome da equipe deve possuir pelo menos 3 caracteres!"
	        );
	    }
	
	    try {
	        dao.atualizarNome(equipeId, novoNome.trim());
	
	    } catch (Exception e) {
	        throw new RuntimeException(
	            "Erro ao atualizar equipe: " + e.getMessage()
	        );
	    }
	}

    public ArrayList<equipe> listarPorTreinador(int treinadorId) {

        if (treinadorId <= 0) {
            throw new IllegalArgumentException("Treinador invalido!");
        }

        try {
            return dao.listarPorTreinador(treinadorId);

        } catch (Exception e) {
            throw new RuntimeException(
                "Erro ao listar equipes: " + e.getMessage(), e
            );
        }
    }
}
