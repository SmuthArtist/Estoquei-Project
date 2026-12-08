ESTOQUEI - Sistema de Controle de Estoque e Vendas (Java + JavaFX)

ESTRUTURA (MVC)
  src/Main.java        inicia o sistema
  src/model/           classes de dados e regras do domínio (Produto, Venda, Fornecedor...), exceções e gravação em arquivo
  src/view/            classes das telas (*View.java), Navegacao e UtilView
  src/controller/      regras do sistema (Estoque, Venda, Preço, Fornecedor, Relatório, Conta)
  resources/fxml/      telas feitas no Scene Builder (.fxml)
  resources/css/       estilos (estilo.css e login.css)
  resources/images/    logos e ícones (.png)
  dados/               criada ao executar: arquivos .dat com produtos, vendas, contas e fornecedores

COMO RODAR
  1. Abra a pasta "Estoquei" na IDE (IntelliJ/Eclipse/VS Code).
  2. Marque "src" como Sources Root e "resources" como Resources Root.
  3. Adicione a biblioteca JavaFX (jars da pasta lib do JavaFX SDK).
  4. Em VM options da execução do Main:
       --module-path "CAMINHO/javafx-sdk/lib" --add-modules javafx.controls,javafx.fxml
  5. Execute Main.java (JDK 21 ou superior).

CONTAS (gravadas em arquivo: pasta "dados")
  Contas de exemplo, senha 1234 em todas:
    gerente      (tipo Gerente)
    funcionario  (tipo Funcionario)
    cliente      (tipo Cliente)
  Novas contas: na tela de login, "Criar conta". Nao pode haver duas contas do mesmo tipo com o mesmo nome.

O QUE CADA TIPO PODE FAZER
  Gerente      Relatorios, Estoque (alertas), Precos (alterar e aprovar/rejeitar sugestoes), Lista de compra,
               Produtos (cadastrar, editar e excluir), Fornecedores (cadastrar), Entrada de mercadoria,
               Registrar venda, Historico de compras (todas as compras do mercado)
  Funcionario  Relatorios, Estoque, Precos (so consulta), Lista de compra, Entrada de mercadoria,
               Registrar venda, Historico de compras (todas as compras do mercado)
  Cliente      Produtos disponiveis (catalogo do mercado, so leitura) e Historico de compras (somente as dele)

COMO O SISTEMA FUNCIONA
  - Compra e presencial: o funcionario (ou gerente) registra a venda no caixa ("Registrar venda"),
    escolhendo o cliente entre as contas cadastradas (ou "Cliente sem cadastro"). Isso baixa o estoque
    e a compra aparece no historico do cliente.
  - Entrada de mercadoria: soma a quantidade recebida ao estoque do produto.
  - Sugestoes de preco (so o gerente aprova/rejeita): olham as vendas dos ultimos dias contra o estoque.
      * vendeu muito em relacao ao estoque -> sugere aumentar 10%
      * estoque alto e quase nao vendeu (e acima do minimo) -> sugere reduzir 10% (nunca abaixo do custo)
      * perecivel perto de vencer (7 dias) -> sugere desconto de 20% para escoar
      * produtos em promocao nao recebem sugestao; o preco promocional vale na venda

USO
  - Nas telas, clique na logo (canto superior esquerdo) para voltar ao inicio.
  - Na primeira execucao sao criados produtos e vendas de exemplo. Para voltar ao estado inicial,
    apague a pasta "dados" (tambem apague se atualizar o projeto e ele reclamar ao abrir).
