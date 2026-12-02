
import api.estatisticaApiService;
import dto.estatisticaDTO;
import dto.pokemonEstatisticaDTO;

public class testeEstatisticaApi {

    public static void main(String[] args) {

        try {

            estatisticaApiService service = new estatisticaApiService();

            estatisticaDTO dados = service.buscarEstatisticas();

            System.out.println("===== ESTATISTICAS COMPETITIVAS =====");

            System.out.println("Formato: " + dados.getFormat());
            System.out.println("Mes: " + dados.getMonth());

            System.out.println("\n===== TOP 10 POKEMON =====");

            int contador = 0;

            for (pokemonEstatisticaDTO p : dados.getPokemon()) {

                System.out.println(
                    (contador + 1) + " - " + p.getName()
                    + " | Pokedex: " + p.getNum()
                    + " | Uso: " + p.getUsage() + "%"
                    + " | Tipos: " + p.getTypes()
                );

                contador++;

                if (contador == 10) {
                    break;
                }
            }

        } catch (Exception e) {

            System.out.println("Erro ao buscar estatisticas:");
            e.printStackTrace();

        }
    }
}
