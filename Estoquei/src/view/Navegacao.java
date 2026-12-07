package view;

import controller.ContaController;
import controller.EstoqueController;
import controller.FornecedorController;
import controller.GeradorRelatorio;
import controller.PrecoController;
import controller.VendaController;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXMLLoader;
import javafx.scene.Group;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import model.Conta;
import model.Perfil;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.format.DateTimeFormatter;

/*
  Troca de telas. Guarda a janela, os controllers e o usuário logado
  para que qualquer tela consiga abrir as outras.
  As telas têm tamanho fixo (1280 x 800) e são reduzidas para caber na janela.
*/
public class Navegacao {

    private static final double LARGURA = 1280;
    private static final double ALTURA = 800;

    private static Stage janela;
    private static EstoqueController estoque;
    private static PrecoController precos;
    private static FornecedorController fornecedores;
    private static GeradorRelatorio relatorios;
    private static VendaController vendas;

    private static ContaController contas;
    private static Conta usuario;
    private static String senhaUsuario = "";

    private Navegacao() {
    }

    /** Chamado uma vez pelo Main. */
    public static void iniciar(Stage stage, ContaController c, EstoqueController e, PrecoController p,
                               FornecedorController f, GeradorRelatorio r, VendaController v) {
        janela = stage;
        contas = c;
        estoque = e;
        precos = p;
        fornecedores = f;
        relatorios = r;
        vendas = v;
    }

    public static ContaController getContas() {
        return contas;
    }

    public static void abrirLogin() {
        usuario = null;
        FXMLLoader loader = carregar("Login.fxml");
        mostrar(loader.getRoot(), "white", "Estoquei - Login");
    }

    public static void abrirCadastro() {
        FXMLLoader loader = carregar("Cadastro.fxml");
        mostrar(loader.getRoot(), "white", "Estoquei - Criar conta");
    }

    /** Guarda o usuário que entrou, ajusta as permissões e abre a tela inicial. */
    public static void entrar(Conta conta, String senha) {
        usuario = conta;
        senhaUsuario = senha;
        precos.setPodeAlterarPrecos(conta.getPerfil() == Perfil.GERENTE);
        abrirInicio();
    }

    public static void abrirInicio() {
        Perfil perfil = usuario.getPerfil();
        String arquivo = (perfil == Perfil.CLIENTE) ? "Inicio_CLIENTE.fxml" : "Inicio_GERENTE_FUNCIONARIO.fxml";
        FXMLLoader loader = carregar(arquivo);
        InicioView tela = loader.getController();

        // Cliente vê quanto gastou; gerente e funcionário veem o total vendido pelo mercado.
        double total = (perfil == Perfil.CLIENTE)
                ? vendas.calcularTotalDoCliente(usuario.getNome())
                : vendas.calcularTotalVendido();
        String cadastro = usuario.getDataCadastro().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        tela.setUsuario(usuario.getNome(), cadastro, "•".repeat(senhaUsuario.length()), total);
        tela.setPerfil(perfil);
        mostrar(loader.getRoot(), "#ff746a", "Estoquei");
    }

    public static void abrirAlertas() {
        if (!permitido(Perfil.GERENTE, Perfil.FUNCIONARIO)) {
            return;
        }
        FXMLLoader loader = carregar("Alertas.fxml");
        AlertasView tela = loader.getController();
        tela.setEstoque(estoque);
        mostrar(loader.getRoot(), "#ffb46c", "Estoquei - Alertas");
    }

    public static void abrirPrecos() {
        if (!permitido(Perfil.GERENTE, Perfil.FUNCIONARIO)) {
            return;
        }
        FXMLLoader loader = carregar("Precos.fxml");
        PrecosView tela = loader.getController();
        tela.setControladores(precos, estoque);
        tela.setSomenteLeitura(usuario.getPerfil() != Perfil.GERENTE);
        mostrar(loader.getRoot(), "#ffb46c", "Estoquei - Preços");
    }

    public static void abrirListaCompra() {
        if (!permitido(Perfil.GERENTE, Perfil.FUNCIONARIO)) {
            return;
        }
        FXMLLoader loader = carregar("ListaCompra.fxml");
        ListaCompraView tela = loader.getController();
        tela.setControladores(fornecedores, relatorios);
        mostrar(loader.getRoot(), "#ffb46c", "Estoquei - Lista de compra");
    }

    public static void abrirRelatorios() {
        if (!permitido(Perfil.GERENTE, Perfil.FUNCIONARIO)) {
            return;
        }
        FXMLLoader loader = carregar("Relatorios.fxml");
        RelatoriosView tela = loader.getController();
        tela.setGerador(relatorios);
        mostrar(loader.getRoot(), "#ffb46c", "Estoquei - Relatórios");
    }

    /** Somente o gerente cadastra produtos. */
    public static void abrirProdutos() {
        if (!permitido(Perfil.GERENTE)) {
            return;
        }
        FXMLLoader loader = carregar("Produtos.fxml");
        ProdutosView tela = loader.getController();
        tela.setControladores(estoque, fornecedores);
        mostrar(loader.getRoot(), "#ffb46c", "Estoquei - Produtos");
    }

    /** Gerente e funcionário registram as vendas presenciais. */
    public static void abrirRegistrarVenda() {
        if (!permitido(Perfil.GERENTE, Perfil.FUNCIONARIO)) {
            return;
        }
        FXMLLoader loader = carregar("RegistrarVenda.fxml");
        RegistrarVendaView tela = loader.getController();
        tela.setControladores(vendas, estoque, contas);
        mostrar(loader.getRoot(), "#ffb46c", "Estoquei - Registrar venda");
    }

    /** Gerente e funcionário registram a chegada de mercadoria. */
    public static void abrirEntradaMercadoria() {
        if (!permitido(Perfil.GERENTE, Perfil.FUNCIONARIO)) {
            return;
        }
        FXMLLoader loader = carregar("EntradaMercadoria.fxml");
        EntradaMercadoriaView tela = loader.getController();
        tela.setEstoque(estoque);
        mostrar(loader.getRoot(), "#ffb46c", "Estoquei - Entrada de mercadoria");
    }

    /** Somente o gerente cadastra fornecedores. */
    public static void abrirFornecedores() {
        if (!permitido(Perfil.GERENTE)) {
            return;
        }
        FXMLLoader loader = carregar("Fornecedores.fxml");
        FornecedoresView tela = loader.getController();
        tela.setFornecedores(fornecedores);
        mostrar(loader.getRoot(), "#ffb46c", "Estoquei - Fornecedores");
    }

    /** O cliente consulta o que está disponível no mercado. */
    public static void abrirCatalogo() {
        if (!permitido(Perfil.CLIENTE)) {
            return;
        }
        FXMLLoader loader = carregar("Catalogo.fxml");
        CatalogoView tela = loader.getController();
        tela.setEstoque(estoque);
        mostrar(loader.getRoot(), "#ffb46c", "Estoquei - Produtos disponíveis");
    }

    /** Gerente e funcionário veem as compras do mercado; o cliente vê só as dele. */
    public static void abrirHistoricoCompras() {
        FXMLLoader loader = carregar("HistoricoCompras.fxml");
        HistoricoComprasView tela = loader.getController();
        boolean cliente = usuario.getPerfil() == Perfil.CLIENTE;
        tela.setDados(vendas, cliente ? usuario.getNome() : null);
        mostrar(loader.getRoot(), "#ffb46c", "Estoquei - Histórico de compras");
    }

    /** Barreira de segurança: mesmo que alguém chame a tela, o perfil é conferido aqui. */
    private static boolean permitido(Perfil... perfis) {
        for (Perfil perfil : perfis) {
            if (usuario != null && usuario.getPerfil() == perfil) {
                return true;
            }
        }
        UtilView.aviso("Seu tipo de usuário não tem acesso a esta tela.");
        return false;
    }

    private static FXMLLoader carregar(String arquivo) {
        try {
            FXMLLoader loader = new FXMLLoader(Navegacao.class.getResource("/view/" + arquivo));
            loader.load();
            return loader;
        } catch (IOException e) {
            throw new UncheckedIOException("Erro ao carregar " + arquivo, e);
        }
    }

    /** Coloca a tela na janela, reduzindo-a se a janela for menor que 1280 x 800. */
    private static void mostrar(Parent tela, String corDeFundo, String titulo) {
        StackPane raiz = new StackPane(new Group(tela));
        raiz.setStyle("-fx-background-color: " + corDeFundo + ";");
        Scene cena = new Scene(raiz, LARGURA, ALTURA);

        var escala = Bindings.createDoubleBinding(
                () -> Math.min(cena.getWidth() / LARGURA, cena.getHeight() / ALTURA),
                cena.widthProperty(), cena.heightProperty());
        tela.scaleXProperty().bind(escala);
        tela.scaleYProperty().bind(escala);

        janela.setTitle(titulo);
        janela.setScene(cena);
        janela.show();
    }
}
