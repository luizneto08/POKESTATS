
package bo;

import java.util.ArrayList;
import dao.pokemonDAO;
import model.equipe;
import model.pokemon;
import java.util.ArrayList;

public class pokemonBO {

    private pokemonDAO dao = new pokemonDAO();

    public int contarPokemonDaEquipe(int equipeId) {

        if (equipeId <= 0) {
            throw new IllegalArgumentException("Equipe invalida!");
        }

        try {
            return dao.contarPokemonDaEquipe(equipeId);

        } catch (Exception e) {
            throw new RuntimeException(
                "Erro ao consultar Pokemon da equipe: " + e.getMessage(), e
            );
        }
    }
    

	public void removerDaEquipe(int equipeId, int pokemonId) {
	
	    if (equipeId <= 0) {
	        throw new IllegalArgumentException("ID da equipe invalido!");
	    }
	
	    if (pokemonId <= 0) {
	        throw new IllegalArgumentException("ID do Pokemon invalido!");
	    }
	
	    try {
	        dao.removerDaEquipe(equipeId, pokemonId);
	
	    } catch (Exception e) {
	        throw new RuntimeException(
	            "Erro ao remover Pokemon da equipe: " + e.getMessage()
	        );
	    }
	}

	public ArrayList<pokemon> listarPorEquipe(int equipeId) {
	
	    if (equipeId <= 0) {
	        throw new IllegalArgumentException("ID da equipe invalido!");
	    }
	
	    try {
	        return dao.listarPorEquipe(equipeId);
	
	    } catch (Exception e) {
	        throw new RuntimeException(
	            "Erro ao listar Pokemon da equipe: " + e.getMessage()
	        );
	    }
	}

    
    public pokemon buscarPorId(int id) {

        if (id <= 0) {
            throw new IllegalArgumentException("ID do Pokemon invalido!");
        }

        try {
            return dao.buscarPorId(id);

        } catch (Exception e) {
            throw new RuntimeException(
                "Erro ao buscar Pokemon: " + e.getMessage(), e
            );
        }
    }

	public pokemon buscarPorNome(String nome) {
	
	    if (nome == null || nome.trim().isEmpty()) {
	        throw new IllegalArgumentException("Nome invalido!");
	    }
	
	    try {
	        return dao.buscarPorNome(nome.trim().toLowerCase());
	
	    } catch (Exception e) {
	        throw new RuntimeException(
	            "Erro ao buscar Pokemon: " + e.getMessage(), e
	        );
	    }
	}

	public void substituirNaEquipe(int equipeId, int pokemonAntigoId, pokemon novoPokemon) {
	
	    if (equipeId <= 0) {
	        throw new IllegalArgumentException("ID da equipe invalido!");
	    }
	
	    if (pokemonAntigoId <= 0) {
	        throw new IllegalArgumentException("ID do Pokemon antigo invalido!");
	    }
	
	    if (novoPokemon == null || novoPokemon.getId() <= 0) {
	        throw new IllegalArgumentException("Novo Pokemon invalido!");
	    }
	
	    try {
	        dao.substituirNaEquipe(equipeId, pokemonAntigoId, novoPokemon);
	
	    } catch (Exception e) {
	        throw new RuntimeException(
	            "Erro ao substituir Pokemon: " + e.getMessage()
	        );
	    }
	}

    public void adicionarNaEquipe(int equipeId, pokemon p) {

        if (equipeId <= 0) {
            throw new IllegalArgumentException("Equipe invalida!");
        }

        if (p == null) {
            throw new IllegalArgumentException("Pokemon invalido!");
        }

        if (p.getId() <= 0) {
            throw new IllegalArgumentException("ID da Pokedex invalido!");
        }

        if (p.getNome() == null || p.getNome().trim().isEmpty()) {
            throw new IllegalArgumentException("Nome do Pokemon invalido!");
        }

        if (contarPokemonDaEquipe(equipeId) >= 5) {
            throw new IllegalArgumentException(
                "A equipe ja esta completa!"
            );
        }

        try {
            dao.adicionarNaEquipe(equipeId, p);

        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }
}
