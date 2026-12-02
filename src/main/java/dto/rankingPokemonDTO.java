package dto;

public class rankingPokemonDTO {

    private String nome;
    private String formato;
    private String mes;
    private double percentualUso;

    public rankingPokemonDTO() {
    }

    public rankingPokemonDTO(String nome, String formato,
            String mes, double percentualUso) {
        this.nome = nome;
        this.formato = formato;
        this.mes = mes;
        this.percentualUso = percentualUso;
    }

    public String getNome() {
        return nome;
    }

    public String getFormato() {
        return formato;
    }

    public String getMes() {
        return mes;
    }

    public double getPercentualUso() {
        return percentualUso;
    }
}