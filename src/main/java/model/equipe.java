
package model;

public class equipe {

    private int id;
    private String nome;
    private int treinador_id;

    public equipe() {
    }

    public equipe(int id, String nome, int treinador_id) {
        this.id = id;
        this.nome = nome;
        this.treinador_id = treinador_id;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public int getTreinador_id() {
        return treinador_id;
    }

    public void setTreinador_id(int treinador_id) {
        this.treinador_id = treinador_id;
    }
}
