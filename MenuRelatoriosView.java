package view;

import controller.GeradorRelatorio;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;

public class MenuRelatoriosView {

    public void acaoGerarRelatorio(GeradorRelatorio gerador) {
        if (gerador == null) {
            JOptionPane.showMessageDialog(
                    null,
                    "Gerador de relatórios não inicializado.",
                    "Erro",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        String[] periodos = {"DIARIO", "SEMANAL", "MENSAL", "ANUAL"};

        String periodo = (String) JOptionPane.showInputDialog(
                null,
                "Escolha o período do relatório:",
                "Período do Relatório",
                JOptionPane.PLAIN_MESSAGE,
                null,
                periodos,
                "DIARIO"
        );
        if (periodo == null) {
            return;
        }

        String conteudo = gerador.gerar(periodo, LocalDate.now());

        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("relatorio_" + periodo + "_" + LocalDate.now() + ".txt"));

        if (chooser.showSaveDialog(null) == JFileChooser.APPROVE_OPTION) {
            try {
                File salvo = gerador.salvarTxt(conteudo, chooser.getSelectedFile());
                JOptionPane.showMessageDialog(
                        null,
                        "Relatório salvo em:\n" + salvo.getAbsolutePath(),
                        "Sucesso",
                        JOptionPane.INFORMATION_MESSAGE
                );
            } catch (IOException e) {
                JOptionPane.showMessageDialog(
                        null,
                        "Erro ao salvar relatório: " + e.getMessage(),
                        "Erro",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }
}