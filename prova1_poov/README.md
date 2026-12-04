Nota Final: 77 / 100
(Etapa 1: 24/35 | Etapa 2: 19/25 | Etapa 3: 20/20 | Etapa 4: 20/20 |Penalidades: -6)

### Análise da Implementação
- Etapa 1 (24/35): Criou o enum PrioridadeLogistica vazio (ECONOMICA, EXPRESSA, CRITICA), sem o atributo de fator multiplicador do seguro (-5 pts). Por causa disso, recebeu a prioridade como String nos construtores e espalhou operadores ternários repetidos (pl.equals("ECONOMICA") ? 1.0 : ...) nas classes filhas (-2 pts). Não declarou Carga como abstract e colocou um retorno artificial return -1.0; no cálculo do seguro da mãe (-4 pts). Ponto positivo: fez o ID sequencial static, os dois construtores de CargaRefrigerada e o reaproveitamento de  super.emitirEtiquetaDespacho() corretamente.
- Etapa 2 (19/25): CargaFarmaceutica perfeita com delegação via  super (13/13). Porém, em CargaQuimicaPerigosa (6/12), esqueceu de multiplicar os R$ 150,00 pela quantidade de EPIs da lista (+ 150 fixo em vez de + 150 * equipamentosProtecao.size()), além de repetir a triagem manual de String para achar o multiplicador da prioridade.
- Etapa 3 (20/20): Interfaces e classes consumidoras 100% corretas.
- Etapa 4 (20/20): Homologação no App.java completa e funcional.
- Penalidades (-6 pts): Criou métodos setDescricao, setPeso e  setValor na classe Carga, violando a Diretriz 1 de imutabilidade dos dados cadastrais.

### O que revisar nos estudos
- Enums Ricos em Java: Em Java, um enum pode (e deve) ter atributos privados (fatorSeguro), construtor e métodos get. Receber o próprio tipo PrioridadeLogistica no construtor da Carga e chamar prioridade.getFatorSeguro() elimina todas aquelas conversões e comparações de String.
- Classes Abstratas: Use abstract class Carga e public abstract double calcularValorSeguro(); para evitar retornos mágicos como -1.0.
---
> Status: ainda não corrigido. Futuramente todas as correções serão aplicadas.
