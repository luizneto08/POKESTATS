
package model;

public class pokemon {

    private int id;
    private String nome;
    private double altura;
    private double peso;
    private String imagem_url;

    public pokemon() {
    }

    public pokemon(int id, String nome, double altura, double peso, String imagem_url) {
        this.id = id;
        this.nome = nome;
        this.altura = altura;
        this.peso = peso;
        this.imagem_url = imagem_url;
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

    public double getAltura() {
        return altura;
    }

    public void setAltura(double altura) {
        this.altura = altura;
    }

    public double getPeso() {
        return peso;
    }

    public void setPeso(double peso) {
        this.peso = peso;
    }

    public String getImagem_url() {
        return imagem_url;
    }

    public void setImagem_url(String imagem_url) {
        this.imagem_url = imagem_url;
    }

    @Override
    public String toString() {
        return "Pokemon: " + nome +
               " | Pokedex: " + id +
               " | Altura: " + altura +
               " | Peso: " + peso;
    }
}
