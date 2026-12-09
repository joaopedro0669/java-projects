# VetCare — Sistema de Internação Veterinária

O **VetCare** é um sistema em modo texto (console) desenvolvido em **Java** com persistência em **PostgreSQL (JDBC)** para a disciplina de **Programação Orientada a Objetos e Visual (POOV)** do curso de Engenharia de Computação (IFTM — *Campus* Uberaba Parque Tecnológico).

O sistema gerencia o fluxo hospitalar de um pronto-socorro veterinário, oferecendo:

* **Módulo de Animais (CRUD):** cadastro, pesquisa (por código, nome ou nome/CPF do tutor), alteração e inativação lógica (bloqueada caso o animal possua internação ativa).
* **Módulo de Baias / Leitos (CRUD):** cadastro de leitos (`COMUM`, `ISOLAMENTO`, `UTI`), pesquisa (por código, identificação ou listagem de baias livres com filtro por tipo), alteração e inativação lógica (bloqueada caso a baia esteja ocupada).
* **Módulo de Internações e Prontuário Clínico:**
  * **Abrir internação:** seleciona um animal ativo (validando conflito de internação simultânea) e uma baia livre, ocupando o leito em uma transação atômica (`commit`/`rollback`).
  * **Lançar procedimentos:** registra medicações, exames de imagem e cirurgias em internações ativas usando composição estrita (`Internacao.registrarProcedimento(...)`) e objetos `ProcedimentoRealizado` imutáveis.
  * **Encerrar internação e faturamento polimórfico:** encerra por `ALTA_MEDICA` ou `OBITO`, libera a baia em transação atômica e calcula a conta hospitalar (diárias + procedimentos com fator de complexidade da espécie/porte e taxa de insumos) usando a interface `Faturavel`.
  * **Pesquisar internações e detalhar prontuários:** busca por código/animal/tutor ou por períodos de data de entrada/saída (`dd/MM/yyyy`), reconstruindo os procedimentos históricos em memória.

---

## 1. Instalação e Preparação

### 1.1 Pré-requisitos

Antes de começar, você precisa ter instalados na sua máquina:

* **Java JDK 17 ou superior** (`java` e `javac` disponíveis no terminal)
* **Docker** (com **Docker Compose** habilitado)
  * **Linux:** Docker Engine + plugin `docker-compose-plugin`
  * **Windows:** [Docker Desktop](https://www.docker.com/products/docker-desktop/) (com WSL 2 ativado)

Para confirmar que ambos estão instalados:

```bash
java --version
javac --version
docker --version
docker compose version
```

---

### 1.2 Baixando e configurando o PostgreSQL via Docker

Crie uma pasta para o container do PostgreSQL (por exemplo `postgresql`) e, dentro dela, crie um arquivo chamado `docker-compose.yml` com o conteúdo abaixo:

```yaml
services:
  postgresql:
    image: postgres:18
    container_name: postgresql
    restart: always
    environment:
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: "12345"
      POSTGRES_DB: poov
      POSTGRES_INITDB_ARGS: "--locale-provider=icu --icu-locale=pt-BR"
    ports:
      - "5432:5432"
    volumes:
      - postgresql_data:/var/lib/postgresql
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -d poov -U postgres"]
      interval: 30s
      timeout: 5s
      retries: 3

volumes:
  postgresql_data:
```

Em seguida, baixe a imagem e crie o container:

* **No Linux:**
  ```bash
  sudo docker compose up -d
  ```
* **No Windows (PowerShell ou Prompt de Comando, com o Docker Desktop aberto):**
  ```powershell
  docker compose up -d
  ```

---

### 1.3 Usuário, senha e banco de dados (`ConexaoFactory.java`)

Por padrão, o projeto está configurado para se conectar ao PostgreSQL com os seguintes dados:

| Parâmetro | Valor padrão |
| :--- | :--- |
| **Host / Porta** | `localhost:5432` |
| **Banco de dados** | `poov` |
| **Usuário** | `postgres` |
| **Senha** | `12345` |

Usando o `docker-compose.yml` acima, o usuário `postgres`, a senha `12345` e o banco `poov` já são criados automaticamente na primeira inicialização.

Caso você já tenha um container PostgreSQL criado anteriormente sem o banco `poov`, crie o banco manualmente pelo terminal:

* **Linux:**
  ```bash
  sudo docker exec -it postgresql psql -U postgres -c "CREATE DATABASE poov;"
  ```
* **Windows:**
  ```powershell
  docker exec -it postgresql psql -U postgres -c "CREATE DATABASE poov;"
  ```

> **Quer usar outro banco, usuário ou senha?**
> Basta editar as constantes `URL`, `USUARIO` e `SENHA` no arquivo [`src/poov/dao/ConexaoFactory.java`](src/poov/dao/ConexaoFactory.java):
> ```java
> private static final String URL = "jdbc:postgresql://localhost:5432/poov";
> private static final String USUARIO = "postgres";
> private static final String SENHA = "12345";
> ```

---

### 1.4 Criando as tabelas com `script_banco.sql`

Com o container rodando, execute o arquivo [`script_banco.sql`](script_banco.sql) localizado na raiz do projeto. Ele contém os comandos `CREATE TABLE` (obrigatórios) e uma carga inicial de testes (`INSERT INTO`) com 5 animais, 5 baias, 5 internações e 9 procedimentos.

> Se quiser começar com o banco vazio, execute apenas os 4 blocos `CREATE TABLE` do arquivo `script_banco.sql`.

**Executando pelo terminal (na pasta raiz do projeto VetCare):**

* **Linux:**
  ```bash
  sudo docker exec -i postgresql psql -U postgres -d poov < script_banco.sql
  ```
* **Windows (PowerShell):**
  ```powershell
  Get-Content -Raw script_banco.sql | docker exec -i postgresql psql -U postgres -d poov
  ```

*(Opcionalmente, você também pode abrir o **pgAdmin 4**, conectar em `localhost:5432` com `postgres` / `12345`, selecionar o banco `poov` e rodar o conteúdo de `script_banco.sql` na Query Tool.)*

---

## 2. Execução

### 2.1 Subindo o servidor PostgreSQL

Antes de abrir o VetCare, garanta que o container do PostgreSQL esteja em execução:

* **No Linux:**
  ```bash
  sudo docker start postgresql
  sudo docker ps
  ```
* **No Windows (abra o Docker Desktop antes):**
  ```powershell
  docker start postgresql
  docker ps
  ```

Confirme na saída do `docker ps` que o container `postgresql` aparece com status `Up` na porta `5432`.

---

### 2.2 Compilando e executando o `App.java` pelo terminal

Os comandos abaixo devem ser executados na **pasta raiz do projeto** (`VetCare/`), sem necessidade de nenhuma IDE instalada. O driver JDBC do PostgreSQL já está incluído em `lib/postgresql-42.7.15.jar`.

* **Linux / macOS:**
  ```bash
  mkdir -p bin
  javac -encoding UTF-8 -cp "lib/postgresql-42.7.15.jar" -d bin $(find src -name "*.java")
  java -cp "bin:lib/postgresql-42.7.15.jar" App
  ```

* **Windows (PowerShell):**
  ```powershell
  New-Item -ItemType Directory -Force -Path bin | Out-Null
  javac -encoding UTF-8 -cp "lib\postgresql-42.7.15.jar" -d bin (Get-ChildItem -Recurse -Path src -Filter *.java | ForEach-Object { $_.FullName })
  java -cp "bin;lib\postgresql-42.7.15.jar" App
  ```

* **Windows (Prompt de Comando / CMD):**
  ```cmd
  if not exist bin mkdir bin
  dir /s /b src\*.java > sources.txt
  javac -encoding UTF-8 -cp "lib\postgresql-42.7.15.jar" -d bin @sources.txt
  del sources.txt
  java -cp "bin;lib\postgresql-42.7.15.jar" App
  ```

> Se você modificou `ConexaoFactory.java` ou qualquer outro arquivo `.java`, execute novamente o comando `javac` antes de rodar o `java`.

---

## 3. Visão Geral do Projeto

### 3.1 Arquitetura em Camadas

```mermaid
flowchart TD
    App["App.java - Interface Console e Menus"]

    subgraph DAO["Camada de Persistência - poov.dao"]
        Factory["DAOFactory.java - Conexão e Transações"]
        Conexao["ConexaoFactory.java - DriverManager PostgreSQL"]
        AnimalDAO["AnimalDAO.java"]
        BaiaDAO["BaiaDAO.java"]
        InternacaoDAO["InternacaoDAO.java"]
        ProcDAO["ProcedimentoDAO.java"]
    end

    Excecao["AcessoBancoException.java - poov.dao.exception"]

    subgraph Modelos["Camada de Domínio - poov.modelos"]
        Faturavel["Interface: Faturavel.java"]
        Animal["Animal.java"]
        Baia["Baia.java"]
        Internacao["Internacao.java"]
        Proc["ProcedimentoRealizado.java"]
        Enums["Enums: EspeciePorte, SituacaoCadastro, TipoBaia, TipoProcedimento, StatusInternacao"]
    end

    BD[("PostgreSQL poov - script_banco.sql")]

    App --> Factory
    App --> AnimalDAO
    App --> BaiaDAO
    App --> InternacaoDAO
    App --> ProcDAO
    App --> Modelos

    Factory --> Conexao
    Factory --> AnimalDAO
    Factory --> BaiaDAO
    Factory --> InternacaoDAO
    Factory --> ProcDAO

    AnimalDAO --> Animal
    BaiaDAO --> Baia
    InternacaoDAO --> Internacao
    InternacaoDAO --> AnimalDAO
    InternacaoDAO --> BaiaDAO
    InternacaoDAO --> ProcDAO
    ProcDAO --> Proc

    Internacao -.->|implements| Faturavel
    Proc -.->|implements| Faturavel
    Internacao -->|composição estrita| Proc
    Animal --> Enums
    Baia --> Enums
    Internacao --> Enums
    Proc --> Enums

    Conexao --> BD
    AnimalDAO --> BD
    BaiaDAO --> BD
    InternacaoDAO --> BD
    ProcDAO --> BD
    DAO -.->|lança| Excecao
```

---

### 3.2 Estrutura de Diretórios e Responsabilidade dos Arquivos

```text
VetCare/
├── script_banco.sql                       # DDL (CREATE TABLE) e carga inicial de testes (INSERT INTO)
├── lib/
│   └── postgresql-42.7.15.jar             # Driver JDBC oficial do PostgreSQL
└── src/
    ├── App.java                           # Ponto de entrada, menus interativos no console e exibição de relatórios
    └── poov/
        ├── dao/
        │   ├── ConexaoFactory.java        # Centraliza URL, usuário, senha e criação da Connection JDBC
        │   ├── DAOFactory.java            # AutoCloseable que gerencia conexão, instancia DAOs e controla transações (commit/rollback)
        │   ├── AnimalDAO.java             # CRUD e buscas de Animal (bloqueia inativação se houver internação ativa)
        │   ├── BaiaDAO.java               # CRUD, ocupação/desocupação e buscas de Baia (incluindo livres por tipo)
        │   ├── InternacaoDAO.java         # Abertura, encerramento, validação de conflito e reconstrução completa de Internacao
        │   ├── ProcedimentoDAO.java       # Inserção de procedimentos (retorna chave gerada) e carregamento via carregarProcedimento(...)
        │   └── exception/
        │       └── AcessoBancoException.java  # Exceção unchecked para encapsular falhas de SQLException
        └── modelos/
            ├── Faturavel.java             # Interface polimórfica (calcularCusto e gerarLinhaFatura)
            ├── Animal.java                # Entidade paciente (dados do animal, tutor, espécie/porte e situação)
            ├── Baia.java                  # Entidade leito (identificação, tipo, ocupação e regras de domínio)
            ├── Internacao.java            # Entidade central; implementa Faturavel e mantém composição estrita com procedimentos
            ├── ProcedimentoRealizado.java # Entidade 100% imutável lançada no prontuário; implementa Faturavel
            ├── EspeciePorte.java          # Enum com fator de complexidade (FELINO, CANINO_PEQUENO, CANINO_GRANDE, SILVESTRE)
            ├── TipoBaia.java              # Enum com valor base da diária (COMUM, ISOLAMENTO, UTI)
            ├── TipoProcedimento.java      # Enum com taxa fixa de insumos (MEDICACAO, EXAME_IMAGEM, CIRURGIA)
            ├── SituacaoCadastro.java      # Enum de remoção lógica (ATIVO, INATIVO)
            └── StatusInternacao.java      # Enum de ciclo de vida da internação (ATIVA, ALTA_MEDICA, OBITO)
```
