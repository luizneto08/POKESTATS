
package util;

import java.util.Scanner;
import model.regiao;

public class menuRegiao {

    public static regiao escolher(Scanner scanner) {

        regiao[] regioes = regiao.values();

        while (true) {

            System.out.println("\nEscolha uma regiao:");

            for (int i = 0; i < regioes.length; i++) {
                System.out.println(
                    (i + 1) + " - " + regioes[i].getNome()
                );
            }

            System.out.print("Opcao: ");

            if (!scanner.hasNextInt()) {
                System.out.println("Digite um numero valido!");
                scanner.nextLine();
                continue;
            }

            int opcao = scanner.nextInt();
            scanner.nextLine();

            if (opcao >= 1 && opcao <= regioes.length) {
                return regioes[opcao - 1];
            }

            System.out.println("Opcao invalida! Tente novamente.");
        }
    }
}
