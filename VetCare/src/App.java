import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedList;
import java.util.List;
import java.util.Scanner;

import poov.dao.AnimalDAO;
import poov.dao.BaiaDAO;
import poov.dao.DAOFactory;
import poov.dao.InternacaoDAO;
import poov.dao.ProcedimentoDAO;
import poov.modelos.Animal;
import poov.modelos.Baia;
import poov.modelos.EspeciePorte;
import poov.modelos.Internacao;
import poov.modelos.ProcedimentoRealizado;
import poov.modelos.StatusInternacao;
import poov.modelos.TipoBaia;
import poov.modelos.TipoProcedimento;

public class App {
    public static void main(String[] args) throws Exception {
        try(Scanner sc = new Scanner(System.in)){
            try(DAOFactory factory = new DAOFactory()){
                factory.abrirConexao();
                AnimalDAO animalDAO = factory.criarAnimalDAO();
                BaiaDAO baiaDAO = factory.criarBaiaDAO();
                InternacaoDAO internacaoDAO = factory.criarInternacaoDAO();
                ProcedimentoDAO procedimentoDAO = factory.criarProcedimentoDAO();

                int opcao = 0;
                while(opcao != 4){
                    try{
                        limparTela();

                        System.out.printf("SISTEMA VETCARE \n1 - Animais \n2 - Baias (Leitos) \n3 - Internações \n4 - Sair \nOpção: ");
                        opcao = Integer.parseInt(sc.nextLine().trim());

                        if(opcao == 1){
                            menuAnimal(sc, animalDAO);
                        }
                        else if(opcao == 2){
                            menuBaia(sc, baiaDAO);
                        }
                        else if(opcao == 3){
                            menuInternacao(sc, internacaoDAO, animalDAO, baiaDAO, procedimentoDAO, factory);
                        }
                        else if(opcao == 4){
                            System.out.println("Pressione ENTER para continuar...");
                            sc.nextLine();
                        }
                    }
                    catch(Throwable ex){
                        System.err.println(ex.getMessage());
                        System.out.println("Pressione ENTER para continuar...");
                        sc.nextLine();
                    }
                }
            }
            catch(Throwable ex) {
                DAOFactory.mostrarErro(ex);
            }
        }
    }

    static void limparTela(){
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    static void mostrarAnimal(List<Animal> lista){
        //System.out.println(lista.size());
        if(lista.size() == 0){
            System.out.println("Nenhum animal encontrado.");
        }
        else{
            System.out.println(String.format("\n%6s | %15s | %20s | %14s | %30s | %14s", "codigo", "nome", "nome tutor", "CPF tutor", "contato tutor", "espécie porte"));
            
            for(Animal a : lista)
                System.out.println(String.format("%06d | %15s | %20s | %14s | %30s | %14s", a.getCodigo(), a.getNome(), a.getNomeTutor(), a.getCpfTutor(), a.getContatoTutor(), a.getEspeciePorte().name()));
            System.out.println();
        }
    }

    static void mostrarBaia(List<Baia> lista){
        if(lista.size() == 0){
            System.out.println("Nenhuma baia encontrada.");
        }
        else{
            System.out.println(String.format("\n%6s | %20s | %10s | %7s", "codigo", "idenficacao", "tipo", "ocupada"));
            
            for(Baia b : lista)
                System.out.println(String.format("%06d | %20s | %10s | %7s", b.getCodigo(), b.getIdentificacao(), b.getTipo().name(), b.isOcupada()));
            System.out.println();
        }
    }

    static void mostrarInternacao(List<Internacao> lista){
        if(lista.size() == 0){
            System.out.println("Nenhuma internação encontrada.");
        }
        else{
            System.out.println(String.format("\n%6s | %20s | %20s | %15s | %25s | %11s | %12s | %12s ", "codigo", "animal", "nome tutor", "baia", "veterinário responsável", "status", "data entrada", "hora entrada"));
            DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/uuuu");

            for(Internacao i : lista)
                System.out.println(String.format("%6s | %20s | %20s | %15s | %25s | %11s | %12s | %12s ", i.getCodigo(), i.getAnimal().getNome(), i.getAnimal().getNomeTutor(), i.getBaia().getIdentificacao(), i.getVeterinarioResponsavel(), i.getStatus().name(),i.getDataEntrada().format(formato), i.getHoraEntrada()));
            System.out.println();
        }
    }

    static void mostrarInternacaoCompleta(Internacao i){
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/uuuu");
        
        System.out.println("Código: " + i.getCodigo());
        System.out.println("Animal: " + i.getAnimal().getNome());
        System.out.println("Nome tutor: " + i.getAnimal().getNomeTutor());
        System.out.println("Baia: " + i.getBaia().getIdentificacao());
        System.out.println("Veterinário responsável: " + i.getVeterinarioResponsavel());
        System.out.println("Status: " + i.getStatus().name());
        System.out.println("Data entrada: " + i.getDataEntrada().format(formato));
        System.out.println("Hora entrada: " + i.getHoraEntrada());
        System.out.println("Data saída: " + i.getDataSaida());
        System.out.println("Hora saída: " + i.getHoraSaida());
        System.out.println("Valor total faturado: " + i.getValorTotalFaturado());
        System.out.println("Procedimentos realizados: ");
        for(ProcedimentoRealizado pr : i.getProcedimentos())
            System.out.println("    " + pr.gerarLinhaFatura());
    }

    static void menuAnimal(Scanner sc, AnimalDAO animalDAO){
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

                EspeciePorte especiePorte = null;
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

                Animal novoAnimal = new Animal(nome, nome_tutor, cpf_tutor, contato_tutor, especiePorte);

                animalDAO.cadastrar(novoAnimal);

                System.out.println("Animal cadastrado. Pressione ENTER para continuar...");
                sc.nextLine();
            }
            else if(opcao == 2){
                while(opcao != 4){
                    limparTela();
                    System.out.printf("[PESQUISAR ANIMAIS] \n1 - Pelo código \n2 - Pelo nome do animal \n3 - Pelo nome/CPF do tutor \n4 - Voltar \nOpção: ");
                    opcao = Integer.parseInt(sc.nextLine().trim());

                    List<Animal> resultado = new LinkedList<>();

                    if(opcao == 1){
                        System.out.printf("Digite o código: ");
                        Long codigo = Long.parseLong(sc.nextLine().trim());

                        Animal animalBuscado = animalDAO.pesquisar(codigo);
                        if(animalBuscado != null)
                            resultado.add(animalBuscado);
                    }
                    else if(opcao == 2){
                        System.out.printf("Digite o nome: ");
                        String nome = sc.nextLine().trim();

                        resultado = animalDAO.pesquisarPorNome(nome);
                    }
                    else if(opcao == 3){
                        System.out.printf("Digite o nome o CPF: ");
                        String nome_cpf = sc.nextLine().trim();

                        resultado = animalDAO.pesquisarPorNomeCPFTutor(nome_cpf);
                    }

                    if(opcao != 4){
                        mostrarAnimal(resultado);

                        System.out.println("Pressione ENTER para continuar...");
                        sc.nextLine();
                    }
                }
            }
            else if(opcao == 3){
                System.out.printf("Digite o código do animal: ");
                Long codigo = Long.parseLong(sc.nextLine().trim());

                Animal animalBuscado = animalDAO.pesquisar(codigo);
                if(animalBuscado == null){
                    System.out.println("Animal não encontrado. Pressione ENTER para continuar...");
                    sc.nextLine();
                }
                else{
                    System.out.println("Animal encontrado.");
                    List<Animal> resultado = new LinkedList<>();
                    resultado.add(animalDAO.pesquisar(codigo));

                    System.out.printf("\nDigite o novo... \nNome do animal: ");
                    String nome = sc.nextLine().trim();
    
                    System.out.printf("Nome do tutor: ");
                    String nome_tutor = sc.nextLine().trim();
    
                    System.out.printf("CPF do tutor (xxx.xxx.xxx-xx): ");
                    String cpf_tutor = sc.nextLine().trim();
    
                    System.out.printf("Contato do tutor: ");
                    String contato_tutor = sc.nextLine().trim();
    
                    EspeciePorte especiePorte = null;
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
                    
                    animalBuscado.setNome(nome);
                    animalBuscado.setNomeTutor(nome_tutor);
                    animalBuscado.setCpfTutor(cpf_tutor);
                    animalBuscado.setContatoTutor(contato_tutor);
                    animalBuscado.setEspeciePorte(especiePorte);
                    
                    if(animalDAO.alterar(animalBuscado))
                        System.out.printf("Animal alterado. ");
                    else
                        System.out.printf("Erro ao alterar animal. ");

                    System.out.println("Pressione ENTER para continuar...");
                    sc.nextLine();
                }

            }
            else if(opcao == 4){
                System.out.printf("Digite o código do animal: ");
                Long codigo = Long.parseLong(sc.nextLine().trim());

                Animal animalBuscado = animalDAO.pesquisar(codigo);
                if(animalBuscado == null){
                    System.out.println("Animal não encontrado. Pressione ENTER para continuar...");
                    sc.nextLine();
                }
                else{
                    if(animalDAO.inativar(animalBuscado))
                        System.out.printf("Animal inativado. ");
                    else
                        System.out.printf("Erro ao inativar animal. ");

                    System.out.println("Pressione ENTER para continuar...");
                    sc.nextLine();
                }

            }
            else if(opcao == 5){
                return;
            }
        }
    }

    static void menuBaia(Scanner sc, BaiaDAO baiaDAO){
        int opcao = 0;
        while(true){
            opcao = 0;
            limparTela();
            System.out.printf("[MENU BAIAS] \n1 - Cadastrar Baia \n2 - Pesquisar Baias \n3 - Alterar Baia \n4 - Inativar Baia \n5 - Voltar \nOpção: ");
            opcao = Integer.parseInt(sc.nextLine().trim());
            
            if(opcao == 1){                
                System.out.printf("Digite a identificação da baia: ");
                String identificacao = sc.nextLine().trim();

                TipoBaia tipoBaia = null;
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

                Baia novaBaia = new Baia(identificacao, tipoBaia);
                
                baiaDAO.cadastrar(novaBaia);

                System.out.println("Baia cadastrada. Pressione ENTER para continuar...");
                sc.nextLine();
            }
            else if(opcao == 2){
                while(opcao != 4){
                    limparTela();
                    System.out.printf("[PESQUISAR BAIAS] \n1 - Pelo código \n2 - Pela identificação \n3 - Listar baias livres \n4 - Voltar \nOpção: ");
                    opcao = Integer.parseInt(sc.nextLine().trim());

                    List<Baia> resultado = new LinkedList<>();
                    if(opcao == 1){
                        System.out.printf("Digite o código: ");
                        Long codigo = Long.parseLong(sc.nextLine().trim());

                        Baia baiaBuscada = baiaDAO.pesquisar(codigo);
                        if(baiaBuscada != null)
                            resultado.add(baiaBuscada);
                    }
                    else if(opcao == 2){
                        System.out.printf("Digite a identificação (ou parte dela): ");
                        String idenfificacao = sc.nextLine().trim();

                        resultado = baiaDAO.pesquisarPorIdentificacao(idenfificacao);
                    }
                    else if(opcao == 3){
                        System.out.printf("Qual tipo de baia deseja pesquisar? \n1 - COMUM \n2 - ISOLAMENTO \n3 - UTI \n4 - TODOS \nOpção: ");
                        opcao = Integer.parseInt(sc.nextLine().trim());

                        if(opcao == 1){
                            System.out.println("COMUM: ");
                            mostrarBaia(baiaDAO.pesquisarLivrePorTipo(TipoBaia.COMUM));
                        }
                        else if(opcao == 2){
                            System.out.println("------\n\nISOLAMENTO: ");
                            mostrarBaia(baiaDAO.pesquisarLivrePorTipo(TipoBaia.ISOLAMENTO));
                        }
                        else if(opcao == 3){
                            System.out.println("------\n\nUTI: ");
                            mostrarBaia(baiaDAO.pesquisarLivrePorTipo(TipoBaia.UTI));
                        }
                        else {
                            System.out.println("COMUM: ");
                            mostrarBaia(baiaDAO.pesquisarLivrePorTipo(TipoBaia.COMUM));

                            System.out.println("------\n\nISOLAMENTO: ");
                            mostrarBaia(baiaDAO.pesquisarLivrePorTipo(TipoBaia.ISOLAMENTO));

                            System.out.println("------\n\nUTI: ");
                            mostrarBaia(baiaDAO.pesquisarLivrePorTipo(TipoBaia.UTI));
                        }

                        System.out.println("Pressione ENTER para continuar...");
                        sc.nextLine();
                        opcao = 3;
                    }

                    if(opcao != 4 && opcao != 3){
                        mostrarBaia(resultado);

                        System.out.println("Pressione ENTER para continuar...");
                        sc.nextLine();
                    }
                }
            }
            else if(opcao == 3){
                System.out.printf("Digite o código da baia: ");
                Long codigo = Long.parseLong(sc.nextLine().trim());

                Baia baiaBuscada = baiaDAO.pesquisar(codigo);

                if(baiaBuscada == null){
                    System.out.println("Baia não encontrada. Pressione ENTER para continuar...");
                    sc.nextLine();
                }
                else{
                    System.out.printf("Digite a nova identificação da baia: ");
                    String identificacao = sc.nextLine().trim();
    
                    TipoBaia tipoBaia = null;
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
                    
                    baiaBuscada.setIdentificacao(identificacao);
                    baiaBuscada.setTipo(tipoBaia);
                    
                    if(baiaDAO.alterar(baiaBuscada))
                        System.out.printf("Baia alterada. ");
                    else
                        System.out.printf("Erro ao alterar baia. ");
                    
                    System.out.println("Pressione ENTER para continuar...");
                    sc.nextLine();
                }

            }
            else if(opcao == 4){
                System.out.printf("Digite o código da baia: ");
                Long codigo = Long.parseLong(sc.nextLine().trim());

                Baia baiaBuscado = baiaDAO.pesquisar(codigo);
                if(baiaBuscado == null){
                    System.out.println("Baia não encontrado. Pressione ENTER para continuar...");
                    sc.nextLine();
                }
                else{
                    if(baiaDAO.inativar(baiaBuscado))
                        System.out.printf("Baia inativada. ");
                    else
                        System.out.printf("Erro ao inativar baia. ");

                    System.out.println("Pressione ENTER para continuar...");
                    sc.nextLine();
                }
            }
            else if(opcao == 5){
                return;
            }
        }
    }

    static void menuInternacao(Scanner sc, InternacaoDAO internacaoDAO, AnimalDAO animalDAO, BaiaDAO baiaDAO, ProcedimentoDAO procedimentoDAO, DAOFactory factory) throws Throwable{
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
                        
                        List<Animal> resultado = new LinkedList<>();

                        if(opcao == 1){
                            System.out.printf("Digite o código: ");
                            Long codigo = Long.parseLong(sc.nextLine().trim());

                            Animal animalBuscado = animalDAO.pesquisar(codigo);
                            if(animalBuscado != null)
                                resultado.add(animalBuscado);
                        }
                        else if(opcao == 2){
                            System.out.printf("Digite o nome: ");
                            String nome = sc.nextLine().trim();

                            resultado = animalDAO.pesquisarPorNome(nome);
                        }
                        else if(opcao == 3){
                            System.out.printf("Digite o nome o CPF: ");
                            String nome_cpf = sc.nextLine().trim();

                            resultado = animalDAO.pesquisarPorNomeCPFTutor(nome_cpf);
                        }
                        opcao = 0;
                        
                        mostrarAnimal(resultado);
                        if(resultado.size() == 0){
                            System.out.println("Pressione ENTER para continuar...");
                            sc.nextLine();
                        }
                        else{
                            System.out.printf("Digite o código do animal: ");
                            Long codigo = Long.parseLong(sc.nextLine().trim());

                            animal = animalDAO.pesquisar(codigo);
                            if(animal == null){
                                System.out.println("Animal não encontrado. Pressione ENTER para continuar...");
                                sc.nextLine();
                            }
                        }
                    }
                    else if(opcao == 2){
                        limparTela();
                        System.out.printf("[PESQUISAR BAIAS - INTERNAÇÃO] \n1 - Pelo código \n2 - Pela identificação \n3 - Listar baias livres \nOpção: ");
                        opcao = Integer.parseInt(sc.nextLine().trim());
                        
                        List<Baia> resultado = new LinkedList<>();
                        if(opcao == 1){
                            System.out.printf("Digite o código: ");
                            Long codigo = Long.parseLong(sc.nextLine().trim());

                            Baia baiaBuscada = baiaDAO.pesquisar(codigo);
                            if(baiaBuscada != null)
                                resultado.add(baiaBuscada);
                        }
                        else if(opcao == 2){
                            System.out.printf("Digite a identificação (ou parte dela): ");
                            String idenfificacao = sc.nextLine().trim();

                            resultado = baiaDAO.pesquisarPorIdentificacao(idenfificacao);
                        }
                        else if(opcao == 3){
                            List<Baia> resultadoAux = new LinkedList<>();
                            System.out.printf("Qual tipo de baia deseja pesquisar? \n1 - COMUM \n2 - ISOLAMENTO \n3 - UTI \n4 - TODOS \nOpção: ");
                            opcao = Integer.parseInt(sc.nextLine().trim());

                            if(opcao == 1){
                                System.out.println("COMUM: ");
                                resultadoAux = baiaDAO.pesquisarLivrePorTipo(TipoBaia.COMUM);
                                mostrarBaia(resultadoAux);
                                resultado.addAll(resultadoAux);
                            }
                            else if(opcao == 2){
                                System.out.println("------\n\nISOLAMENTO: ");
                                resultadoAux = baiaDAO.pesquisarLivrePorTipo(TipoBaia.ISOLAMENTO);
                                mostrarBaia(resultadoAux);
                                resultado.addAll(resultadoAux);
                            }
                            else if(opcao == 3){
                                System.out.println("------\n\nUTI: ");
                                resultadoAux = baiaDAO.pesquisarLivrePorTipo(TipoBaia.UTI);
                                mostrarBaia(resultadoAux);
                                resultado.addAll(resultadoAux);
                            }
                            else {
                                System.out.println("COMUM: ");
                                resultadoAux = baiaDAO.pesquisarLivrePorTipo(TipoBaia.COMUM);
                                mostrarBaia(resultadoAux);
                                resultado.addAll(resultadoAux);

                                System.out.println("------\n\nISOLAMENTO: ");
                                resultadoAux = baiaDAO.pesquisarLivrePorTipo(TipoBaia.ISOLAMENTO);
                                mostrarBaia(resultadoAux);
                                resultado.addAll(resultadoAux);

                                System.out.println("------\n\nUTI: ");
                                resultadoAux = baiaDAO.pesquisarLivrePorTipo(TipoBaia.UTI);
                                mostrarBaia(resultadoAux);
                                resultado.addAll(resultadoAux);
                            }
                            opcao = 3;


                            
                        }
                        if(opcao != 3)
                            mostrarBaia(resultado);
                        
                        if(resultado.size() == 0){
                            System.out.println("Pressione ENTER para continuar...");
                            sc.nextLine();
                        }
                        else{
                            System.out.printf("Digite o código da baia: ");
                            Long codigo = Long.parseLong(sc.nextLine().trim());
                            
                            baia = baiaDAO.pesquisar(codigo);
                            if(baia == null){
                                System.out.println("Baia não encontrada. Pressione ENTER para continuar...");
                                sc.nextLine();
                            }
                        }
                        opcao = 0;
                    }
                    else if(opcao == 3){
                        if(animal == null || baia == null){
                            System.out.println("Animal ou baia não informados. Pressione ENTER para continuar...");
                            sc.nextLine();
                        }
                        else{
                            System.out.printf("Digite o nome do veterinário: ");
                            String nome_veterinario = sc.nextLine().trim();
                            
                            Internacao novaInternacao = new Internacao(animal, baia, nome_veterinario, LocalDate.now(), LocalTime.now(), null, null, StatusInternacao.ATIVA);

                            try{
                                factory.iniciarTransacao();

                                internacaoDAO.abrirInternacao(novaInternacao);

                                factory.finalizarTransacao();

                                System.out.println("Internação criada. Pressione ENTER para continuar...");
                                sc.nextLine();
                            }
                            catch(RuntimeException | SQLException ex){
                                factory.abortarTransacao();
                                throw ex;
                            }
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
                mostrarInternacao(internacaoDAO.pesquisarTodasAtivas());

                System.out.printf("Digite o código da internação: ");
                Long codigo = Long.parseLong(sc.nextLine().trim());

                Internacao internacaoBuscada = internacaoDAO.pesquisar(codigo);
                if(internacaoBuscada == null || internacaoBuscada.getStatus() != StatusInternacao.ATIVA){
                    System.out.println("Internação não encontrada. Pressione ENTER para continuar...");
                    sc.nextLine();
                }
                else{
                    System.out.println("Adicionando procedimento da internação...");

                    TipoProcedimento tipoProcedimento = null;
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

                    ProcedimentoRealizado novoPR = internacaoBuscada.registrarProcedimento(tipoProcedimento, descricao, valor_base);

                    Long prCod = procedimentoDAO.lancarProcedimento(internacaoBuscada.getCodigo(), novoPR);
                    System.out.println("Procedimento de número " + prCod + " lançado. Pressione ENTER para continuar...");
                    sc.nextLine();
                }
            }
            else if(opcao == 3){
                mostrarInternacao(internacaoDAO.pesquisarTodasAtivas());

                System.out.printf("Digite o código da internação: ");
                Long codigo = Long.parseLong(sc.nextLine().trim());

                Internacao internacaoBuscada = internacaoDAO.pesquisar(codigo);
                if(internacaoBuscada == null || internacaoBuscada.getStatus() != StatusInternacao.ATIVA){
                    System.out.println("Internação não encontrada. Pressione ENTER para continuar...");
                    sc.nextLine();
                }
                else{
                    StatusInternacao statusInternacao = null;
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

                    try{
                        factory.iniciarTransacao();

                        System.out.println(internacaoBuscada.fecharContaHospitalar(statusInternacao));
                        internacaoDAO.encerrarInternacao(internacaoBuscada);
                        
                        factory.finalizarTransacao();

                        System.out.println("Pressione ENTER para continuar...");
                        sc.nextLine();
                    }
                    catch(RuntimeException | SQLException ex){
                        factory.abortarTransacao();
                        throw ex;
                    }

                }

            }
            else if(opcao == 4){
                opcao = 0;
                while(opcao != 4){
                    limparTela();
                    System.out.printf("[PESQUISAR INTERNAÇÃO] \n1 - Por Animal ou CPF/Nome do Tutor \n2 - Por Período de Data de Entrada \n3 - Por Período de Data de Saída \n4 - Voltar \nOpção: ");
                    opcao = Integer.parseInt(sc.nextLine().trim());

                    List<Internacao> resultado = new LinkedList<>();

                    if(opcao == 1){
                        System.out.printf("Digite o nome do animal, do tutor ou CPF: ");
                        String texto = sc.nextLine().trim();

                        resultado = internacaoDAO.pesquisarPorAnimalCPFNomeTutor(texto);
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
                        
                        resultado = internacaoDAO.pesquisarPorPeriodoDataEntrada(LD1, LD2);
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
                        
                        resultado = internacaoDAO.pesquisarPorPeriodoDataSaida(LD1, LD2);
                    }

                    if(opcao != 4){
                        mostrarInternacao(resultado);
                        if(resultado.size() == 0){
                            System.out.println("Nenhuma internação encontrada. Pressione ENTER para continuar...");
                            sc.nextLine();
                        }
                        else{
                            System.out.printf("Digite o código da internação para ver mais detalhes: ");
                            Long codigo = Long.parseLong(sc.nextLine().trim());

                            Internacao internacaoBuscada = internacaoDAO.pesquisar(codigo);
                            if(internacaoBuscada == null){
                                System.out.println("Internação não encontrada. Pressione ENTER para continuar...");
                                sc.nextLine();
                            }
                            else{
                                mostrarInternacaoCompleta(internacaoBuscada);

                                System.out.println("\nPressione ENTER para continuar...");
                                sc.nextLine();
                            }
                        }
                    }
                }
            }
            else if(opcao == 5){
                return;
            }
        }
    }
}
