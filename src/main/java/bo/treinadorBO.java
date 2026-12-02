
package bo;

import dao.treinadorDAO;
import model.treinador;

public class treinadorBO {

    private treinadorDAO dao = new treinadorDAO();
    

    public java.util.ArrayList<model.treinador> listar() {
    		treinadorDAO dao = new treinadorDAO();
    			return dao.listar();
    }

    public void cadastrar(treinador treinador) {

        if (treinador == null) {
            throw new IllegalArgumentException("Treinador invalido!");
        }

        if (treinador.getNome() == null ||
            treinador.getNome().trim().length() < 3) {

            throw new IllegalArgumentException(
                "O nome precisa ter pelo menos 3 caracteres!"
            );
        }


        if (treinador.getRegiao() == null ||
        		treinador.getRegiao().trim().isEmpty()) {

        		throw new IllegalArgumentException(
        				"Selecione uma regiao!"
        		);
        }


        treinador.setNome(treinador.getNome().trim());
        treinador.setRegiao(treinador.getRegiao().trim());

        dao.cadastrar(treinador);
    }
}
