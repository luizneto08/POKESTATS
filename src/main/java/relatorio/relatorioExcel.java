
package relatorio;

import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.URL;
import java.util.List;
import java.util.Map;

import dao.estatisticaDAO;
import model.pokemon;
import api.PokemonApiService;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class relatorioExcel {

    private final estatisticaDAO estatisticaDao = new estatisticaDAO();
    private final PokemonApiService pokemonApi = new PokemonApiService();

    private final String[] formatos = {
        "championssingles",
        "ou",
        "champions",
        "doublesou",
        "vgc"
    };

    public void gerarRelatorio(List<pokemon> pokemons) throws Exception {

        if (pokemons == null || pokemons.isEmpty()) {
            throw new Exception("A equipe nao possui Pokemon.");
        }

        try (Workbook workbook = new XSSFWorkbook()) {

            CellStyle titulo = criarEstilo(
                    workbook, IndexedColors.DARK_BLUE, true, 18);

            CellStyle secao = criarEstilo(
                    workbook, IndexedColors.LIGHT_CORNFLOWER_BLUE, true, 12);

            CellStyle cabecalho = criarEstilo(
                    workbook, IndexedColors.GREY_50_PERCENT, true, 11);

            CellStyle normal = criarEstilo(
                    workbook, IndexedColors.WHITE, false, 10);

            CellStyle fraqueza = criarEstilo(
                    workbook, IndexedColors.ROSE, false, 10);

            CellStyle resistencia = criarEstilo(
                    workbook, IndexedColors.LIGHT_GREEN, false, 10);

            CellStyle imunidade = criarEstilo(
                    workbook, IndexedColors.LIGHT_CORNFLOWER_BLUE, false, 10);

            CellStyle percentual = criarEstilo(
                    workbook, IndexedColors.WHITE, false, 10);

            percentual.setDataFormat(
                    workbook.createDataFormat().getFormat("0.0\"%\""));

            for (pokemon p : pokemons) {

                String nomeAba = p.getNome();

                if (nomeAba.length() > 31) {
                    nomeAba = nomeAba.substring(0, 31);
                }

                nomeAba = nomeAba.replaceAll("[\\\\/?*\\[\\]:]", "_");

                Sheet planilha = workbook.createSheet(nomeAba);

                planilha.setDisplayGridlines(true);
                planilha.setZoom(90);

                planilha.setColumnWidth(0, 11000);
                planilha.setColumnWidth(1, 7500);
                planilha.setColumnWidth(2, 5000);
                planilha.setColumnWidth(3, 1200);
                planilha.setColumnWidth(4, 6500);

                int linha = 0;

                // IDENTIFICACAO

                criarFaixa(planilha, linha++, p.getNome().toUpperCase(),
                        titulo);

                criarDado(planilha, linha++,
                        "Numero da Pokedex",
                        String.valueOf(p.getId()), normal, normal);

                // IMAGEM DO POKEMON

                inserirImagem(planilha, p.getImagem_url(), workbook, 4, 0);

                linha++;

                // ANALISE DEFENSIVA

                criarFaixa(planilha, linha++,
                        "ANALISE DEFENSIVA", secao);

                try {

                    Map<String, Double> fraquezas =
                            pokemonApi.buscarFraquezas(p.getNome());

                    linha = criarCategoria(
                            planilha, linha, "Fraquezas",
                            fraquezas, 1.0, true, fraqueza, cabecalho);

                    linha++;

                    linha = criarCategoria(
                            planilha, linha, "Resistencias",
                            fraquezas, 1.0, false, resistencia, cabecalho);

                    linha++;

                    linha = criarImunidades(
                            planilha, linha, fraquezas,
                            imunidade, cabecalho);

                } catch (Exception e) {

                    criarDado(planilha, linha++,
                            "Erro ao consultar tipos",
                            e.getMessage(), normal, normal);
                }

                linha += 2;

                // ANALISE COMPETITIVA

                criarFaixa(planilha, linha++,
                        "ANALISE COMPETITIVA", secao);

                for (String formato : formatos) {

                    criarFaixa(planilha, linha++,
                            formato.toUpperCase(), secao);

                    String mes = estatisticaDao.buscarUltimoMes(
                            p.getId(), formato);

                    if (mes == null) {

                        criarDado(planilha, linha++,
                                "Situacao",
                                "Sem registros competitivos",
                                normal, normal);

                        criarDado(planilha, linha++,
                                "Ataques",
                                "Sem ataques registrados",
                                normal, normal);

                        linha++;
                        continue;
                    }

                    criarDado(planilha, linha++,
                            "Mes de referencia", mes,
                            normal, normal);

                    Double uso = estatisticaDao.buscarPercentualPokemon(
                            p.getId(), formato, mes);

                    if (uso != null) {

                        criarDadoPercentual(planilha, linha++,
                                "Utilizacao competitiva",
                                uso, normal, percentual);

                    } else {

                        criarDado(planilha, linha++,
                                "Utilizacao",
                                "Sem percentual disponivel",
                                normal, normal);
                    }

                    Map<String, Double> movimentos =
                            estatisticaDao.buscarMovimentos(
                                    p.getId(), formato, mes);

                    if (movimentos.isEmpty()) {

                        criarDado(planilha, linha++,
                                "Ataques",
                                "Sem ataques registrados",
                                normal, normal);

                    } else {

                        criarCabecalho(planilha, linha++,
                                "Ataques mais utilizados",
                                "Percentual de uso", cabecalho);

                        for (Map.Entry<String, Double> movimento
                                : movimentos.entrySet()) {

                            criarDadoPercentual(planilha, linha++,
                                    formatarNome(movimento.getKey()),
                                    movimento.getValue(),
                                    normal, percentual);
                        }
                    }

                    linha++;
                }

                planilha.createFreezePane(0, 1);
            }

            // GERAR ARQUIVO

            try (FileOutputStream arquivo =
                    new FileOutputStream("relatorio_pokestats.xlsx")) {

                workbook.write(arquivo);
            }
        }

        System.out.println(
                "Relatorio Pokestats criado com sucesso!");
    }

    // INSERIR IMAGEM NA PLANILHA

    private void inserirImagem(
            Sheet planilha,
            String imagemUrl,
            Workbook workbook,
            int coluna,
            int linha) {

        if (imagemUrl == null || imagemUrl.isBlank()) {
            return;
        }

        try (InputStream entrada =
                new URL(imagemUrl).openStream()) {

            byte[] imagem = entrada.readAllBytes();

            int tipoImagem = Workbook.PICTURE_TYPE_PNG;

            if (imagemUrl.toLowerCase().contains(".jpg")
                    || imagemUrl.toLowerCase().contains(".jpeg")) {
                tipoImagem = Workbook.PICTURE_TYPE_JPEG;
            }

            int imagemId = workbook.addPicture(imagem, tipoImagem);

            CreationHelper helper = workbook.getCreationHelper();

            Drawing<?> desenho = planilha.createDrawingPatriarch();

            ClientAnchor ancora = helper.createClientAnchor();

            ancora.setCol1(coluna);
            ancora.setRow1(linha);
            ancora.setCol2(coluna + 1);
            ancora.setRow2(linha + 5);

            desenho.createPicture(ancora, imagemId);

            for (int i = linha; i < linha + 5; i++) {
                Row linhaExcel = planilha.getRow(i);

                if (linhaExcel == null) {
                    linhaExcel = planilha.createRow(i);
                }

                linhaExcel.setHeightInPoints(25);
            }

        } catch (Exception e) {

            System.out.println(
                    "Nao foi possivel carregar a imagem de "
                    + planilha.getSheetName() + ": "
                    + e.getMessage());
        }
    }

    private CellStyle criarEstilo(
            Workbook workbook,
            IndexedColors cor,
            boolean negrito,
            int tamanho) {

        CellStyle estilo = workbook.createCellStyle();

        Font fonte = workbook.createFont();
        fonte.setBold(negrito);
        fonte.setFontHeightInPoints((short) tamanho);

        if (cor == IndexedColors.DARK_BLUE
                || cor == IndexedColors.GREY_50_PERCENT) {
            fonte.setColor(IndexedColors.WHITE.getIndex());
        }

        estilo.setFont(fonte);
        estilo.setFillForegroundColor(cor.getIndex());
        estilo.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        estilo.setVerticalAlignment(VerticalAlignment.CENTER);

        estilo.setBorderBottom(BorderStyle.THIN);
        estilo.setBorderTop(BorderStyle.THIN);
        estilo.setBorderLeft(BorderStyle.THIN);
        estilo.setBorderRight(BorderStyle.THIN);

        return estilo;
    }

    private void criarFaixa(
            Sheet planilha,
            int numero,
            String texto,
            CellStyle estilo) {

        Row linha = planilha.createRow(numero);

        for (int i = 0; i < 3; i++) {
            linha.createCell(i).setCellStyle(estilo);
        }

        linha.getCell(0).setCellValue(texto);

        planilha.addMergedRegion(
                new CellRangeAddress(numero, numero, 0, 2));

        linha.setHeightInPoints(30);
    }

    private void criarCabecalho(
            Sheet planilha,
            int numero,
            String coluna1,
            String coluna2,
            CellStyle estilo) {

        Row linha = planilha.createRow(numero);

        linha.createCell(0).setCellValue(coluna1);
        linha.createCell(1).setCellValue(coluna2);

        linha.getCell(0).setCellStyle(estilo);
        linha.getCell(1).setCellStyle(estilo);

        linha.setHeightInPoints(25);
    }

    private void criarDado(
            Sheet planilha,
            int numero,
            String valor1,
            String valor2,
            CellStyle estilo1,
            CellStyle estilo2) {

        Row linha = planilha.createRow(numero);

        linha.createCell(0).setCellValue(valor1);
        linha.createCell(1).setCellValue(valor2);

        linha.getCell(0).setCellStyle(estilo1);
        linha.getCell(1).setCellStyle(estilo2);

        linha.setHeightInPoints(24);
    }

    private void criarDadoPercentual(
            Sheet planilha,
            int numero,
            String nome,
            double uso,
            CellStyle estilo1,
            CellStyle estilo2) {

        Row linha = planilha.createRow(numero);

        linha.createCell(0).setCellValue(nome);
        linha.createCell(1).setCellValue(uso);

        linha.getCell(0).setCellStyle(estilo1);
        linha.getCell(1).setCellStyle(estilo2);

        linha.setHeightInPoints(24);
    }

    private int criarCategoria(
            Sheet planilha,
            int linha,
            String nome,
            Map<String, Double> tipos,
            double limite,
            boolean maior,
            CellStyle estilo,
            CellStyle cabecalho) {

        criarCabecalho(planilha, linha++,
                nome, "Multiplicador", cabecalho);

        boolean encontrou = false;

        for (Map.Entry<String, Double> tipo : tipos.entrySet()) {

            double valor = tipo.getValue();

            if ((maior && valor > limite)
                    || (!maior && valor > 0 && valor < limite)) {

                criarDado(planilha, linha++,
                        formatarNome(tipo.getKey()),
                        valor + "x", estilo, estilo);

                encontrou = true;
            }
        }

        if (!encontrou) {
            criarDado(planilha, linha++,
                    "Nenhum", "-", estilo, estilo);
        }

        return linha;
    }

    private int criarImunidades(
            Sheet planilha,
            int linha,
            Map<String, Double> tipos,
            CellStyle estilo,
            CellStyle cabecalho) {

        criarCabecalho(planilha, linha++,
                "Imunidades", "Multiplicador", cabecalho);

        boolean encontrou = false;

        for (Map.Entry<String, Double> tipo : tipos.entrySet()) {

            if (tipo.getValue() == 0.0) {

                criarDado(planilha, linha++,
                        formatarNome(tipo.getKey()),
                        "0x", estilo, estilo);

                encontrou = true;
            }
        }

        if (!encontrou) {
            criarDado(planilha, linha++,
                    "Nenhuma", "-", estilo, estilo);
        }

        return linha;
    }

    private String formatarNome(String nome) {

        if (nome == null || nome.isBlank()) {
            return "";
        }

        String[] partes = nome.replace("-", " ").split(" ");
        StringBuilder resultado = new StringBuilder();

        for (String parte : partes) {

            if (parte.isEmpty()) {
                continue;
            }

            if (resultado.length() > 0) {
                resultado.append(" ");
            }

            resultado.append(
                    parte.substring(0, 1).toUpperCase());

            resultado.append(
                    parte.substring(1).toLowerCase());
        }

        return resultado.toString();
    }
}
