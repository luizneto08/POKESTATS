
package dto;

import java.util.List;

public class estatisticaDTO {

    private String format;
    private String month;
    private List<pokemonEstatisticaDTO> pokemon;

    public String getFormat() {
        return format;
    }

    public String getMonth() {
        return month;
    }

    public List<pokemonEstatisticaDTO> getPokemon() {
        return pokemon;
    }
}
