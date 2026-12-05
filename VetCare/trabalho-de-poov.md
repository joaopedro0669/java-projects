**INSTITUTO FEDERAL**  
**Triângulo Mineiro**  
*Campus Uberaba Parque Tecnológico*

**Curso de Engenharia de Computação**  
**Trabalho de Programação Orientada a Objetos**  
**Prof. Rafael Godoi Orbolato**

---

# Trabalho Prático: Sistema de Internação Veterinária (VetCare)

## 1) Diretrizes Arquiteturais Obrigatórias

**a) Gerenciamento Automático de Recursos (try-with-resources):** Todas as instâncias de `Connection`, `PreparedStatement` e `ResultSet` devem ser abertas obrigatoriamente dentro de blocos `try (...)` para garantir o fechamento automático via contrato `AutoCloseable`

**b) Segurança de Consultas (PreparedStatement):** É terminantemente proibido concatenar variáveis diretamente na string SQL. Todas as variáveis de filtro ou inserção devem utilizar marcadores parametrizados (`?`)

**c) Controle Transacional Atômico (commit / rollback):** Operações de negócio que modificam mais de uma tabela simultaneamente (como abrir uma internação e ocupar uma baia, ou encerrar uma internação e liberar uma baia) devem desativar o `autoCommit` da conexão e utilizar `commit()` e `rollback()` explícitos

**d) Encapsulamento, Composição Estrita e Reconstrução de Objetos:** Classes de modelo não devem possuir métodos setters que permitam corromper estados concluídos. A relação entre `Internacao` e `ProcedimentoRealizado` é uma Composição estrita: nenhum código externo (Menu ou DAO) pode instanciar um `ProcedimentoRealizado` diretamente para passá-lo à `Internacao`. Toda criação ou reconstrução deve ocorrer internamente via métodos da própria `Internacao`, e `ProcedimentoRealizado` deve ser 100% imutável (sem setters). Ao buscar uma `Internacao` no banco de dados (DAO), o objeto deve retornar com suas referências (`Animal`, `Baia`) e seus procedimentos devidamente reconstruídos em memória via `carregarProcedimento(...)`.

---

## 2) Especificação do Modelo de Domínio

Você foi contratado para desenvolver o sistema de controle de leitos (baias), prontuário clínico e faturamento hospitalar do pronto-socorro veterinário VetCare.

### 2.1) Diagrama de Classes UML (Mermaid)

```mermaid
classDiagram
    class EspeciePorte {
        <<enumeration>>
        FELINO
        CANINO_PEQUENO
        CANINO_GRANDE
        SILVESTRE
        fatorComplexidade
    }

    class SituacaoCadastro {
        <<enumeration>>
        ATIVO
        INATIVO
    }

    class TipoBaia {
        <<enumeration>>
        COMUM
        ISOLAMENTO
        UTI
        valorDiariaBase
    }

    class TipoProcedimento {
        <<enumeration>>
        MEDICACAO
        EXAME_IMAGEM
        CIRURGIA
        taxaInsumosFixa
    }

    class StatusInternacao {
        <<enumeration>>
        ATIVA
        ALTA_MEDICA
        OBITO
    }

    class Faturavel {
        <<interface>>
        +calcularCusto() double
        +gerarLinhaFatura() String
    }

    class Animal {
        -codigo: Long
        -nome: String
        -nomeTutor: String
        -cpfTutor: String
        -contatoTutor: String
        -especiePorte: EspeciePorte
        -situacao: SituacaoCadastro
        +inativar() void
    }

    class Baia {
        -codigo: Long
        -identificacao: String
        -tipo: TipoBaia
        -ocupada: boolean
        -situacao: SituacaoCadastro
        +ocupar() void
        +liberar() void
        +inativar() void
    }

    class ProcedimentoRealizado {
        -codigo: Long
        -tipo: TipoProcedimento
        -descricao: String
        -dataHora: LocalDateTime
        -valorBase: double
        -fatorAnimal: double
        +ProcedimentoRealizado(tipo: TipoProcedimento, descricao: String, dataHora: LocalDateTime, valorBase: double, fatorAnimal: double)
        +ProcedimentoRealizado(codigo: Long, tipo: TipoProcedimento, descricao: String, dataHora: LocalDateTime, valorBase: double, fatorAnimal: double)
        +getCodigo() Long
        +getTipo() TipoProcedimento
        +getDescricao() String
        +getDataHora() LocalDateTime
        +getValorBase() double
        +calcularCusto() double
        +gerarLinhaFatura() String
    }

    class Internacao {
        -codigo: Long
        -animal: Animal
        -baia: Baia
        -veterinarioResponsavel: String
        -dataEntrada: LocalDate
        -horaEntrada: LocalTime
        -dataSaida: LocalDate
        -horaSaida: LocalTime
        -status: StatusInternacao
        -valorTotalFaturado: double
        -procedimentos: List~ProcedimentoRealizado~
        +registrarProcedimento(tipo: TipoProcedimento, descricao: String, valorBase: double) ProcedimentoRealizado
        +carregarProcedimento(codigo: Long, tipo: TipoProcedimento, descricao: String, dataHora: LocalDateTime, valorBase: double) void
        +calcularDiasInternado() int
        +calcularCusto() double
        +gerarLinhaFatura() String
        +fecharContaHospitalar(desfecho: StatusInternacao) String
    }

    Animal "*" --> "1" EspeciePorte : +-especiePorte
    Animal "*" --> "1" SituacaoCadastro : +-situacao
    Baia "*" --> "1" SituacaoCadastro : +-situacao
    Baia "*" --> "1" TipoBaia : +-tipo
    ProcedimentoRealizado "*" --> "1" TipoProcedimento : +-tipo
    Internacao "*" --> "1" StatusInternacao : +-status
    Internacao "*" --> "1" Animal : +-animal
    Internacao "*" --> "1" Baia : +-baia
    Internacao "1" *--> "0..*" ProcedimentoRealizado : +-procedimentos
    ProcedimentoRealizado ..|> Faturavel
    Internacao ..|> Faturavel
```

### 2.2) Catálogos Fechados (Enumerações) e Contrato Polimórfico

| Estrutura | Estereótipo | Constantes, Atributos Embutidos e Métodos Obrigatórios |
| :--- | :--- | :--- |
| `SituacaoCadastro` | `<<enum>>` | Constantes: `ATIVO`, `INATIVO` |
| `StatusInternacao` | `<<enum>>` | Constantes: `ATIVA`, `ALTA_MEDICA`, `OBITO` |
| `EspeciePorte` | `<<enum>>` | Constantes com atributo privado `double fatorComplexidade`:<br>`FELINO(1.0)`, `CANINO_PEQUENO(1.2)`, `CANINO_GRANDE(1.5)`, `SILVESTRE(2.0)`<br>Método: `+getFatorComplexidade(): double` |
| `TipoBaia` | `<<enum>>` | Constantes com atributo privado `double valorDiariaBase`:<br>`COMUM(120.0)`, `ISOLAMENTO(250.0)`, `UTI(450.0)`<br>Método: `+getValorDiariaBase(): double` |
| `TipoProcedimento` | `<<enum>>` | Constantes com atributo privado `double taxaInsumosFixa`:<br>`MEDICACAO(0.0)`, `EXAME_IMAGEM(35.0)`, `CIRURGIA(200.0)`<br>Método: `+getTaxaInsumosFixa(): double` |
| `Faturavel` | `<<interface>>` | Contrato assinado por qualquer item que componha a conta hospitalar (implementado tanto por `Internacao` quanto por `ProcedimentoRealizado`):<br>`+calcularCusto(): double`<br>`+gerarLinhaFatura(): String` |

### 2.3) Classes de Entidade do Modelo

| Classe | Atributos Privados | Associações, Construtores e Comportamentos Principais |
| :--- | :--- | :--- |
| `Animal` | `-codigo: Long`<br>`-nome: String`<br>`-nomeTutor: String`<br>`-cpfTutor: String`<br>`-contatoTutor: String`<br>`-especiePorte: EspeciePorte`<br>`-situacao: SituacaoCadastro` | Representa o paciente veterinário.<br>No cadastro de um novo animal, a situação inicia obrigatoriamente como `ATIVO`.<br>Deve fornecer métodos de acesso (getters) e métodos controlados para atualização cadastral e inativação (`inativar()`) |
| `Baia` | `-codigo: Long`<br>`-identificacao: String`<br>`-tipo: TipoBaia`<br>`-ocupada: boolean`<br>`-situacao: SituacaoCadastro` | Representa o leito físico de internação (ex: `"UTI-01"`, `"COM-04"`). Nasce no cadastro com `ocupada = false` e `situacao = ATIVO`.<br>Possui métodos de domínio `ocupar()`, `liberar()` e `inativar()` |
| `ProcedimentoRealizado`<br>`(implements Faturavel)` | `-codigo: Long`<br>`-tipo: TipoProcedimento`<br>`-descricao: String`<br>`-dataHora: LocalDateTime`<br>`-valorBase: double`<br>`-fatorAnimal: double` | Parte imutável (todos os atributos `private final`, sem nenhum setter) lançada no prontuário de uma internação. Possui dois construtores: um sem `codigo` (para novos lançamentos) e outro completo (para reconstrução a partir do banco ou geração de cópia). Implementa `Faturavel`:<br>• `calcularCusto()`: retorna `(valorBase * fatorAnimal) + tipo.getTaxaInsumosFixa()`.<br>• `gerarLinhaFatura()`: retorna texto formatado com data/hora, tipo, descrição e custo calculado. |
| `Internacao`<br>`(implements Faturavel)` | `-codigo: Long`<br>`-animal: Animal`<br>`-baia: Baia`<br>`-veterinarioResponsavel: String`<br>`-dataEntrada: LocalDate`<br>`-horaEntrada: LocalTime`<br>`-dataSaida: LocalDate`<br>`-horaSaida: LocalTime`<br>`-status: StatusInternacao`<br>`-valorTotalFaturado: double`<br>`-procedimentos: List<ProcedimentoRealizado>` | Entidade central que associa `Animal` e `Baia` e mantém composição estrita com `ProcedimentoRealizado`. Implementa `Faturavel` (referente ao custo das diárias da baia):<br>• `registrarProcedimento(TipoProcedimento, String, double): ProcedimentoRealizado` (valida se `status == ATIVA`, instancia o procedimento internamente com `LocalDateTime.now()` e o fator de complexidade do animal, adiciona à lista interna e devolve uma cópia do objeto)<br>• `carregarProcedimento(Long, TipoProcedimento, String, LocalDateTime, double): void` (usado pelo DAO no SELECT para reconstruir procedimentos históricos)<br>• `calcularDiasInternado(): int` (mínimo de 1 diária)<br>• `calcularCusto(): double` (diárias × valor base da baia)<br>• `gerarLinhaFatura(): String` (descrição das diárias na baia)<br>• `fecharContaHospitalar(StatusInternacao desfecho): String` |

---

## 3) Requisitos Funcionais e Regras de Negócio

### 3.1) Módulo de Animais (CRUD)

* **Cadastrar, Alterar e Inativar:** Permite registrar um novo animal (iniciando como `ATIVO`), alterar seus dados cadastrais (nome, tutor, contato, espécie/porte) e realizar a remoção lógica (alterando a situação para `INATIVO`). Não é permitido inativar um animal que possua uma internação `ATIVA`
* **Pesquisar Animal:** Deve oferecer busca por:
  1. Código exato;
  2. Parte do nome do animal (`ILIKE`);
  3. Parte do nome ou CPF do tutor (`ILIKE`)

### 3.2) Módulo de Baias / Leitos (CRUD)

* **Cadastrar, Alterar e Inativar:** Permite cadastrar uma baia informando sua identificação única (ex: `"UTI-01"`) e seu `TipoBaia`. Permite alterar dados e inativar a baia (bloqueando a inativação caso a baia esteja com `ocupada = true`)
* **Pesquisar Baia:** Deve oferecer busca por:
  1. Código exato;
  2. Identificação (ou parte dela);
  3. Listar apenas Baias Livres (`ocupada = false` e `situacao = 'ATIVO'`) podendo filtrar por `TipoBaia`

### 3.3) Módulo de Internações e Prontuário Clínico

#### 3.3.1) Abrir Internação (Entrada do Paciente):

* O usuário não deve digitar códigos às cegas: o sistema deve conduzir o usuário a escolher um Animal (`ATIVO`) e uma Baia disponível (`ocupada = false` e `ATIVO`) a partir dos resultados das rotinas de pesquisa dos itens 3.1 e 3.2
* **Validação de Conflito:** O sistema deve consultar o banco para impedir que um animal que já está em uma internação `ATIVA` seja internado novamente
* O usuário informa o nome do veterinário responsável. O sistema registra automaticamente a data e a hora atuais e define o status como `ATIVA`
* **Transação JDBC:** Em uma única transação atômica, o DAO deve inserir a `Internacao` e executar o `UPDATE` na tabela `baia` alterando `ocupada = true`

#### 3.3.2) Lançar Procedimento no Prontuário:

* O sistema lista todas as internações atualmente com status `ATIVA` (mostrando código, nome do animal, tutor e baia). O usuário escolhe qual internação deseja movimentar
* O usuário escolhe o `TipoProcedimento` (`MEDICACAO`, `EXAME_IMAGEM` ou `CIRURGIA`), digita a descrição detalhada do procedimento e o valor base cobrado
* A criação do procedimento deve ser feita exclusivamente chamando `internacao.registrarProcedimento(tipo, descricao, valorBase)`, que valida se a internação está `ATIVA`, instancia o `ProcedimentoRealizado` internamente (com `LocalDateTime.now()` e o fator de complexidade do animal internado), armazena-o na lista interna e devolve uma cópia do objeto.
* O DAO recebe o código da internação e essa cópia apenas para leitura dos dados no `INSERT` da tabela `procedimento_realizado` (sem alterar o objeto com `setCodigo`), retornando o `Long` gerado pelo PostgreSQL (`RETURN_GENERATED_KEYS`) para confirmação no console.

#### 3.3.3) Encerrar Internação (Alta Médica ou Óbito) e Faturamento Polimórfico:

* O sistema lista apenas as internações com status `ATIVA` (onde `data_saida IS NULL`). O usuário seleciona a internação a encerrar e escolhe o desfecho: `ALTA_MEDICA` ou `OBITO`
* O sistema define `dataSaida` e `horaSaida`
* **Regra de Cálculo Polimórfico (Uso Obrigatório da Interface Faturavel):**
  1. A própria `Internacao` calcula suas diárias: diferença em dias entre `dataEntrada` e `dataSaida` (se for 0, ou seja, entrou e saiu no mesmo dia, cobra-se obrigatoriamente 1 diária). O custo de estadia da `Internacao` é `dias * baia.getTipo().getValorDiariaBase()`
  2. Cada `ProcedimentoRealizado` calcula seu custo aplicando o fator da espécie/porte do animal internado: `(valorBase * animal.getEspeciePorte().getFatorComplexidade()) + tipo.getTaxaInsumosFixa()`
  3. O sistema deve criar uma única lista polimórfica `List<Faturavel> itensConta`, inserir nela o objeto `Internacao` (estadia) seguido de todos os objetos `ProcedimentoRealizado` daquela internação, e percorrer a lista com um único laço invocando `gerarLinhaFatura()` e somando `calcularCusto()` para obter o `valorTotalFaturado`
* **Transação JDBC:** Em uma única transação atômica, o DAO atualiza a tabela `internacao` (gravando `data_saida`, `hora_saida`, novo `status` e `valor_total_faturado`) e atualiza a tabela `baia` definindo `ocupada = false`. Em seguida, exibe o Demonstrativo da Fatura na tela.

#### 3.3.4) Pesquisar Internações e Consultar Prontuário:

* **Pelo Animal ou Tutor:** Permite buscar internações pelo código da internação, parte do nome do animal ou parte do CPF/nome do tutor
* **Pela Data de Entrada:** Permite informar (ou deixar em branco) uma data inicial e informar (ou deixar em branco) uma data final no formato `dd/MM/yyyy`. Se ambas forem omitidas, lista todas as internações
* **Pela Data de Saída:** Mesma regra de filtro opcional de data inicial e data final (`dd/MM/yyyy`)
* Ao reconstruir cada internação a partir do banco de dados, o DAO deve carregar seus procedimentos históricos chamando `internacao.carregarProcedimento(...)`. Ao detalhar uma internação pesquisada, o sistema deve exibir o cabeçalho completo (animal, baia, datas, status, total) e listar todos os procedimentos lançados no prontuário dela.

---

## 4) Estrutura de Menus no Console

Utilize menus interativos no console seguindo a organização funcional abaixo:

```text
|===========================================================================|
| SISTEMA VETCARE      |                          |                         |
| 1 - Animais          | [Menu Animais]           | [Pesquisar Animal]      |
| 2 - Baias (Leitos)   | 1 - Cadastrar            | 1 - Pelo código         |
| 3 - Internações      | 2 - Pesquisar            | 2 - Pelo nome do animal |
| 4 - Sair             | 3 - Alterar              | 3 - Pelo nome/CPF tutor |
| Opção: _             | 4 - Inativar   5 - Voltar| 4 - Voltar              |
|===========================================================================|
| [Menu Baias]         | [Menu Internações]                                 |
| 1 - Cadastrar Baia   | 1 - Abrir Internação (Escolher Animal e Baia Livre)|
| 2 - Pesquisar Baias  | 2 - Lançar Procedimento em Internação Ativa        |
| 3 - Alterar Baia     | 3 - Encerrar Internação (Alta/Óbito + Fatura)      |
| 4 - Inativar Baia    | 4 - Pesquisar Internações / Prontuários            |
| 5 - Voltar           | 5 - Voltar                                         |
|===========================================================================|
| [Submenu: Abrir Internação]         | [Submenu: Pesquisar Internações]    |
| 1 - Pesquisar e Escolher Animal     | 1 - Por Animal ou CPF/Nome do Tutor |
| 2 - Pesquisar e Escolher Baia Livre | 2 - Por Período de Data de Entrada  |
| 3 - Informar Veterinário e Confirmar| 3 - Por Período de Data de Saída    |
| 4 - Voltar                          | 4 - Voltar                          |
|===========================================================================|
```

---

## 5) Script Oficial do Banco de Dados PostgreSQL (`script_banco.sql`)

Para padronizar a avaliação e a Defesa Prática no laboratório, utilize exatamente a estrutura de tabelas e nomes de colunas abaixo no PostgreSQL.

Inclua no seu arquivo `script_banco.sql` entregue na raiz do projeto tanto os comandos `CREATE TABLE` quanto uma carga inicial de testes (`INSERT INTO`) com pelo menos 4 animais, 4 baias e 2 internações.

```sql
CREATE TABLE animal (
    codigo BIGSERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    nome_tutor VARCHAR(120) NOT NULL,
    cpf_tutor VARCHAR(14) NOT NULL,
    contato_tutor VARCHAR(30) NOT NULL,
    especie_porte VARCHAR(30) NOT NULL, -- FELINO, CANINO_PEQUENO, CANINO_GRANDE, SILVESTRE
    situacao VARCHAR(20) NOT NULL DEFAULT 'ATIVO'
);

CREATE TABLE baia (
    codigo BIGSERIAL PRIMARY KEY,
    identificacao VARCHAR(30) NOT NULL UNIQUE,
    tipo VARCHAR(30) NOT NULL, -- COMUM, ISOLAMENTO, UTI
    ocupada BOOLEAN NOT NULL DEFAULT FALSE,
    situacao VARCHAR(20) NOT NULL DEFAULT 'ATIVO'
);

CREATE TABLE internacao (
    codigo BIGSERIAL PRIMARY KEY,
    cod_animal BIGINT NOT NULL REFERENCES animal(codigo),
    cod_baia BIGINT NOT NULL REFERENCES baia(codigo),
    veterinario_responsavel VARCHAR(120) NOT NULL,
    data_entrada DATE NOT NULL,
    hora_entrada TIME NOT NULL,
    data_saida DATE,
    hora_saida TIME,
    status VARCHAR(20) NOT NULL DEFAULT 'ATIVA', -- ATIVA, ALTA_MEDICA, OBITO
    valor_total_faturado NUMERIC(10, 2) DEFAULT 0.00
);

CREATE TABLE procedimento_realizado (
    codigo BIGSERIAL PRIMARY KEY,
    cod_internacao BIGINT NOT NULL REFERENCES internacao(codigo),
    tipo VARCHAR(30) NOT NULL, -- MEDICACAO, EXAME_IMAGEM, CIRURGIA
    descricao VARCHAR(200) NOT NULL,
    data_hora TIMESTAMP NOT NULL,
    valor_base NUMERIC(10, 2) NOT NULL
);
```

---

### Entrega e Correção do Trabalho:

- O trabalho deve ser feito individualmente
- O trabalho deve ser implementado em Java usando o modo texto no console para a interface com o usuário e PostgreSQL como BD
- O código-fonte completo em Java e o script de banco de dados (`.sql`) devem ser enviados até a data limite estipulada pelo professor
- Na data agendada para apresentação, o aluno abrirá o seu próprio projeto em uma máquina isolada e receberá uma Ordem de Serviço (OS) Evolutiva surpresa. O aluno terá um tempo determinado pelo professor para implementar uma alteração envolvendo Banco de Dados, DAO, Classes e Menu
- A nota do projeto entregue será multiplicada pelo desempenho na Defesa Prática (fator de 0.0 a 1.0). Entregar um sistema funcional que o aluno não sabe explicar, localizar no código ou modificar presencialmente resultará em NOTA ZERO no trabalho

**OBS:** caso perceba-se que houve cópia de trabalhos, mesmo parcial, TODOS os trabalhos envolvidos serão penalizados com NOTA ZERO.

**BOM TABALHO!**