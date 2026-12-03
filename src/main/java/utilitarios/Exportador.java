package utilitarios;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class Exportador {

    public static void exportar(Window tela, String[] colunas, ArrayList<String[]> linhas, String separador) {
        JFileChooser seletor = new JFileChooser();
        seletor.setFileFilter(new FileNameExtensionFilter("Arquivos CSV (*.csv)", "csv"));

        if (seletor.showSaveDialog(tela) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File arquivo = seletor.getSelectedFile();

        if (!arquivo.getName().toLowerCase().endsWith(".csv")) {
            arquivo = new File(arquivo.getAbsolutePath() + ".csv");
        }

        try (PrintWriter writer = new PrintWriter(arquivo, StandardCharsets.UTF_8)) {
            writer.print('\uFEFF');
            writer.println("\"" + String.join("\"" + separador + "\"", colunas) + "\"");

            for(String[] linha : linhas) {
                writer.println("\"" + String.join("\"" + separador + "\"", linha) + "\"");
            }

            UtilidadesTelas.mensagemInformacao(
                    tela,
                    "O CSV foi exportado com sucesso!",
                    "Sucesso"
            );

            tela.dispose();

        } catch (IOException e) {
            UtilidadesTelas.mensagemErro(
                    tela,
                    "Erro ao salvar: " + e.getMessage(),
                    "Erro");
        }
    }
}
