**INSTITUTO**  
**Triângulo Mineiro**  
**Campus Avançado**  
**Uberaba**  
**Parque Tecnológico**  

**Curso de Engenharia de Computação**  
**Programação Orientada a Objetos e Visual**  
**Prof. Rafael - $1^{a}$. Avaliação - 05/11/2026**

1. A avaliação terá duração máxima de 150 minutos.
2. A leitura e a interpretação das questões fazem parte da avaliação;
3. Esta atividade é individual e deve ser resolvida com consulta ao material e exemplos da disciplina, mas SEM acesso à Internet;
4. É proibida toda e qualquer pergunta/discussão durante a avaliação;
5. As resoluções devem ser apresentadas usando a linguagem Java;
6. Proibido o uso de telefone celular durante a avaliação (Guarde-o!);
7. Nenhum aluno poderá deixar a sala antes de decorridos 30 minutos do início da avaliação.

## Diretrizes Arquiteturais Obrigatórias

1. **Encapsulamento e Imutabilidade:** Todos os atributos devem ter visibilidade restrita. Dados de identificação e características físicas de fábrica definidos na criação do objeto não devem possuir métodos de alteração (setters), a não ser quando indicado.
2. **Inicialização e Manipulação de Coleções:** Nenhuma lista interna (`List<String>`) pode ser recebida pronta no construtor ou substituída via método setter. Toda lista deve nascer instanciada (vazia) dentro do construtor da própria classe e receber elementos exclusivamente um a um por meio de métodos específicos de adição (ex: `registrarPassagem`, `adicionarEpi`).
3. **Proibição de Triagem Procedural:** É terminantemente proibido o uso de `instanceof`, `getClass()` ou estruturas `if/else/switch` baseadas no tipo da classe para decidir comportamentos polimórficos.

---

# O Terminal Aduaneiro da Atlântico Logística

A operadora portuária Atlântico Logística contratou você para desenvolver o núcleo do sistema de despacho de contêineres para exportação.

## Etapa 1: A Fundação Logística e o Controle de Temperatura (35 pontos)

O Diretor de Operações definiu as regras da base do pátio:

> "Nenhuma carga entra no porto sem classificação. Primeiro, nós trabalhamos com um catálogo fechado e imutável de Prioridade Logística, que só admite três opções: `ECONOMICA` (fator multiplicador de seguro 1.0 e prazo máximo de 30 dias), `EXPRESSA` (fator 1.5 e prazo de 10 dias) e `CRITICA` (fator 2.5 e prazo de 3 dias). Esses números fazem parte da própria definição de cada prioridade.
>
> Segundo: não existe 'carga genérica' solta no pátio, mas todo contêiner registrado compartilha a mesma estrutura base. Toda carga recebe um código numérico sequencial gerado automaticamente pelo sistema (começando em 1001), uma descrição da mercadoria, o peso em quilos (`double`), o valor declarado da mercadoria (`double`), a sua Prioridade Logística e um histórico de rastreamento (`List<String>`) que armazena os nomes dos portos por onde o contêiner já passou. Quando a carga é cadastrada, esse histórico nasce vazio, e o sistema deve fornecer uma operação individual para carimbar a passagem por um novo porto (ex: 'Porto de Santos'). Além disso, toda carga no sistema é obrigada a emitir a sua etiqueta de despacho com todos os dados gerais do contêiner e saber calcular o valor do seu seguro portuário (que varia conforme a categoria).
>
> A nossa primeira categoria real de operação é a Carga Refrigerada. Além dos dados da base, ela exige o registro da potência elétrica do motor em Watts (`double`) e a temperatura alvo em graus Celsius (`double`). Como recebemos muitos congelados padrão, o sistema deve oferecer agilidade: o operador pode cadastrar a carga informando a temperatura alvo específica ou omitir essa temperatura no cadastro caso omita, o sistema deve assumir automaticamente o padrão de $-18.0^{\circ}C$. Ao longo da viagem, a temperatura alvo é o único dado que pode ser reajustado via método específico, caso a central técnica precise calibrar o termostato. O cálculo do seguro da Carga Refrigerada é obtido multiplicando o valor declarado da mercadoria por 2% (0.02), multiplicado pelo fator da sua Prioridade Logística, somando ao final uma taxa elétrica de R$ 0,50 para cada Watt de potência do motor. Na emissão da sua etiqueta de despacho, a Carga Refrigerada deve obrigatoriamente reaproveitar a etiqueta da Carga e anexar ao final a sua potência em Watts e a sua temperatura alvo atual."

---

## Etapa 2: Cargas Críticas e Especialização em Níveis (25 pontos)

O Engenheiro de Segurança detalhou as duas categorias especiais que operam no terminal:

> "Dentro do setor de refrigeração, temos uma ramificação de altíssimo valor: a Carga Farmacêutica, que é um tipo especializado de Carga Refrigerada (como lotes de vacinas e insulina). Além de tudo o que uma carga refrigerada comum possui e faz, ela exige o código de registro da ANVISA (`String`). Porém, atenção à regra contábil: a Carga Farmacêutica é proibida de refazer do zero a conta do seguro básico da refrigeração; ela deve obrigatoriamente delegar esse cálculo inicial para a sua estrutura superior de Carga Refrigerada e apenas acrescentar uma taxa fixa de risco biológico de R$ 1.200,00. Da mesma forma, ao emitir sua etiqueta de despacho, ela deve reaproveitar a etiqueta da Carga Refrigerada e apenas anexar o número da ANVISA ao final.
>
> Fora do setor frigorífico, nós operamos a Carga Química Perigosa, que deriva diretamente da estrutura base de Carga (não possui refrigeração). Ela exige o código de risco da ONU (`int`) e uma relação de Equipamentos de Proteção Individual obrigatórios para manuseio (`List<String>`, como 'Luva Nitrílica', 'Máscara Facial'). Assim como o histórico de portos, a lista de EPIs nasce vazia na criação da carga química e recebe novos equipamentos um a um através de um método próprio. O cálculo do seguro da Carga Química é de 5% (0.05) sobre o valor declarado da mercadoria, multiplicado pelo fator da Prioridade Logística, acrescido de R$ 150,00 para cada EPI exigido na sua lista atual. Da mesma forma, ao emitir a sua etiqueta de despacho, a Carga Química deve reaproveitar a etiqueta da Carga e anexar o seu código de risco da ONU acompanhado da listagem dos seus EPIS obrigatórios."

---

## Etapa 3: Automação do Pátio e Contratos Transversais (20 pontos)

O Arquiteto de Sistemas definiu a especificação de integração com dois módulos independentes do porto. Esses módulos operam de forma desacoplada: eles ignoram a árvore genealógica de Carga e interagem exclusivamente por meio de contratos formais (interfaces):

### a) O Contrato `Energizavel` e a Classe `TerminalEletrico`:

- **O Contrato (`Energizavel`):** Qualquer equipamento ou contêiner que precise ser plugado na rede elétrica do porto deve assinar este contrato, que obriga a existência do método `getPotenciaWatts()` retornando a potência exigida (`double`). No pátio atual, tanto a Carga Refrigerada quanto a Carga Farmacêutica precisam cumprir este contrato.
- **O Consumidor (`TerminalEletrico`):** É uma classe de serviço (sem atributos) que representa a subestação de tomadas do pátio. Ela deve possuir o método `energizar(...)`, que recebe um único parâmetro tipado exclusivamente pelo contrato `Energizavel`. Ao ser chamado, este método deve consultar a potência do objeto recebido e imprimir no console: `"Terminal Elétrico: liberando fluxo de [X] Watts na tomada."`

### b) O Contrato `ControlavelVigilancia` e a Classe `InspetoriaSanitaria`:

- **O Contrato (`ControlavelVigilancia`):** Qualquer item que ofereça risco biológico ou químico deve assinar este contrato, que obriga a existência do método `emitirProtocoloContencao()` retornando uma `String` com as instruções de emergência. Atenção à regra de negócio: uma Carga Refrigerada comum (como alimentos congelados) não oferece risco sanitário/ambiental e jamais pode assinar este contrato. Apenas a Carga Farmacêutica e a Carga Química Perigosa devem cumpri-lo:
  - Na Carga Farmacêutica, o método `emitirProtocoloContencao()` deve retornar um texto determinando o isolamento em câmara fria do lote referente ao seu número de registro da ANVISA.
  - Na Carga Química Perigosa, o método `emitirProtocoloContencao()` deve retornar um texto determinando o isolamento da área devido ao seu código de risco da ONU, seguido da listagem dos seus EPIs obrigatórios
- **O Consumidor (`InspetoriaSanitaria`):** É uma classe fiscalizadora (sem atributos) que representa os agentes da ANVISA/IBAMA. Ela deve possuir o método `auditarCargaCritica(...)`, que recebe um único parâmetro tipado exclusivamente pelo contrato `ControlavelVigilancia`. Ao ser chamado, o método deve invocar a emissão do protocolo do objeto recebido e imprimi-lo no console precedido do cabeçalho `"[AUDITORIA DE VIGILÂNCIA]"`

---

## Etapa 4: Homologação do Despacho no Programa Principal (20 pontos)

Construa a classe principal (`App` ou `Main`) para homologar toda a arquitetura:

- **a)** Instancie uma `CargaRefrigerada` (usando o construtor que assume $-18.0^{\circ}C$ por padrão), uma `CargaFarmaceutica` e uma `CargaQuimica` com prioridades logísticas distintas.
- **b)** Registre a passagem de todas elas por pelo menos dois portos diferentes. Adicione pelo menos dois EPIs na carga química e faça um reajuste de temperatura na carga refrigerada.
- **c)** Agrupe as três cargas criadas em uma única lista polimórfica (`List<Carga>`) no método `main`. Percorra essa lista com um único laço de repetição, imprimindo a etiqueta de despacho de cada carga, o valor individual do seu seguro e, ao final do laço, o custo total acumulado de seguros do pátio.
- **d)** Instancie um objeto `TerminalEletrico` e um objeto `InspetoriaSanitaria`:
  - Chame o método `energizar(...)` do terminal elétrico duas vezes: passando a sua `CargaRefrigerada` e a sua `CargaFarmaceutica`
  - Chame o método `auditarCargaCritica(...)` da inspetoria duas vezes: passando a sua `CargaFarmaceutica` e a sua `CargaQuimica`