import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

import poov.modelos.Animal;
import poov.modelos.Baia;
import poov.modelos.EspeciePorte;
import poov.modelos.StatusInternacao;
import poov.modelos.TipoBaia;
import poov.modelos.TipoProcedimento;

public class App {
    public static void main(String[] args) throws Exception {
        try(Scanner sc = new Scanner(System.in)){
            int opcao = 0;
            while(opcao != 4){
                limparTela();

                System.out.printf("SISTEMA VETCARE \n1 - Animais \n2 - Baias (Leitos) \n3 - Internações \n4 - Sair \nOpção: ");
                opcao = Integer.parseInt(sc.nextLine().trim());

                if(opcao == 1){
                    menuAnimal(sc);
                }
                else if(opcao == 2){
                    menuBaia(sc);
                }
                else if(opcao == 3){
                    menuInternacao(sc);
                }
                else if(opcao == 4){
                    System.out.println("Pressione ENTER para continuar...");
                    sc.nextLine();
                }
            }
        }
    }

    static void limparTela(){
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    static void menuAnimal(Scanner sc){
        int opcao = 0;
        while(true){
            opcao = 0;
            limparTela();
            System.out.printf("[MENU ANIMAIS] \n1 - Cadastrar \n2 - Pesquisar \n3 - Alterar \n4 - Inativar \n5 - Voltar \nOpção: ");
            opcao = Integer.parseInt(sc.nextLine().trim());
            
            if(opcao == 1){
                
                System.out.printf("Digite... \nNome do animal: ");
                String nome = sc.nextLine().trim();

                System.out.printf("Nome do tutor: ");
                String nome_tutor = sc.nextLine().trim();

                System.out.printf("CPF do tutor (xxx.xxx.xxx-xx): ");
                String cpf_tutor = sc.nextLine().trim();

                System.out.printf("Contato do tutor: ");
                String contato_tutor = sc.nextLine().trim();

                EspeciePorte especiePorte;
                do{
                    System.out.printf("Selecione a especie de porte: \n1 - FELINO \n2 - CANINO PEQUENO \n3 - CANINO GRANDE \n4 - SILVESTRE \nOpção: ");
                    opcao = Integer.parseInt(sc.nextLine().trim());

                    if(opcao == 1){
                        especiePorte = EspeciePorte.FELINO;
                    }
                    else if(opcao == 2){
                        especiePorte = EspeciePorte.CANINO_PEQUENO;
                    }
                    else if(opcao == 3){
                        especiePorte = EspeciePorte.CANINO_GRANDE;
                    }
                    else if(opcao == 4){
                        especiePorte = EspeciePorte.SILVESTRE;
                    }
                } while(opcao > 4 || opcao < 1);

                //...cadastrar (em breve)
            }
            else if(opcao == 2){
                while(opcao != 4){
                    limparTela();
                    System.out.printf("[PESQUISAR ANIMAIS] \n1 - Pelo código \n2 - Pelo nome do animal \n3 - Pelo nome/CPF do tutor \n4 - Voltar \nOpção: ");
                    opcao = Integer.parseInt(sc.nextLine().trim());

                    if(opcao == 1){
                        System.out.printf("Digite o código: ");
                        Long codigo = Long.parseLong(sc.nextLine().trim());

                        //...busca código (em breve)
                    }
                    else if(opcao == 2){
                        System.out.printf("Digite o nome: ");
                        String nome = sc.nextLine().trim();

                        //...busca nome (em breve)
                    }
                    else if(opcao == 3){
                        System.out.printf("Digite o nome o CPF: ");
                        String nome_cpf = sc.nextLine().trim();

                        //...busca nome/CPF tutor (em breve)
                    }

                    if(opcao != 4){
                        //...mostrar resultados (em breve)

                        System.out.println("Pressione ENTER para continuar...");
                        sc.nextLine();
                    }
                }
            }
            else if(opcao == 3){
                System.out.printf("Digite o código do animal: ");
                Long codigo = Long.parseLong(sc.nextLine().trim());

                //...buscar pelo código (em breve)

                System.out.printf("Digite o novo... \nNome do animal: ");
                String nome = sc.nextLine().trim();

                System.out.printf("Nome do tutor: ");
                String nome_tutor = sc.nextLine().trim();

                System.out.printf("CPF do tutor (xxx.xxx.xxx-xx): ");
                String cpf_tutor = sc.nextLine().trim();

                System.out.printf("Contato do tutor: ");
                String contato_tutor = sc.nextLine().trim();

                EspeciePorte especiePorte;
                do{
                    System.out.printf("Selecione a nova especie de porte: \n1 - FELINO \n2 - CANINO PEQUENO \n3 - CANINO GRANDE \n4 - SILVESTRE \nOpção: ");
                    opcao = Integer.parseInt(sc.nextLine().trim());

                    if(opcao == 1){
                        especiePorte = EspeciePorte.FELINO;
                    }
                    else if(opcao == 2){
                        especiePorte = EspeciePorte.CANINO_PEQUENO;
                    }
                    else if(opcao == 3){
                        especiePorte = EspeciePorte.CANINO_GRANDE;
                    }
                    else if(opcao == 4){
                        especiePorte = EspeciePorte.SILVESTRE;
                    }
                } while(opcao > 4 || opcao < 1);

                //...atualizar (em breve)
            }
            else if(opcao == 4){
                System.out.printf("Digite o código do animal: ");
                Long codigo = Long.parseLong(sc.nextLine().trim());

                //...buscar pelo código (em breve)

                //...inativar (em breve)

                System.out.println("Animal inativado. Pressione ENTER para continuar...");
                sc.nextLine();
            }
            else if(opcao == 5){
                return;
            }
        }
    }

    static void menuBaia(Scanner sc){
        int opcao = 0;
        while(true){
            opcao = 0;
            limparTela();
            System.out.printf("[MENU BAIAS] \n1 - Cadastrar Baia \n2 - Pesquisar Baias \n3 - Alterar Baia \n4 - Inativar Baia \n5 - Voltar \nOpção: ");
            opcao = Integer.parseInt(sc.nextLine().trim());
            
            if(opcao == 1){                
                System.out.printf("Digite a identificação da baia: ");
                String identificacao = sc.nextLine().trim();

                TipoBaia tipoBaia;
                do{
                    System.out.printf("Selecione o tipo de baia: \n1 - COMUM \n2 - ISOLAMENTO \n3 - UTI \nOpção: ");
                    opcao = Integer.parseInt(sc.nextLine().trim());

                    if(opcao == 1){
                        tipoBaia = TipoBaia.COMUM;
                    }
                    else if(opcao == 2){
                        tipoBaia = TipoBaia.ISOLAMENTO;
                    }
                    else if(opcao == 3){
                        tipoBaia = TipoBaia.UTI;
                    }
                } while(opcao > 3 || opcao < 1);

                //...cadastrar (em breve)
            }
            else if(opcao == 2){
                while(opcao != 4){
                    limparTela();
                    System.out.printf("[PESQUISAR BAIAS] \n1 - Pelo código \n2 - Pela identificação \n3 - Listar baias livres \n4 - Voltar \nOpção: ");
                    opcao = Integer.parseInt(sc.nextLine().trim());

                    if(opcao == 1){
                        System.out.printf("Digite o código: ");
                        Long codigo = Long.parseLong(sc.nextLine().trim());

                        //...busca código (em breve)
                    }
                    else if(opcao == 2){
                        System.out.printf("Digite a identificação (ou parte dela): ");
                        String idenfificacao = sc.nextLine().trim();

                        //...busca identificacao (em breve)
                    }
                    else if(opcao == 3){
                        //...busca todos comum (em breve)
                        //...busca todos isolamento (em breve)
                        //...busca todos uti (em breve)
                    }

                    if(opcao != 4){
                        //...mostrar resultados (em breve)

                        System.out.println("Pressione ENTER para continuar...");
                        sc.nextLine();
                    }
                }
            }
            else if(opcao == 3){
                System.out.printf("Digite o código da baia: ");
                Long codigo = Long.parseLong(sc.nextLine().trim());

                //...buscar pelo código (em breve)

                System.out.printf("Digite a nova identificação da baia: ");
                String identificacao = sc.nextLine().trim();

                TipoBaia tipoBaia;
                do{
                    System.out.printf("Selecione o tipo de baia: \n1 - COMUM \n2 - ISOLAMENTO \n3 - UTI \nOpção: ");
                    opcao = Integer.parseInt(sc.nextLine().trim());

                    if(opcao == 1){
                        tipoBaia = TipoBaia.COMUM;
                    }
                    else if(opcao == 2){
                        tipoBaia = TipoBaia.ISOLAMENTO;
                    }
                    else if(opcao == 3){
                        tipoBaia = TipoBaia.UTI;
                    }
                } while(opcao > 3 || opcao < 1);

                //...atualizar (em breve)
            }
            else if(opcao == 4){
                System.out.printf("Digite o código da baia: ");
                Long codigo = Long.parseLong(sc.nextLine().trim());

                //...buscar pelo código (em breve)

                //...inativar (em breve)

                System.out.println("Baia inativada. Pressione ENTER para continuar...");
                sc.nextLine();
            }
            else if(opcao == 5){
                return;
            }
        }
    }

    static void menuInternacao(Scanner sc){
        int opcao = 0;
        while(true){
            opcao = 0;
            limparTela();
            System.out.printf("[MENU INTERNAÇÕES] \n1 - Abrir Internação \n2 - Lançar Procedimento em Internação Ativa \n3 - Encerrar Internação (Alta/Óbito + Fatura) \n4 - Pesquisar Internações / Prontuários \n5 - Voltar \nOpção: ");
            opcao = Integer.parseInt(sc.nextLine().trim());
            
            if(opcao == 1){
                
                Animal animal = null;
                Baia baia = null;
                while(opcao != 4){
                    limparTela();
                    System.out.printf("[ABRIR INTERNAÇÃO] \n1 - Pesquisar e Escolher Animal \n2 - Pesquisar e Escolher Baia Livre \n3 - Informar Veterinário e Confirmar \n4 - Voltar \nOpção: ");
                    opcao = Integer.parseInt(sc.nextLine().trim());
                    
                    if(opcao == 1){
                        limparTela();
                        System.out.printf("[PESQUISAR ANIMAIS - INTERNAÇÃO] \n1 - Pelo código \n2 - Pelo nome do animal \n3 - Pelo nome/CPF do tutor \nOpção: ");
                        opcao = Integer.parseInt(sc.nextLine().trim());
                        
                        if(opcao == 1){
                            System.out.printf("Digite o código: ");
                            Long codigo = Long.parseLong(sc.nextLine().trim());
                            
                            //...busca código (em breve)
                        }
                        else if(opcao == 2){
                            System.out.printf("Digite o nome: ");
                            String nome = sc.nextLine().trim();
                            
                            //...busca nome (em breve)
                        }
                        else if(opcao == 3){
                            System.out.printf("Digite o nome o CPF: ");
                            String nome_cpf = sc.nextLine().trim();
                            
                            //...busca nome/CPF tutor (em breve)
                        }
                        opcao = 0;
                        
                        //...mostrar resultados (em breve)
                        
                        System.out.printf("Digite o código do animal: ");
                        Long codigo = Long.parseLong(sc.nextLine().trim());
                        
                        //...selecionar o animal
                    }
                    else if(opcao == 2){
                        limparTela();
                        System.out.printf("[PESQUISAR BAIAS - INTERNAÇÃO] \n1 - Pelo código \n2 - Pela identificação \n3 - Listar baias livres \nOpção: ");
                        opcao = Integer.parseInt(sc.nextLine().trim());
                        
                        if(opcao == 1){
                            System.out.printf("Digite o código: ");
                            Long codigo = Long.parseLong(sc.nextLine().trim());
                            
                            //...busca código (em breve)
                        }
                        else if(opcao == 2){
                            System.out.printf("Digite a identificação (ou parte dela): ");
                            String idenfificacao = sc.nextLine().trim();
                            
                            //...busca identificacao (em breve)
                        }
                        else if(opcao == 3){
                            //...busca todos (em breve)
                        }
                        opcao = 0;
                        
                        //...mostrar resultados (em breve)
                        
                        System.out.printf("Digite o código da baia: ");
                        Long codigo = Long.parseLong(sc.nextLine().trim());
                        
                        //...selecionar a baia
                    }
                    else if(opcao == 3){
                        if(animal == null || baia == null){
                            System.out.println("Animal ou baia não informados. Pressione ENTER para prosseguir...");
                            sc.nextLine();
                        }
                        else{
                            System.out.printf("Digite o nome do veterinário: ");
                            String nome_veterinario = sc.nextLine().trim();
                            
                            //...iniciar transação (em breve)

                            //...criar internação (em breve)

                            //... finalizar transação (em breve)
                            break;
                        }
                    }
                    else if(opcao == 4){
                        if(animal != null || baia != null){
                            System.out.println("Sair agora irá perder as informações novas e depois você terá que começar uma nova. Tem certeza que deseja sair? (s / n)");
                            String resposta = sc.nextLine().trim().toLowerCase();
                            if(!resposta.equals("s")){
                                opcao = 0;
                            }
                        }
                    }
                }

                    
            }
            else if(opcao == 2){
                //...listar todas as internações (em breve)

                System.out.printf("Digite o código da internação: ");
                Long codigo = Long.parseLong(sc.nextLine().trim());

                System.out.println("Adicionando procedimento da internação...");

                TipoProcedimento tipoProcedimento;
                do{
                    System.out.printf("Selecione o tipo de procedimento: \n1 - MEDICACAO \n2 - EXAME_IMAGEM \n3 - CIRURGIA \nOpção: ");
                    opcao = Integer.parseInt(sc.nextLine().trim());

                    if(opcao == 1){
                        tipoProcedimento = TipoProcedimento.MEDICACAO;
                    }
                    else if(opcao == 2){
                        tipoProcedimento = TipoProcedimento.EXAME_IMAGEM;
                    }
                    else if(opcao == 3){
                        tipoProcedimento = TipoProcedimento.CIRURGIA;
                    }
                } while(opcao > 3 || opcao < 1);

                System.out.printf("Digite... \nDescrição do procedimento: ");
                String descricao = sc.nextLine().trim();

                System.out.printf("Valor base da procedimento: ");
                Double valor_base = Double.parseDouble(sc.nextLine().trim());

                //...adicionar procedimento da internação (em breve)
            }
            else if(opcao == 3){
                //...listar todas as internações (em breve)

                System.out.printf("Digite o código da internação: ");
                Long codigo = Long.parseLong(sc.nextLine().trim());

                
                StatusInternacao statusInternacao;
                do{
                    System.out.printf("Selecione o status da internação: \n1 - ALTA MEDICA \n2 - OBITO \nOpção: ");
                    opcao = Integer.parseInt(sc.nextLine().trim());
                    
                    if(opcao == 1){
                        statusInternacao = StatusInternacao.ALTA_MEDICA;
                    }
                    else if(opcao == 2){
                        statusInternacao = StatusInternacao.OBITO;
                    }
                } while(opcao > 2 || opcao < 1);

                //...iniciar transação (em breve)
                
                //...encerrar internação (em breve)
                
                //...finalizar transação (em breve)

            }
            else if(opcao == 4){
                opcao = 0;
                while(opcao != 4){
                    limparTela();
                    System.out.printf("[PESQUISAR INTERNAÇÃO] \n1 - Por Animal ou CPF/Nome do Tutor \n2 - Por Período de Data de Entrada \n3 - Por Período de Data de Saída \n4 - Voltar \nOpção: ");
                    opcao = Integer.parseInt(sc.nextLine().trim());

                    if(opcao == 1){
                        System.out.printf("Digite o nome do animal, do tutor ou CPF: ");
                        String nome = sc.nextLine().trim();

                        //...busca nome (em breve)

                        //...busca nome/CPF tutor (em breve)
                    }
                    else if(opcao == 2){
                        System.out.printf("Digite a data inicial do intervalo (opcional) (DD/MM/AAAA): ");
                        String LD1S = sc.nextLine().trim();

                        System.out.printf("Digite a data final do intervalo (opcional) (DD/MM/AAAA): ");
                        String LD2S = sc.nextLine().trim();

                        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/uuuu");
                        LocalDate LD1 = null;
                        LocalDate LD2 = null;
                        

                        if(!LD1S.equals("")) LD1 = LocalDate.parse(LD1S, formato);
                        if(!LD2S.equals("")) LD2 = LocalDate.parse(LD2S, formato);
                        
                        //...busca data entrada entre LD1 e LD2 (em breve)
                    }
                    else if(opcao == 3){
                        System.out.printf("Digite a data inicial do intervalo (opcional) (DD/MM/AAAA): ");
                        String LD1S = sc.nextLine().trim();

                        System.out.printf("Digite a data final do intervalo (opcional) (DD/MM/AAAA): ");
                        String LD2S = sc.nextLine().trim();

                        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/uuuu");
                        LocalDate LD1 = null;
                        LocalDate LD2 = null;
                        

                        if(!LD1S.equals("")) LD1 = LocalDate.parse(LD1S, formato);
                        if(!LD2S.equals("")) LD2 = LocalDate.parse(LD2S, formato);
                        
                        //...busca data entrada entre LD1 e LD2 (em breve)
                    }

                    if(opcao != 4){
                        //...mostrar resultados (em breve)

                        System.out.println("Pressione ENTER para continuar...");
                        sc.nextLine();
                    }
                }
            }
            else if(opcao == 5){
                return;
            }
        }
    }
}
