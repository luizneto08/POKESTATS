
import java.sql.Connection;
import util.conexao;

public class testeconexao {

    public static void main(String[] args) {

        try {
            Connection conexao = util.conexao.conectar();

            System.out.println("Conexao com MySQL realizada com sucesso!");

            conexao.close();

        } catch (Exception e) {
            System.out.println("Erro ao conectar:");
            e.printStackTrace();
        }
    }
}
