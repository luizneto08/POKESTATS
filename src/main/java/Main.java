
import java.util.ArrayList;
import java.util.Scanner;

import bo.treinadorBO;
import bo.equipeBO;
import bo.pokemonBO;
import relatorio.relatorioExcel;
import dao.treinadorDAO;

import model.treinador;
import model.regiao;
import model.equipe;
import model.pokemon;

import util.menuRegiao;
import bo.estatisticaBO;
import api.PokemonApiService;
import dto.PokemonDTO;
import api.PokemonApiService;
import dto.PokemonDTO;
import relatorio.relatorioExcel;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        treinadorBO treinadorBO = new treinadorBO();
        equipeBO equipeBO = new equipeBO();
        pokemonBO pokemonBO = new pokemonBO();

        treinadorDAO treinadorDAO = new treinadorDAO();

        PokemonApiService api = new PokemonApiService();
        
        relatorioExcel excel = new relatorioExcel();
        
        int opcao = 0;

        while (opcao != 13) {

            System.out.println("\n==============================");
            System.out.println("          POKESTATS");
            System.out.println("==============================");
            System.out.println("1 - Cadastrar treinador");
            System.out.println("2 - Listar treinadores");
            System.out.println("3 - Criar equipe");
            System.out.println("4 - Adicionar Pokemon");
            System.out.println("5 - Consultar equipes e Pokemon");
            System.out.println("6 - Remover Pokemon de uma equipe");
            System.out.println("7 - Editar equipe");
            System.out.println("8 - Excluir equipe");
            System.out.println("9 - Importar estatisticas competitivas");
            System.out.println("11 - Consultar Pokédex completa");
            System.out.println("12 - Analisar equipe competitivamente");
            System.out.println("13 - Sair");
            System.out.println("==============================");
            System.out.print("Escolha uma opcao: ");
            
            
            
            if (!scanner.hasNextInt()) {
                System.out.println("Digite um numero valido!");
                scanner.nextLine();
                continue;
            }

            opcao = scanner.nextInt();
            scanner.nextLine();

            switch (opcao) {

                // CADASTRAR TREINADOR
                case 1:

                    System.out.println("\n=== CADASTRAR TREINADOR ===");

                    System.out.print("Nome do treinador: ");
                    String nome = scanner.nextLine();

                    regiao regiaoEscolhida = menuRegiao.escolher(scanner);

                    treinador novoTreinador = new treinador(
                        0,
                        nome,
                        regiaoEscolhida.getNome()
                    );

                    try {
                        treinadorBO.cadastrar(novoTreinador);
                    } catch (Exception e) {
                        System.out.println("Erro: " + e.getMessage());
                    }

                    break;

                // LISTAR TREINADORES
                case 2:

                    System.out.println("\n=== TREINADORES CADASTRADOS ===");

                    ArrayList<treinador> treinadores = treinadorDAO.listar();

                    if (treinadores.isEmpty()) {
                        System.out.println("Nenhum treinador cadastrado.");
                    } else {

                        for (treinador t : treinadores) {

                            System.out.println(
                                "ID: " + t.getId()
                                + " | Nome: " + t.getNome()
                                + " | Regiao: " + t.getRegiao()
                            );
                        }
                    }

                    break;

                // CRIAR EQUIPE
                case 3:

                    System.out.println("\n=== CRIAR EQUIPE ===");

                    ArrayList<treinador> listaTreinadores = treinadorDAO.listar();

                    if (listaTreinadores.isEmpty()) {
                        System.out.println("Cadastre um treinador primeiro!");
                        break;
                    }

                    for (treinador t : listaTreinadores) {

                        System.out.println(
                            "ID: " + t.getId()
                            + " | Nome: " + t.getNome()
                        );
                    }

                    System.out.print("\nID do treinador: ");

                    if (!scanner.hasNextInt()) {
                        System.out.println("ID invalido!");
                        scanner.nextLine();
                        break;
                    }

                    int idTreinador = scanner.nextInt();
                    scanner.nextLine();

                    System.out.print("Nome da equipe: ");
                    String nomeEquipe = scanner.nextLine();

                    equipe novaEquipe = new equipe(
                        0,
                        nomeEquipe,
                        idTreinador
                    );

                    try {
                        equipeBO.cadastrar(novaEquipe);
                    } catch (Exception e) {
                        System.out.println("Erro: " + e.getMessage());
                    }

                    break;

                // ADICIONAR POKEMON


					case 4: {
					
					    System.out.println("\n=== MONTAR EQUIPE POKEMON ===");
					
					    ArrayList<treinador> lista = treinadorDAO.listar();
					
					    if (lista.isEmpty()) {
					        System.out.println("Nenhum treinador cadastrado!");
					        break;
					    }
					
					    System.out.println("\nTreinadores:");
					
					    for (treinador t : lista) {
					        System.out.println(
					            "ID: " + t.getId() + " | Nome: " + t.getNome()
					        );
					    }
					
					    System.out.print("\nID do treinador: ");
					
					    if (!scanner.hasNextInt()) {
					        System.out.println("ID invalido!");
					        scanner.nextLine();
					        break;
					    }
					
					    int idEscolhido = scanner.nextInt();
					    scanner.nextLine();
					
					    // BUSCAR EQUIPES DO TREINADOR
					    ArrayList<equipe> equipes =
					        equipeBO.listarPorTreinador(idEscolhido);
					
					    // SE NAO POSSUIR EQUIPE, OFERECER CRIACAO
					    if (equipes.isEmpty()) {
					
					        System.out.println("\nEsse treinador ainda nao possui equipes.");
					        System.out.print("Deseja criar uma equipe agora? (S/N): ");
					
					        String resposta = scanner.nextLine();
					
					        if (!resposta.equalsIgnoreCase("S")) {
					            break;
					        }
					
					        System.out.print("Nome da nova equipe: ");
					        String nomeEquipeInicial = scanner.nextLine();
					
					        try {
					
					            equipe equipeCriadaInicial = new equipe(
					                0,
					                nomeEquipeInicial,
					                idEscolhido
					            );
					
					            equipeBO.cadastrar(equipeCriadaInicial);
					
					            System.out.println("Equipe criada com sucesso!");
					
					            equipes = equipeBO.listarPorTreinador(idEscolhido);
					
					        } catch (Exception e) {
					            System.out.println("Erro ao criar equipe: " + e.getMessage());
					            break;
					        }
					    }
					
					    // MOSTRAR EQUIPES
					    System.out.println("\n=== EQUIPES DO TREINADOR ===");
					
					    for (int i = 0; i < equipes.size(); i++) {
					
					        equipe e = equipes.get(i);
					
					        System.out.println(
					            (i + 1) + " - " + e.getNome()
					            + " | ID: " + e.getId()
					        );
					    }
					
					    System.out.println("0 - Criar outra equipe");
					
					    System.out.print("\nEscolha a equipe: ");
					
					    if (!scanner.hasNextInt()) {
					        System.out.println("Opcao invalida!");
					        scanner.nextLine();
					        break;
					    }
					
					    int escolhaEquipe = scanner.nextInt();
					    scanner.nextLine();
					
					    // CRIAR OUTRA EQUIPE
					    if (escolhaEquipe == 0) {
					
					        System.out.print("Nome da nova equipe: ");
					        String nomeEquipeAdicional = scanner.nextLine();
					
					        try {
					
					            equipe equipeCriadaAdicional = new equipe(
					                0,
					                nomeEquipeAdicional,
					                idEscolhido
					            );
					
					            equipeBO.cadastrar(equipeCriadaAdicional);
					
					            equipes = equipeBO.listarPorTreinador(idEscolhido);
					
					            System.out.println("\nEquipe criada com sucesso!");
					
					            for (int i = 0; i < equipes.size(); i++) {
					
					                equipe e = equipes.get(i);
					
					                System.out.println(
					                    (i + 1) + " - " + e.getNome()
					                    + " | ID: " + e.getId()
					                );
					            }
					
					            System.out.print("\nEscolha a equipe: ");
					
					            if (!scanner.hasNextInt()) {
					                System.out.println("Opcao invalida!");
					                scanner.nextLine();
					                break;
					            }
					
					            escolhaEquipe = scanner.nextInt();
					            scanner.nextLine();
					
					        } catch (Exception e) {
					            System.out.println("Erro: " + e.getMessage());
					            break;
					        }
					    }
					
					    // VALIDAR EQUIPE ESCOLHIDA
					    if (escolhaEquipe < 1 || escolhaEquipe > equipes.size()) {
					        System.out.println("Equipe invalida!");
					        break;
					    }
					
					    equipe equipeEscolhida = equipes.get(escolhaEquipe - 1);
					
					    System.out.println(
					        "\nEquipe selecionada: " + equipeEscolhida.getNome()
					    );
					
					    try {
					
					        int quantidade = pokemonBO.contarPokemonDaEquipe(
					            equipeEscolhida.getId()
					        );
					
					        if (quantidade >= 5) {
					            System.out.println("Essa equipe ja esta completa!");
					            break;
					        }
					
					        System.out.println("\n=== MONTANDO EQUIPE ===");
					
					        while (quantidade < 5) {
					
					            System.out.println(
					                "\nPokemon adicionados: " + quantidade + "/5"
					            );
					
					            System.out.print("Digite o nome ou ID do Pokemon: ");
					
					            String pesquisa = scanner.nextLine().trim();
					
					            if (pesquisa.isEmpty()) {
					                System.out.println("Digite um nome ou ID valido!");
					                continue;
					            }
					
					            pokemon pokemonEncontrado = null;
					
					            // CONSULTAR PRIMEIRO O BANCO
					            if (pesquisa.matches("\\d+")) {
					
					                pokemonEncontrado = pokemonBO.buscarPorId(
					                    Integer.parseInt(pesquisa)
					                );
					
					            } else {
					
					                pokemonEncontrado = pokemonBO.buscarPorNome(pesquisa);
					            }
					
					            // SE NAO EXISTIR, CONSULTAR A POKEAPI
					            if (pokemonEncontrado == null) {
					
					                System.out.println("\nConsultando a PokeAPI...");
					
					                PokemonDTO resultado = api.buscarPokemon(pesquisa);
					
					                pokemonEncontrado = new pokemon(
					                    resultado.getId(),
					                    resultado.getNome(),
					                    resultado.getAltura() / 10.0,
					                    resultado.getPeso() / 10.0,
					                    resultado.getImagemUrl()
					                );
					
					            } else {
					
					                System.out.println(
					                    "\nPokemon encontrado no banco de dados!"
					                );
					            }
					
					            System.out.println("\nPokemon encontrado!");
					            System.out.println(pokemonEncontrado);
					
					            System.out.print("Adicionar a equipe? (S/N): ");
					
					            String confirmar = scanner.nextLine();
					
					            if (confirmar.equalsIgnoreCase("S")) {
					
					                pokemonBO.adicionarNaEquipe(
					                    equipeEscolhida.getId(),
					                    pokemonEncontrado
					                );
					
					                quantidade = pokemonBO.contarPokemonDaEquipe(
					                    equipeEscolhida.getId()
					                );
					
					                System.out.println("Pokemon adicionado com sucesso!");
					
					            } else {
					
					                System.out.println("Pokemon nao adicionado.");
					            }
					        }
					
					        System.out.println("\n==============================");
					        System.out.println("       EQUIPE COMPLETA!");
					        System.out.println("==============================");
					        System.out.println("Equipe: " + equipeEscolhida.getNome());
					        System.out.println("5 Pokemon adicionados.");
					        System.out.println("Retornando ao menu principal...");
					
					    } catch (Exception e) {
					
					        System.out.println("Erro: " + e.getMessage());
					    }
					
					    break;
					}





						case 5: {
						
						    System.out.println("\n=== CONSULTAR EQUIPES E POKEMON ===");
						
						    ArrayList<treinador> treinadoresConsulta = treinadorBO.listar();
						
						    if (treinadoresConsulta.isEmpty()) {
						        System.out.println("Nenhum treinador cadastrado!");
						        break;
						    }
						
						    System.out.println("\n=== TREINADORES CADASTRADOS ===");
						
						    for (treinador t : treinadoresConsulta) {
						        System.out.println("ID: " + t.getId() + " | Nome: " + t.getNome());
						    }
						
						    System.out.print("\nDigite o ID do treinador: ");
						    int idTreinadorConsulta = scanner.nextInt();
						    scanner.nextLine();
						
						    treinador treinadorEscolhido = null;
						
						    for (treinador t : treinadoresConsulta) {
						        if (t.getId() == idTreinadorConsulta) {
						            treinadorEscolhido = t;
						            break;
						        }
						    }
						
						    if (treinadorEscolhido == null) {
						        System.out.println("Treinador nao encontrado!");
						        break;
						    }
						
						    ArrayList<equipe> equipesConsulta =
						        equipeBO.listarPorTreinador(idTreinadorConsulta);
						
						    if (equipesConsulta.isEmpty()) {
						        System.out.println("Esse treinador nao possui equipes!");
						        break;
						    }
						
						    System.out.println("\n=== EQUIPES DE " + treinadorEscolhido.getNome() + " ===");
						
						    for (equipe eq : equipesConsulta) {
						        System.out.println("ID: " + eq.getId() + " | Equipe: " + eq.getNome());
						    }
						
						    System.out.print("\nDigite o ID da equipe: ");
						    int idEquipeConsulta = scanner.nextInt();
						    scanner.nextLine();
						
						    equipe equipeEscolhidaConsulta = null;
						
						    for (equipe eq : equipesConsulta) {
						        if (eq.getId() == idEquipeConsulta) {
						            equipeEscolhidaConsulta = eq;
						            break;
						        }
						    }
						
						    if (equipeEscolhidaConsulta == null) {
						        System.out.println("Equipe nao encontrada!");
						        break;
						    }
						
						    ArrayList<pokemon> pokemonsConsulta =
						        pokemonBO.listarPorEquipe(equipeEscolhidaConsulta.getId());
						
						    System.out.println("\n================================");
						    System.out.println("TREINADOR: " + treinadorEscolhido.getNome());
						    System.out.println("EQUIPE: " + equipeEscolhidaConsulta.getNome());
						    System.out.println("================================");
						
						    if (pokemonsConsulta.isEmpty()) {
						        System.out.println("Nenhum Pokemon cadastrado nessa equipe.");
						    } else {
						        for (pokemon p : pokemonsConsulta) {
						            System.out.println(p);
						        }
						    }
						
						    System.out.println("\nTotal de Pokemon: " + pokemonsConsulta.size());
						
						    break;
						}


					case 6: {
					
					    System.out.println("\n=== REMOVER POKEMON DA EQUIPE ===");
					
					    ArrayList<treinador> treinadoresRemocao = treinadorBO.listar();
					
					    if (treinadoresRemocao.isEmpty()) {
					        System.out.println("Nenhum treinador cadastrado!");
					        break;
					    }
					
					    System.out.println("\n=== TREINADORES ===");
					
					    for (treinador t : treinadoresRemocao) {
					        System.out.println("ID: " + t.getId() + " | Nome: " + t.getNome());
					    }
					
					    System.out.print("\nDigite o ID do treinador: ");
					    int idTreinadorRemocao = scanner.nextInt();
					    scanner.nextLine();
					
					    treinador treinadorRemocao = null;
					
					    for (treinador t : treinadoresRemocao) {
					        if (t.getId() == idTreinadorRemocao) {
					            treinadorRemocao = t;
					            break;
					        }
					    }
					
					    if (treinadorRemocao == null) {
					        System.out.println("Treinador nao encontrado!");
					        break;
					    }
					
					    ArrayList<equipe> equipesRemocao =
					        equipeBO.listarPorTreinador(idTreinadorRemocao);
					
					    if (equipesRemocao.isEmpty()) {
					        System.out.println("Esse treinador nao possui equipes!");
					        break;
					    }
					
					    System.out.println("\n=== EQUIPES DE " + treinadorRemocao.getNome() + " ===");
					
					    for (equipe eq : equipesRemocao) {
					        System.out.println("ID: " + eq.getId() + " | Nome: " + eq.getNome());
					    }
					
					    System.out.print("\nDigite o ID da equipe: ");
					    int idEquipeRemocao = scanner.nextInt();
					    scanner.nextLine();
					
					    equipe equipeRemocao = null;
					
					    for (equipe eq : equipesRemocao) {
					        if (eq.getId() == idEquipeRemocao) {
					            equipeRemocao = eq;
					            break;
					        }
					    }
					
					    if (equipeRemocao == null) {
					        System.out.println("Equipe nao encontrada!");
					        break;
					    }
					
					    ArrayList<pokemon> pokemonsRemocao =
					        pokemonBO.listarPorEquipe(equipeRemocao.getId());
					
					    if (pokemonsRemocao.isEmpty()) {
					        System.out.println("Essa equipe nao possui Pokemon!");
					        break;
					    }
					
					    System.out.println("\n=== POKEMON DA EQUIPE ===");
					
					    for (pokemon p : pokemonsRemocao) {
					        System.out.println(p);
					    }
					

						System.out.print("\nDigite o nome do Pokemon que deseja remover: ");
						String nomePokemonRemocao = scanner.nextLine().trim();
						
						pokemon pokemonEscolhido = null;
						
						for (pokemon p : pokemonsRemocao) {
						    if (p.getNome().equalsIgnoreCase(nomePokemonRemocao)) {
						        pokemonEscolhido = p;
						        break;
						    }
						}
						
						if (pokemonEscolhido == null) {
						    System.out.println("Esse Pokemon nao pertence a equipe!");
						    break;
						}
						
						pokemonBO.removerDaEquipe(
						    equipeRemocao.getId(),
						    pokemonEscolhido.getId()
						);

					
					    System.out.println("\nPokemon removido da equipe com sucesso!");
					
					    break;
					}


					case 7: {
					
					    int opcaoEdicao;
					
					    do {
					        System.out.println("\n=== EDITAR EQUIPE ===");
					        System.out.println("1 - Editar nome da equipe");
					        System.out.println("2 - Editar Pokemon da equipe");
					        System.out.println("0 - Voltar ao menu principal");
					        System.out.print("Escolha uma opcao: ");
					
					        opcaoEdicao = scanner.nextInt();
					        scanner.nextLine();
					
					        switch (opcaoEdicao) {
					

								case 1: {
								
								    System.out.println("\n=== EDITAR NOME DA EQUIPE ===");
								
								    ArrayList<treinador> treinadoresEdicao = treinadorBO.listar();
								
								    if (treinadoresEdicao.isEmpty()) {
								        System.out.println("Nenhum treinador cadastrado!");
								        break;
								    }
								
								    for (treinador t : treinadoresEdicao) {
								        System.out.println("ID: " + t.getId() + " | Nome: " + t.getNome());
								    }
								
								    System.out.print("\nDigite o ID do treinador: ");
								    int idTreinadorEdicao = scanner.nextInt();
								    scanner.nextLine();
								
								    treinador treinadorEdicao = null;
								
								    for (treinador t : treinadoresEdicao) {
								        if (t.getId() == idTreinadorEdicao) {
								            treinadorEdicao = t;
								            break;
								        }
								    }
								
								    if (treinadorEdicao == null) {
								        System.out.println("Treinador nao encontrado!");
								        break;
								    }
								
								    ArrayList<equipe> equipesEdicao =
								        equipeBO.listarPorTreinador(idTreinadorEdicao);
								
								    if (equipesEdicao.isEmpty()) {
								        System.out.println("Esse treinador nao possui equipes!");
								        break;
								    }
								
								    System.out.println("\n=== EQUIPES DE " + treinadorEdicao.getNome() + " ===");
								
								    for (equipe eq : equipesEdicao) {
								        System.out.println("ID: " + eq.getId() + " | Nome: " + eq.getNome());
								    }
								
								    System.out.print("\nDigite o ID da equipe: ");
								    int idEquipeEdicao = scanner.nextInt();
								    scanner.nextLine();
								
								    equipe equipeEscolhidaEdicao = null;
								
								    for (equipe eq : equipesEdicao) {
								        if (eq.getId() == idEquipeEdicao) {
								            equipeEscolhidaEdicao = eq;
								            break;
								        }
								    }
								
								    if (equipeEscolhidaEdicao == null) {
								        System.out.println("Equipe nao encontrada!");
								        break;
								    }
								
								    System.out.println("\nNome atual: " + equipeEscolhidaEdicao.getNome());
								
								    System.out.print("Digite o novo nome: ");
								    String novoNomeEquipe = scanner.nextLine();
								
								    equipeBO.atualizarNome(
								        equipeEscolhidaEdicao.getId(),
								        novoNomeEquipe
								    );
								
								    System.out.println("\nNome atualizado com sucesso!");
								
								    break;
								}
								
								case 2: {
								
								    System.out.println("\n=== EDITAR POKEMON DA EQUIPE ===");
								
								    ArrayList<treinador> treinadoresPokemon = treinadorBO.listar();
								
								    if (treinadoresPokemon.isEmpty()) {
								        System.out.println("Nenhum treinador cadastrado!");
								        break;
								    }
								
								    for (treinador t : treinadoresPokemon) {
								        System.out.println("ID: " + t.getId() + " | Nome: " + t.getNome());
								    }
								
								    System.out.print("\nDigite o ID do treinador: ");
								    int idTreinadorPokemon = scanner.nextInt();
								    scanner.nextLine();
								
								    treinador treinadorPokemon = null;
								
								    for (treinador t : treinadoresPokemon) {
								        if (t.getId() == idTreinadorPokemon) {
								            treinadorPokemon = t;
								            break;
								        }
								    }
								
								    if (treinadorPokemon == null) {
								        System.out.println("Treinador nao encontrado!");
								        break;
								    }
								
								    ArrayList<equipe> equipesPokemon =
								        equipeBO.listarPorTreinador(idTreinadorPokemon);
								
								    if (equipesPokemon.isEmpty()) {
								        System.out.println("Esse treinador nao possui equipes!");
								        break;
								    }
								
								    System.out.println("\n=== EQUIPES DE " + treinadorPokemon.getNome() + " ===");
								
								    for (equipe eq : equipesPokemon) {
								        System.out.println("ID: " + eq.getId() + " | Nome: " + eq.getNome());
								    }
								
								    System.out.print("\nDigite o ID da equipe: ");
								    int idEquipePokemon = scanner.nextInt();
								    scanner.nextLine();
								
								    equipe equipePokemon = null;
								
								    for (equipe eq : equipesPokemon) {
								        if (eq.getId() == idEquipePokemon) {
								            equipePokemon = eq;
								            break;
								        }
								    }
								
								    if (equipePokemon == null) {
								        System.out.println("Equipe nao encontrada!");
								        break;
								    }
								
								    ArrayList<pokemon> listaPokemon =
								        pokemonBO.listarPorEquipe(equipePokemon.getId());
								
								    if (listaPokemon.isEmpty()) {
								        System.out.println("Essa equipe nao possui Pokemon!");
								        break;
								    }
								
								    System.out.println("\n=== POKEMON ATUAIS ===");
								
								    for (pokemon p : listaPokemon) {
								        System.out.println(p);
								    }
								
								    System.out.print("\nDigite o nome do Pokemon que deseja substituir: ");
								    String nomeAntigo = scanner.nextLine().trim();
								
								    pokemon pokemonAntigo = null;
								
								    for (pokemon p : listaPokemon) {
								        if (p.getNome().equalsIgnoreCase(nomeAntigo)) {
								            pokemonAntigo = p;
								            break;
								        }
								    }
								
								    if (pokemonAntigo == null) {
								        System.out.println("Pokemon nao encontrado nessa equipe!");
								        break;
								    }
								
								    System.out.print("\nDigite o nome do novo Pokemon: ");
								    String nomeNovo = scanner.nextLine().trim();
								
								    if (nomeNovo.isEmpty()) {
								        System.out.println("Nome invalido!");
								        break;
								    }
								
								    try {
								
								        PokemonApiService apiEdicao = new PokemonApiService();
								
								        PokemonDTO resultado = apiEdicao.buscarPokemon(nomeNovo);
								
								        if (resultado == null) {
								            System.out.println("Pokemon nao encontrado na PokeAPI!");
								            break;
								        }
								
								        pokemon novoPokemon = new pokemon(
								            resultado.getId(),
								            resultado.getNome(),
								            resultado.getAltura() / 10.0,
								            resultado.getPeso() / 10.0,
								            resultado.getImagemUrl()
								        );
								
								        boolean duplicado = false;
								
								        for (pokemon p : listaPokemon) {
								            if (p.getId() == novoPokemon.getId()) {
								                duplicado = true;
								                break;
								            }
								        }
								
								        if (duplicado) {
								            System.out.println("Esse Pokemon ja esta na equipe!");
								            break;
								        }
								
								        System.out.println("\n=== CONFIRMAR SUBSTITUICAO ===");
								        System.out.println("Pokemon antigo: " + pokemonAntigo.getNome());
								        System.out.println("Pokemon novo: " + novoPokemon.getNome());
								
								        System.out.print("\nDeseja confirmar? (S/N): ");
								        String confirmacao = scanner.nextLine();
								
								        if (confirmacao.equalsIgnoreCase("S")) {
								
								            pokemonBO.substituirNaEquipe(
								                equipePokemon.getId(),
								                pokemonAntigo.getId(),
								                novoPokemon
								            );
								
								            System.out.println("\nPokemon substituido com sucesso!");
								
								        } else {
								            System.out.println("\nSubstituicao cancelada!");
								        }
								
								    } catch (Exception e) {
								        System.out.println("Erro ao substituir Pokemon: " + e.getMessage());
								    }
								
								    break;
								}

					
					            case 0:
					                System.out.println("Voltando ao menu principal...");
					                break;
					
					            default:
					                System.out.println("Opcao invalida!");
					        }
					
					    } while (opcaoEdicao != 0);
					
					    break;
					}


				case 8: {
				
				    System.out.println("\n=== EXCLUIR EQUIPE ===");
				
				    ArrayList<treinador> treinadoresExclusao = treinadorBO.listar();
				
				    if (treinadoresExclusao.isEmpty()) {
				        System.out.println("Nenhum treinador cadastrado!");
				        break;
				    }
				
				    System.out.println("\n=== TREINADORES ===");
				
				    for (treinador t : treinadoresExclusao) {
				        System.out.println("ID: " + t.getId() + " | Nome: " + t.getNome());
				    }
				
				    System.out.print("\nDigite o ID do treinador: ");
				    int idTreinadorExclusao = scanner.nextInt();
				    scanner.nextLine();
				
				    treinador treinadorExclusao = null;
				
				    for (treinador t : treinadoresExclusao) {
				        if (t.getId() == idTreinadorExclusao) {
				            treinadorExclusao = t;
				            break;
				        }
				    }
				
				    if (treinadorExclusao == null) {
				        System.out.println("Treinador nao encontrado!");
				        break;
				    }
				
				    ArrayList<equipe> equipesExclusao =
				        equipeBO.listarPorTreinador(idTreinadorExclusao);
				
				    if (equipesExclusao.isEmpty()) {
				        System.out.println("Esse treinador nao possui equipes!");
				        break;
				    }
				
				    System.out.println("\n=== EQUIPES DE " + treinadorExclusao.getNome() + " ===");
				
				    for (equipe eq : equipesExclusao) {
				        System.out.println("ID: " + eq.getId() + " | Nome: " + eq.getNome());
				    }
				
				    System.out.print("\nDigite o ID da equipe que deseja excluir: ");
				    int idEquipeExclusao = scanner.nextInt();
				    scanner.nextLine();
				
				    equipe equipeExclusao = null;
				
				    for (equipe eq : equipesExclusao) {
				        if (eq.getId() == idEquipeExclusao) {
				            equipeExclusao = eq;
				            break;
				        }
				    }
				
				    if (equipeExclusao == null) {
				        System.out.println("Equipe nao encontrada!");
				        break;
				    }
				
				    System.out.println("\n=== CONFIRMAR EXCLUSAO ===");
				    System.out.println("Treinador: " + treinadorExclusao.getNome());
				    System.out.println("Equipe: " + equipeExclusao.getNome());
				    System.out.println("\nATENCAO: Essa acao nao pode ser desfeita!");
				
				    System.out.print("\nDeseja realmente excluir? (S/N): ");
				    String confirmacaoExclusao = scanner.nextLine();
				
				    if (confirmacaoExclusao.equalsIgnoreCase("S")) {
				
				        equipeBO.excluir(equipeExclusao.getId());
				
				        System.out.println("\nEquipe excluida com sucesso!");
				
				    } else {
				        System.out.println("\nExclusao cancelada!");
				    }
				
				    break;
				}
	
				case 9: {
				    try {

				        estatisticaBO estatisticas = new estatisticaBO();

				        estatisticas.importarEstatisticas();

				    } catch (Exception e) {

				        System.out.println("Erro na importacao: " + e.getMessage());

				    }

				    break;
				}	
				
				case 10: {
				    try {
				        estatisticaBO estatisticas = new estatisticaBO();

				        System.out.print("Digite o formato (ex: ou): ");
				        String formato = scanner.nextLine();

				        System.out.print("Digite o mes (ex: 2026-10): ");
				        String mes = scanner.nextLine();

				        System.out.print("Quantos Pokemon deseja visualizar? ");
				        int limite = Integer.parseInt(scanner.nextLine());

				        estatisticas.exibirRanking(formato, mes, limite);

				    } catch (Exception e) {
				        System.out.println("Erro ao consultar ranking: " + e.getMessage());
				    }

				    break;
				}
				case 11: {
				    try {
				        estatisticaBO estatisticas = new estatisticaBO();

				        System.out.print("Digite o formato (ex: ou): ");
				        String formato = scanner.nextLine();

				        System.out.print("Digite o mes (ex: 2026-10): ");
				        String mes = scanner.nextLine();

				        estatisticas.exibirRankingCompleto(formato, mes);

				    } catch (Exception e) {
				        System.out.println("Erro ao consultar ranking completo: "
				                + e.getMessage());
				    }

				    break;
				}
				

					case 12: {
					
					    System.out.println("\n===== ANALISE COMPETITIVA DA EQUIPE =====");
					
					    // LISTAR TREINADORES
					    ArrayList<treinador> treinadoresAnalise = treinadorBO.listar();
					
					    if (treinadoresAnalise.isEmpty()) {
					        System.out.println("Nenhum treinador cadastrado!");
					        break;
					    }
					
					    System.out.println("\n===== TREINADORES =====");
					
					    for (treinador t : treinadoresAnalise) {
					        System.out.println("ID: " + t.getId() + " | Nome: " + t.getNome());
					    }
					
					    // ESCOLHER TREINADOR
					    System.out.print("\nDigite o ID do treinador: ");
					    int idTreinadorAnalise = scanner.nextInt();
					    scanner.nextLine();
					
					    boolean treinadorExisteAnalise = false;
					
					    for (treinador t : treinadoresAnalise) {
					        if (t.getId() == idTreinadorAnalise) {
					            treinadorExisteAnalise = true;
					            break;
					        }
					    }
					
					    if (!treinadorExisteAnalise) {
					        System.out.println("Treinador nao encontrado!");
					        break;
					    }
					
					    // LISTAR EQUIPES DO TREINADOR
					    ArrayList<equipe> equipesAnalise =
					            equipeBO.listarPorTreinador(idTreinadorAnalise);
					
					    if (equipesAnalise.isEmpty()) {
					        System.out.println("Esse treinador nao possui equipes!");
					        break;
					    }
					
					    System.out.println("\n===== EQUIPES =====");
					
					    for (equipe eq : equipesAnalise) {
					        System.out.println("ID: " + eq.getId() + " | Equipe: " + eq.getNome());
					    }
					
					    // ESCOLHER EQUIPE
					    System.out.print("\nDigite o ID da equipe: ");
					    int idEquipeAnalise = scanner.nextInt();
					    scanner.nextLine();
					
					    boolean equipeExisteAnalise = false;
					
					    for (equipe eq : equipesAnalise) {
					        if (eq.getId() == idEquipeAnalise) {
					            equipeExisteAnalise = true;
					            break;
					        }
					    }
					
					    if (!equipeExisteAnalise) {
					        System.out.println("Equipe nao encontrada!");
					        break;
					    }
					
					    // BUSCAR POKEMON DA EQUIPE
					    ArrayList<pokemon> pokemonsAnalise =
					            pokemonBO.listarPorEquipe(idEquipeAnalise);
					
					    if (pokemonsAnalise.isEmpty()) {
					        System.out.println("Essa equipe nao possui Pokemon!");
					        break;
					    }
					
					    System.out.println("\n===== POKEMON DA EQUIPE =====");
					
					    for (pokemon p : pokemonsAnalise) {
					        System.out.println(p);
					    }
					
					    // INFORMAR FORMATO E MES
					    System.out.print("\nDigite o formato competitivo (ex: ou): ");
					    String formatoAnalise = scanner.nextLine();
					
					    System.out.print("Digite o mes de referencia (ex: 2026-10): ");
					    String mesAnalise = scanner.nextLine();
					
					    // REALIZAR ANALISE
					    estatisticaBO estatisticaAnalise = new estatisticaBO();

					    try {

					        // ANALISE COMPETITIVA
					        estatisticaAnalise.analisarEquipe(
					            pokemonsAnalise,
					            formatoAnalise,
					            mesAnalise
					        );

					        // ANALISE DE TIPOS
					        estatisticaAnalise.analisarTiposEquipe(
					            pokemonsAnalise
					        );

					        // ANALISE DE FRAQUEZAS
					        estatisticaAnalise.analisarFraquezasEquipe(
					            pokemonsAnalise
					        );
					     
					        System.out.println("\nGerando relatorio Excel...");

					        try {

					            relatorioExcel relatorio = new relatorioExcel();

					            relatorio.gerarRelatorio(pokemonsAnalise);

					            System.out.println(
					                "\nArquivo relatorio_pokestats.xlsx gerado com sucesso!");

					        } catch (Exception e) {

					            System.out.println(
					                "Erro ao gerar relatorio: " + e.getMessage());

					            e.printStackTrace();
					        }
					        
					    } catch (Exception e) {
					        System.out.println("Erro ao realizar analise: " + e.getMessage());
					    }
					
					    break;
					}

                // SAIR
                case 13:

                    System.out.println("\nEncerrando o PokeStats...");

                    break;

                default:

                    System.out.println("Opcao invalida!");

            }
        }

        scanner.close();
    }
}
