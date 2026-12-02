
package dto;

import java.util.List;

public class pokemonEstatisticaDTO {

    private int num;

    private String name;

    private double usage;

    private List<String> types;

    private List<movimentoEstatisticaDTO> moves;

    public int getNum() {
        return num;
    }

    public String getName() {
        return name;
    }

    public double getUsage() {
        return usage;
    }

    public List<String> getTypes() {
        return types;
    }

    public List<movimentoEstatisticaDTO> getMoves() {
        return moves;
    }
}
