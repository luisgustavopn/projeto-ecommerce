# Sistema de E-Commerce (LP II - Unidade 03)

Aplicação desenvolvida em Java aplicando os pilares da Programação Orientada a Objetos (Encapsulamento, Herança, Polimorfismo, Composição e Tratamento de Exceções), persistência em arquivos e controle de acesso baseado em permissões.

---

## Identificação do Grupo e Entrega

- **Instituição / Disciplina:** Universidade Federal do Rio Grande do Norte / Linguagem de Programação II
- **Professor:** Jerffeson Gomes Dutra
- **Turma / Planilha de Apresentação:** Turma 05 / Grupo 04
- **Repositório GitHub:** https://github.com/luisgustavopn/projeto-ecommerce

| Integrante | Matrícula |
| :--- | :--- |
| Breno Mateus dos Santos | 20250028277 |
| Luis Gustavo Pereira Nunes | 20240019265 | 
| Sérgio Lima Silva do Carmo | 20210056698 |
| Wermesson Cleinaldo Barbosa da Silva | 20250060677 |

---

## Como Executar a Aplicação

### Pré-requisitos
- **Java JDK 17** ou superior instalado (`java -version` e `javac -version`).

### Opção 1 — Pela IDE (IntelliJ IDEA, VS Code ou Eclipse)
1. Clone o repositório:
   ```bash
   git clone https://github.com/luisgustavopn/projeto-ecommerce.git
   ```
2. Abra a pasta `projeto-ecommerce` na IDE de sua preferência.
3. Localize o arquivo `src/br/com/ecommerce/Main.java` e clique em **Run** (`main`).

### Opção 2 — Pelo Terminal

**No Windows (PowerShell):**
```powershell
git clone https://github.com/luisgustavopn/projeto-ecommerce.git
cd projeto-ecommerce
mkdir out
javac -encoding UTF-8 -d out (Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName })
java -cp out br.com.ecommerce.Main
```

**No Linux / macOS:**
```bash
git clone https://github.com/luisgustavopn/projeto-ecommerce.git
cd projeto-ecommerce
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out br.com.ecommerce.Main
```

> **Nota sobre Persistência:** Ao iniciar, a aplicação carrega automaticamente os registros salvos nos arquivos locais (`usuarios.txt`, `enderecos.txt`, `pedidos.txt`, `itensPedidos.txt`, `avaliacoes.txt`, etc.) e executa o inicializador de dados caso o ambiente esteja vazio.

---

## Arquitetura e Modelagem Orientada a Objetos

### 1. Entidades Principais (Domínio)
O sistema conta com **14 classes de domínio** encapsuladas (excluindo enums `StatusPedido` e `UnidadeFederativa`, serviços, exceções e utilitários):
1. `Usuario` (composição com `Carrinho`, `Endereco` e lista dinâmica de `permissoes`)
2. `Endereco`
3. `Produto` *(classe abstrata)*
4. `ProdutoFisico` *(herda de `Produto`)*
5. `ProdutoDigital` *(herda de `Produto`)*
6. `Carrinho`
7. `Pedido`
8. `ItemPedido`
9. `Pagamento` *(classe abstrata)*
10. `PagamentoPix` *(herda de `Pagamento`)*
11. `PagamentoCartaoCredito` *(herda de `Pagamento`)*
12. `PagamentoBoleto` *(herda de `Pagamento`)*
13. `Avaliacao`
14. `CupomDesconto`

### 2. Polimorfismo Aplicado às Regras de Negócio
Para atender aos critérios de modelagem (onde subclasses possuem atributos e comportamentos próprios relevantes ao domínio):
- **Hierarquia de Produtos (`Produto` → `ProdutoFisico` e `ProdutoDigital`):**
  - `ProdutoFisico` possui atributos físicos (peso, dimensões, estoque) e calcula o custo de frete e prazo de entrega proporcionalmente.
  - `ProdutoDigital` possui atributos digitais (link/formato/tamanho) e possui frete isento (`R$ 0,00`) com disponibilidade imediata.
- **Hierarquia de Pagamentos (`Pagamento` → `PagamentoPix`, `PagamentoCartaoCredito`, `PagamentoBoleto`):**
  - Cada subclasse implementa sua própria regra de processamento e cálculo de valor final (desconto à vista no `PagamentoPix`, parcelamento/regras no `PagamentoCartaoCredito` e geração/vencimento no `PagamentoBoleto`).
- **Persistência Polimórfica (`ObjetoSerializavel`):**
  - Contrato próprio do sistema implementado pelas entidades persistíveis (`formatarLinhaArquivo()`), permitindo que `PersistenciaUtil` grave diferentes objetos em arquivos `.txt` sem acoplamento.

### 3. Estado Dinâmico (`Pedido` e `StatusPedido`)
A classe `Pedido` possui ciclo de vida controlado pelo enum `StatusPedido` com validações estritas de transição:
- Tentativas de pular etapas inválidas no fluxo do pedido (ex: entregar um pedido que ainda não foi pago ou alterar um pedido já finalizado/cancelado) disparam a exceção personalizada `TransicaoStatusInvalidaException`.

### 4. Autenticação, Autorização e Exceções Personalizadas
- **Autenticação:** Realizada pelo `UsuarioService`, validando credenciais e lançando `AutenticacaoInvalidaException` em caso de falha.
- **Autorização por Permissões:** Os perfis (**Cliente** e **Administrador**) são diferenciados por conjuntos de permissões atribuídos ao `Usuario`:
  - **Perfil Cliente:** `COMPRAR_PRODUTO`, `GERENCIAR_CARRINHO`, `AVALIAR_PRODUTO`.
  - **Perfil Administrador:** Herda todas as permissões de cliente e recebe `CADASTRAR_PRODUTO`, `GERENCIAR_ESTOQUE`, `AVANCAR_STATUS_PEDIDO` e `AUTORIZAR_ESTORNO`.
  - Tentativas de acesso não autorizado disparam `AcessoNegadoException`.
- **Exceções de Domínio Implementadas:** `AcessoNegadoException`, `AutenticacaoInvalidaException`, `CupomInvalidoException`, `EstoqueInsuficienteException` e `TransicaoStatusInvalidaException`.

---

## Regras de Negócio

### Regras Implementadas no Sistema (10 Regras)
1. **Unicidade de E-mail:** Não é permitido cadastrar dois usuários com o mesmo e-mail no sistema (`UsuarioService`).
2. **Controle de Acesso por Permissão:** Apenas usuários com a permissão `AUTORIZAR_ESTORNO` podem cancelar um pedido pago e disparar o estorno (`Usuario.autorizarEstorno()`).
3. **Acúmulo de Pontos de Fidelidade:** A cada **R$ 10,00** efetivamente pagos em um pedido aprovado, o cliente acumula **1 ponto de fidelidade** (`(int) (valorPago / 10)`).
4. **Resgate de Pontos de Fidelidade:** Cada ponto acumulado equivale a **R$ 1,00 de desconto** no fechamento de uma nova compra, limitado ao valor total do pedido (impedindo valor negativo). Os pontos gerados na compra consideram apenas o valor efetivamente pago após os descontos.
5. **Estorno de Pontos em Cancelamento:** Caso um pedido pago seja cancelado via estorno, os pontos gerados por aquela compra são estornados do saldo do cliente.
6. **Validação de Estoque no Carrinho/Pedido:** Não é permitido finalizar a compra de um `ProdutoFisico` em quantidade superior ao estoque disponível (`EstoqueInsuficienteException`).
7. **Cálculo Diferenciado de Frete por UF:** `ProdutoFisico` calcula frete escalonado conforme a `UnidadeFederativa` de destino (variando de R$ 0,00 no RN até R$ 50,00 para estados da região Norte/Centro-Oeste), enquanto `ProdutoDigital` tem frete zerado e entrega imediata.
8. **Transição Sequencial de Status do Pedido:** Um `Pedido` valida cada mudança de `StatusPedido`, bloqueando saltos inválidos com `TransicaoStatusInvalidaException`.
9. **Avaliação Exclusiva para Compradores Verificados:** Um usuário só pode registrar uma `Avaliacao` com nota válida (1 a 5) caso possua um `Pedido` com status `ENTREGUE` contendo o `Produto` avaliado (`AvaliacaoService` / `PedidoService`).
10. **Aplicação de Cupom de Desconto:** Um `CupomDesconto` valida elegibilidade e regras de desconto antes de abater o valor do pedido (`CupomInvalidoException`), podendo ser acumulado com pontos de fidelidade.

### Regras de Negócio e Funcionalidades Identificadas (Não Implementadas nesta Versão)
1. **Cadastro Administrativo de Cupons via Terminal:** Permitir que administradores criem, editem e removam códigos em `cupons.txt` diretamente pelo painel administrativo (nesta versão os cupons são carregados previamente do arquivo `cupons.txt`).
2. **Expiração Automática de Pontos de Fidelidade:** Pontos acumulados deveriam expirar após 12 meses sem movimentação na conta do cliente.
3. **Reserva Temporária de Estoque no Carrinho:** Itens adicionados ao `Carrinho` deveriam ficar reservados por 15 minutos antes de retornar ao estoque geral caso o pedido não seja finalizado.
4. **Cálculo de Frete por Peso e Cubagem:** Incorporar os atributos físicos já modelados em `ProdutoFisico` (`pesoKg`, `alturaCm`, `larguraCm` e `profundidadeCm`) como fator adicional sobre a tarifa estadual (`UnidadeFederativa`).
5. **Limite de Uso por CPF em Cupons Promocionais:** Impedir que o mesmo `Usuario` utilize um mesmo código de `CupomDesconto` mais de uma vez.
6. **Exibição do Ranking de Produtos Mais Vendidos no Menu:** Expor na interface de terminal o ranking já calculado em `PedidoService.listarProdutosMaisVendidos()`.

---

## Funcionalidades do Sistema (15+ Funcionalidades)

### Além do CRUD Básico (Regras de Negócio e Interação entre Classes)
1. **Autenticar Usuário (`UsuarioService`):** Validação de login com carregamento de perfil e permissões.
2. **Controlar Permissões de Acesso (`UsuarioService` / `Usuario`):** Bloqueio dinâmico de menus e operações administrativas.
3. **Gerenciar Carrinho de Compras (`CarrinhoService` / `Carrinho` / `ItemPedido`):** Adicionar, remover e calcular subtotal dos itens.
4. **Aplicar Cupom de Desconto (`Pedido` / `CupomDesconto`):** Validação e abatimento no valor do pedido.
5. **Acumular Pontos de Fidelidade (`Usuario` / `Pedido`):** Conversão automática do valor pago em pontos.
6. **Resgatar Pontos de Fidelidade (`Usuario` / `Pedido`):** Abatimento financeiro no checkout com verificação de saldo.
7. **Processar Pagamento Polimórfico (`PagamentoService` / `Pagamento` e subclasses):** Regras distintas para Pix, Cartão de Crédito e Boleto.
8. **Calcular Frete por Tipo de Produto (`ProdutoFisico` vs `ProdutoDigital`):** Cálculo polimórfico de entrega.
9. **Avançar Ciclo de Vida do Pedido (`Pedido` / `StatusPedido`):** Máquina de estados com validação de transições permitidas.
10. **Autorizar Estorno de Pedido (`Usuario` / `Pedido`):** Cancelamento administrativo com reversão de saldo/pontos.
11. **Avaliar Produto com Compra Verificada (`AvaliacaoService` / `Avaliacao` / `PedidoService`):** Registro de nota, comentário e cálculo de média restrito a clientes com pedido entregue (`StatusPedido.ENTREGUE`) do produto.

### Operações de Cadastro, Consulta, Alteração e Remoção (CRUD)
12. **Cadastrar Cliente e Administrador (`UsuarioService` / `PersistenciaUtil`).**
13. **Consultar e Atualizar Perfil / Endereços do Usuário (`Usuario` / `Endereco`).**
14. **Cadastrar, Listar e Atualizar Estoque de Produtos (`ProdutoFisicoService` / `ProdutoDigitalService`).**
15. **Consultar Histórico de Pedidos e Detalhes (`PedidoService` / `Pedido` / `ItemPedidoService`).**

---

## Análise de Riscos e Mitigações (Estudos de Caso)

Abaixo estão 5 situações reais mapeadas diretamente sobre as classes do sistema, seguindo a estrutura **Situação → Problema → Impacto → Mitigação**:

### 1. Compra Simultânea da Última Unidade em Estoque
- **Situação:** Dois clientes finalizam simultaneamente o checkout de um `ProdutoFisico` que possui apenas 1 unidade restante em estoque.
- **Problema:** O método de fechamento verifica o saldo em estoque para ambos os usuários antes que o primeiro pedido conclua a baixa na memória e no arquivo `produtos_fisicos.txt`.
- **Impacto:** Venda duplicada do mesmo item físico (estoque negativo), gerando impossibilidade de entrega para o segundo comprador e necessidade de estorno.
- **Mitigação:** Sincronizar a operação de baixa de estoque (`synchronized`) na camada de serviço, revalidando o saldo imediatamente antes de confirmar a dedução e lançando `EstoqueInsuficienteException` para a segunda requisição.
- **Classes envolvidas:** `Produto`, `ProdutoFisico`, `ProdutoFisicoService`, `Pedido`, `ItemPedido`.

### 2. Resgate Duplo de Pontos de Fidelidade em Sessões Paralelas
- **Situação:** Um mesmo `Usuario` logado em dois terminais simultâneos tenta utilizar seu saldo total de pontos de fidelidade em dois pedidos diferentes ao mesmo tempo.
- **Problema:** Ambos os processos leem `usuario.getPontosFidelidades()` antes que `usuario.resgatarPontosFidelidade()` subtraia o saldo utilizado.
- **Impacto:** O cliente recebe o desconto financeiro duas vezes utilizando o mesmo saldo de pontos (prejuízo financeiro direto para a loja).
- **Mitigação:** Tornar o método `resgatarPontosFidelidade(int pontos)` atômico/sincronizado na classe `Usuario`, garantindo que a verificação `this.pontosFidelidades >= pontos` e a subtração ocorram em bloco único, retornando `false` para a segunda tentativa.
- **Classes envolvidas:** `Usuario`, `UsuarioService`, `Pedido`.

### 3. Corrupção de Arquivos de Persistência por Escrita Concorrente
- **Situação:** Duas operações de cadastro ou atualização (ex: cadastro de novo usuário e gravação de endereço) acionam `PersistenciaUtil.salvarObjeto()` simultaneamente no mesmo arquivo `.txt`.
- **Problema:** Como `BufferedWriter` abre o stream de escrita sem controle de acesso exclusivo, as linhas serializadas por `formatarLinhaArquivo()` podem ser intercaladas no disco.
- **Impacto:** Quebra do formato delimitado por `;`, causando `ArrayIndexOutOfBoundsException` ou perda de registros na próxima inicialização da aplicação (`lerArquivo()`).
- **Mitigação:** Sincronizar os métodos de escrita e leitura em `PersistenciaUtil` e validar a integridade mínima das colunas (`partes.length`) antes de reconstruir os objetos no carregamento.
- **Classes envolvidas:** `PersistenciaUtil`, `ObjetoSerializavel`, `Usuario`, `Endereco`.

### 4. Tentativa de Cancelamento de Pedido Já Entregue ou Já Estornado
- **Situação:** Um administrador aciona `usuario.autorizarEstorno(pedido)` duas vezes seguidas sobre o mesmo pedido (por duplo envio ou falha de comunicação) ou sobre um pedido que já foi entregue.
- **Problema:** Caso `Pedido` não bloqueie a transição repetida ou a partir de estado final, o estorno de estoque e devolução de pontos de fidelidade é executado mais de uma vez.
- **Impacto:** Inflação artificial do estoque físico do produto e crédito duplicado de pontos de fidelidade na conta do cliente.
- **Mitigação:** Implementar guarda de estado na classe `Pedido` impedindo transições inválidas a partir de estados finais (`StatusPedido`), lançando `TransicaoStatusInvalidaException`.
- **Classes envolvidas:** `Pedido`, `StatusPedido`, `Usuario`, `ProdutoFisico`.

### 5. Quebra de Consistência ao Reabrir o Sistema com Referências Quebradas
- **Situação:** Um `Endereco` ou `Pedido` salvo em arquivo referencia o `id` de um `Usuario` que foi removido manualmente do arquivo `usuarios.txt` antes da reinicialização.
- **Problema:** Durante a carga inicial dos arquivos (`lerArquivo()`), o sistema tenta vincular o registro a um `Usuario` inexistente na lista em memória.
- **Impacto:** Lançamento de `NullPointerException` ao exibir o histórico de pedidos ou avaliações de um produto na interface de terminal.
- **Mitigação:** Validar a existência da entidade referenciada durante a reconstrução dos objetos na camada de serviço (`UsuarioService`), ignorando ou registrando log de inconsistência para registros órfãos em vez de interromper a inicialização.
- **Classes envolvidas:** `UsuarioService`, `Usuario`, `Avaliacao`, `Pedido`, `PersistenciaUtil`.

---

## Diagrama de Classes (UML)

```mermaid
classDiagram
direction BT

    class ObjetoSerializavel {
        <<interface>>
        +formatarLinhaArquivo() String
    }

    class UnidadeFederativa {
        <<enumeration>>
        AC, AL, AP, AM, BA, CE, DF, ES, GO, MA
        MT, MS, MG, PA, PB, PR, PE, PI, RJ, RN
        RS, RO, RR, SC, SP, SE, TO
    }

    class Usuario {
        -String id
        -String nome
        -String email
        -String senha
        -String cpf
        -int pontosFidelidades
        -List~String~ permissoes
        -String matricula
        -String setor
        +Usuario(String id, String nome, String email, String senha, String cpf)
        +autenticar(String senhaInput) boolean
        +adicionarPermissao(String permissao) void
        +temPermissao(String permissao) boolean
        +isAdmin() boolean
        +adicionarEndereco(Endereco endereco) void
        +adicionarPontosFidelidade(int pontos) void
        +resgatarPontosFidelidade(int pontos) boolean
        +autorizarEstorno(Pedido pedido) void
        +formatarLinhaArquivo() String
    }

    class Endereco {
        -String cep
        -String logradouro
        -String numero
        -String cidade
        -UnidadeFederativa uf
        +Endereco(String cep, String logradouro, String numero, String cidade, UnidadeFederativa uf)
        +formatarLinhaArquivo() String
    }

    class Produto {
        <<abstract>>
        #String id
        #String nome
        #String descricao
        #double precoBase
        #int estoque
        #boolean ativo
        +Produto(String id, String nome, String descricao, double precoBase, int estoque)
        +baixarEstoque(int qtd) void
        +reporEstoque(int qtd) void
        +calcularFrete(Endereco destino) double*
        +isEntregaImediata() boolean*
    }

    class ProdutoFisico {
        -double pesoKg
        -double alturaCm
        -double larguraCm
        -double profundidadeCm
        +ProdutoFisico(String id, String nome, String descricao, double precoBase, int estoque, double pesoKg, double alturaCm, double larguraCm, double profundidadeCm)
        +calcularFrete(Endereco destino) double
        +isEntregaImediata() boolean
        +formatarLinhaArquivo() String
    }

    class ProdutoDigital {
        -String urlDownload
        -double tamanhoMb
        -String chaveLicenca
        +ProdutoDigital(String id, String nome, String descricao, double precoBase, int estoque, String urlDownload, double tamanhoMb)
        +gerarChaveAcesso() String
        +calcularFrete(Endereco destino) double
        +isEntregaImediata() boolean
        +formatarLinhaArquivo() String
    }

    class Carrinho {
        -String id
        -LocalDateTime ultimaAtualizacao
        +Carrinho()
        +adicionarItem(Produto p, int qtd) void
        +removerItem(String produtoId) void
        +calcularSubtotal() double
        +limpar() void
        +formatarLinhaArquivo() String
    }

    class ItemPedido {
        -String id
        -int quantidade
        -double preco
        +ItemPedido(Produto produto, int quantidade)
        +calcularSubtotal() double
        +formatarLinhaArquivo() String
    }

    class CupomDesconto {
        -String codigo
        -double percentualDesconto
        -LocalDate validade
        -double valorMinimoPedido
        -int usosRestantes
        +CupomDesconto(String codigo, double percentual, LocalDate validade, double valorMinimo, int usos)
        +isValido(double valorPedido) boolean
        +aplicarDesconto(double valorPedido) double
        +registrarUso() void
        +formatarLinhaArquivo() String
    }

    class Avaliacao {
        -Long id
        -int nota
        -String comentario
        -LocalDate dataAvaliacao
        +Avaliacao(Long id, int nota, String comentario, Usuario autor, Produto produto)
        +formatarLinhaArquivo() String
    }

    class StatusPedido {
        <<enumeration>>
        AGUARDANDO_PAGAMENTO
        PAGO
        EM_SEPARACAO
        ENVIADO
        ENTREGUE
        CANCELADO
    }

    class Pedido {
        -String id
        -LocalDateTime dataCriacao
        -double valorFrete
        -double valorDesconto
        -double valorTotal
        -StatusPedido status
        -int pontosUsados
        -int pontosGerados
        +Pedido(String id, Usuario usuario, Endereco entrega, List~ItemPedido~ itens)
        +Pedido(String id, LocalDateTime dataCriacao, Usuario usuario, Endereco entrega, List~ItemPedido~ itens, double valorFrete, double valorDesconto, double valorTotal, StatusPedido status)
        +aplicarCupom(CupomDesconto cupom) void
        +aplicarPontosFidelidade(int pontos) void
        +confirmarPagamento(Pagamento metodo) void
        +avancarParaSeparacao() void
        +despacharPedido() void
        +confirmarEntrega() void
        +cancelarPedido() void
        +formatarLinhaArquivo() String
    }

    class Pagamento {
        <<abstract>>
        +processar(double valorTotal) boolean*
        +calcularValorFinal(double valorBase) double*
    }

    class PagamentoPix {
        -String chavePixDestino
        -String codigoCopiaCola
        +PagamentoPix(String chavePixDestino)
        +processar(double valorTotal) boolean
        +calcularValorFinal(double valorBase) double
        +formatarLinhaArquivo() String
    }

    class PagamentoCartaoCredito {
        -String numero
        -String nomeTitular
        -String cv
        -LocalDate vencimento
        -int parcelas
        +PagamentoCartaoCredito(String numero, String titular, int parcelas)
        +processar(double valorTotal) boolean
        +calcularValorFinal(double valorBase) double
        +formatarLinhaArquivo() String
    }

    class PagamentoBoleto {
        -String linhaDigitavel
        -LocalDate dataVencimento
        +PagamentoBoleto(LocalDate dataVencimento)
        +processar(double valorTotal) boolean
        +calcularValorFinal(double valorBase) double
        +formatarLinhaArquivo() String
    }

    %% Implementações e Heranças
    ObjetoSerializavel <|.. Usuario
    ObjetoSerializavel <|.. Endereco
    ObjetoSerializavel <|.. ProdutoFisico
    ObjetoSerializavel <|.. ProdutoDigital
    ObjetoSerializavel <|.. Carrinho
    ObjetoSerializavel <|.. ItemPedido
    ObjetoSerializavel <|.. CupomDesconto
    ObjetoSerializavel <|.. Avaliacao
    ObjetoSerializavel <|.. Pedido
    ObjetoSerializavel <|.. PagamentoPix
    ObjetoSerializavel <|.. PagamentoCartaoCredito
    ObjetoSerializavel <|.. PagamentoBoleto

    Produto <|-- ProdutoFisico
    Produto <|-- ProdutoDigital
    Pagamento <|-- PagamentoPix
    Pagamento <|-- PagamentoCartaoCredito
    Pagamento <|-- PagamentoBoleto

    %% Composições e Associações
    Usuario "1" *-- "0..*" Endereco : possui
    Usuario "1" *-- "1" Carrinho : gerencia
    Endereco --> "1" UnidadeFederativa : estado
    Carrinho "1" *-- "0..*" ItemPedido : contem
    ItemPedido "0..*" o-- "1" Produto : referencia
    Avaliacao "0..*" --> "1" Usuario : escrita por
    Avaliacao "0..*" --> "1" Produto : avalia
    Pedido "0..*" --> "1" Usuario : realizado por
    Pedido "0..*" --> "0..1" Endereco : entregue em
    Pedido "1" *-- "1..*" ItemPedido : possui
    Pedido "0..*" --> "0..1" CupomDesconto : utiliza
    Pedido --> "1" StatusPedido : estado atual
    Pedido "1" *-- "0..1" Pagamento : pago via
```