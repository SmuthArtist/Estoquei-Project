package view;

import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.function.Function;


 // Utilidades compartilhadas pelas telas: diálogos amigáveis e formatação.
 
public final class UtilView {

    private static final Locale PT_BR = Locale.of("pt", "BR");
    private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private UtilView() {
    }

    /** Formata um valor em reais, ex.: "R$ 12,50". */
    public static String moeda(double valor) {
        return String.format(PT_BR, "R$ %,.2f", valor);
    }

    public static String dataHora(LocalDateTime data) {
        return data == null ? "" : data.format(DATA_HORA);
    }

    /** Liga uma coluna a um texto calculado a partir da linha. */
    public static <T> void coluna(TableColumn<T, String> coluna, Function<T, String> valor) {
        coluna.setCellValueFactory(d -> new SimpleStringProperty(valor.apply(d.getValue())));
        coluna.setSortable(false);
    }

    /** Mostra uma exceção como mensagem amigável (nunca o stack trace). */
    public static void erro(Throwable e) {
        mostrar(Alert.AlertType.ERROR, "Não foi possível concluir", mensagem(e));
    }

    public static void aviso(String mensagem) {
        mostrar(Alert.AlertType.WARNING, "Atenção", mensagem);
    }

    public static void info(String mensagem) {
        mostrar(Alert.AlertType.INFORMATION, "Pronto", mensagem);
    }

    /** Pergunta Sim/Não ao usuário. */
    public static boolean confirmar(String pergunta) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, pergunta, ButtonType.YES, ButtonType.NO);
        alerta.setTitle("Confirmar");
        alerta.setHeaderText(null);
        return alerta.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }

    private static void mostrar(Alert.AlertType tipo, String titulo, String mensagem) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensagem);
        alerta.showAndWait();
    }

    /* Mensagens de exceções. */
    private static String mensagem(Throwable e) {
        String pacote = e.getClass().getPackageName();
        boolean dominio = e instanceof IllegalArgumentException
                || e instanceof IllegalStateException
                || pacote.equals("model");
        String texto = e.getMessage();
        if (dominio && texto != null && !texto.isBlank()) {
            return texto;
        }
        return "Ocorreu um erro inesperado. Tente novamente.";
    }
}
