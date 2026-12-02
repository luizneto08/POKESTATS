package dto;

public class pokemonRankingCompletoDTO {

    private int id;
    private String nome;
    private Double percentualUso;

    public pokemonRankingCompletoDTO(int id, String nome,
            Double percentualUso) {
        this.id = id;
        this.nome = nome;
        this.percentualUso = percentualUso;
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public Double getPercentualUso() {
        return percentualUso;
    }

    public boolean possuiEstatistica() {
        return percentualUso != null;
    }
}