import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.Scanner;

public class Main {
    public static void main (String[] args) {

        Scanner scanner = new Scanner(System.in);
        RoboDAO dao = new RoboDAO();   // todos os dados do campeonato ficam no banco

        int escolha = 0;
        Robo robo1 = null;
        Robo robo2 = null;

         /*
            O código deverá ser positivo e exclusivo; o nome não poderá estar vazio; o ataque deverá estar entre 10 e 30; 
            e a defesa, entre 0 e 20. Cada robô começará com 100 de energia e os demais indicadores zerados.
            Realizar um combate: possuir pelo menos 30 de energia
        */

       do {
            System.out.println("========== CAMPEONATO DE ROBÔS ==========");
            System.out.println(" (1) Cadastrar robô");
            System.out.println(" (2) Buscar robô por código");
            System.out.println(" (3) Listar robôs");
            System.out.println(" (4) Escolha de Robôs para Combate");
            System.out.println(" (5) Executar Combate");
            System.out.println(" (6) Recuperar Energia");
            System.out.println(" (7) Sair");

            try {
                escolha = scanner.nextInt();
            } catch (InputMismatchException e) {
                System.out.println("Entrada inválida, informe um número.");
                scanner.nextLine();
                continue;
            }

            switch (escolha) {
                case 1: { // (1) Cadastrar robô
                    // NOVO: pergunta o tipo
                    int tipo = 0;
                    try {
                        System.out.println("Tipo do robô: (1) Ofensivo  (2) Defensivo  (3) Equilibrado");
                        tipo = scanner.nextInt();
                    } catch (InputMismatchException e) {
                        System.out.println("Entrada inválida, informe um número.");
                        scanner.nextLine();
                        break;
                    }

                    if (tipo < 1 || tipo > 3) {
                        System.out.println("Tipo inválido.");
                        break;
                    }

                    int codigo = 0;
                    try {
                        System.out.println("Informe o código do robô");
                        codigo = scanner.nextInt();
                    } catch (InputMismatchException e) {
                        System.out.println("Entrada inválida, informe um número.");
                        scanner.nextLine();
                        break;
                    }

                    try {
                        if (dao.existe(codigo)) {
                            System.out.println("Código já cadastrado.");
                            break;
                        }
                    } catch (Exception e) {
                        System.out.println(e.getMessage());
                        break;
                    }

                    String limpaEnter = scanner.nextLine();

                    //o nome não poderá estar vazio
                    System.out.println("Informe o nome do robô");
                    String nome = scanner.nextLine();

                    //  o ataque deverá estar entre 10 e 30
                    int ataque = 0;
                    int defesa = 0;
                    try {
                        System.out.println("Ataque (10 a 30)");
                        ataque = scanner.nextInt();

                        //e a defesa, entre 0 e 20
                        System.out.println("Defesa (0 a 20)");
                        defesa = scanner.nextInt();
                    } catch (InputMismatchException e) {
                        System.out.println("Entrada inválida, informe um número.");
                        scanner.nextLine();
                        break;
                    }

                    // ===== SUBSTITUI o try antigo =====
                    try {
                        Robo robo = null;

                        switch (tipo) {

                            case 1: 
                                robo = new RoboOfensivo(codigo, nome, ataque, defesa); 
                            break;

                            case 2: 
                                robo = new RoboDefensivo(codigo, nome, ataque, defesa); 
                            break;

                            case 3: 
                                robo = new RoboEquilibrado(codigo, nome, ataque, defesa); 
                            break;
                        }

                        // grava no banco; a mensagem de sucesso só aparece depois da gravação
                        dao.inserir(robo);
                        System.out.println("Robô cadastrado com sucesso!");
                    } catch (Exception e) {
                        System.out.println(e.getMessage());
                    }

                break;
                }

                case 2:{ // (2) Buscar robô por código
                    try {
                        Robo robo = buscaRobo(scanner, dao, 0);
                        robo.consultarRobos();
                    } catch (Exception e){
                        System.out.println(e.getMessage());
                    }
                    
                break;
                }

                case 3:{ //(3) Listar robôs
                    try {
                        ArrayList<Robo> robos = dao.listar();

                        if (robos.isEmpty()) {
                            System.out.println("Nenhum robô cadastrado.");
                        }
                        for (Robo robo : robos) {
                            robo.consultarRobos();
                        }
                    } catch (Exception e) {
                        System.out.println(e.getMessage());
                    }
                break;
                }

                /*
                Solicitar os códigos de dois robôs distintos. Ambos deverão existir e possuir pelo menos 30 de energia
                */
                case 4: { // (4) Realizar combate (Etapa Escolha de robôs)

                    robo1 = null;
                    robo2 = null;

                    try {
                        if (dao.contar() < 2) {
                            System.out.println("Impossível realizar combate. É necessário ter pelo menos dois robôs cadastrados." );
                            break;
                        }

                        robo1 = buscaRobo(scanner, dao, 1);
                        robo2 = buscaRobo(scanner, dao, 2);

                        if (robo1.getCodigo() == robo2.getCodigo()) {
                            throw new Exception( "Impossível realizar combate. Os códigos dos robôs devem ser diferentes.");
                        }

                        //possuir pelo menos 30 de energia
                        if (robo1.getEnergia() < Robo.ENERGIA_MIN || robo2.getEnergia() < Robo.ENERGIA_MIN) {

                            throw new Exception("Os dois robôs precisam possuir pelo menos 30 de energia.");
                        }
                        
                    } catch (Exception e) {
                        System.out.println(e.getMessage());
                        robo1 = null;
                        robo2 = null;
                        break;
                    }

                    System.out.println("Robôs Prontos para inciar combate.");
                    System.out.println(robo1.getNome() + " x " + robo2.getNome());
                    

                    break;
                }
                
                case 5:{ //(5) Executar Combate

                    if (robo1 == null || robo2 == null) {
                        System.out.println("Escolha os robôs primeiro (opção 4).");
                        break;
                    }

                    // Recarrega os dois do banco para lutar com o estado mais recente gravado
                    try {
                        robo1 = dao.buscarPorCodigo(robo1.getCodigo());
                        robo2 = dao.buscarPorCodigo(robo2.getCodigo());

                        if (robo1 == null || robo2 == null) {
                            throw new Exception("Um dos robôs não existe mais no banco.");
                        }
                        if (robo1.getEnergia() < Robo.ENERGIA_MIN || robo2.getEnergia() < Robo.ENERGIA_MIN) {
                            throw new Exception("Os dois robôs precisam possuir pelo menos 30 de energia.");
                        }
                    } catch (Exception e) {
                        System.out.println(e.getMessage());
                        robo1 = null;
                        robo2 = null;
                        break;
                    }

                    /* O combate terá até cinco rodadas
                    O robô com menos pontos atacará primeiro em todas as rodadas daquele combate. 
                    Em caso de empate, começará o de menor código. Essa ordem será definida antes do início da luta.
                    */
                    Robo roboPrimeiro = null;
                    Robo roboSegundo = null;

                    if (robo1.getPontos() < robo2.getPontos()) {
                        roboPrimeiro = robo1;
                        roboSegundo = robo2;
                    } else if (robo1.getPontos() > robo2.getPontos()) {
                        roboPrimeiro = robo2;
                        roboSegundo = robo1;
                    } else {

                        if (robo1.getCodigo() < robo2.getCodigo()) {
                            roboPrimeiro = robo1;
                            roboSegundo = robo2;
                        } else {
                            roboPrimeiro = robo2;
                            roboSegundo = robo1;
                        }

                    }

                    System.out.println("Começa atacando: " + roboPrimeiro.getNome());

                    for (int i = 0; i < 5; i++) {

                        System.out.println( (i + 1) + "ª Rodada");

                        int dano = roboPrimeiro.calcularDano(roboSegundo, i + 1);

                        roboSegundo.receberDano(dano);

                        System.out.println(roboPrimeiro.getNome() + " causou " + dano + " de dano em "+ roboSegundo.getNome() + " (energia: " + roboSegundo.getEnergia() + ")");

                        if (roboSegundo.getEnergia() == 0) {
                            break; 
                        }

                        // Ataque do segundo
                        dano = roboSegundo.calcularDano(roboPrimeiro, i + 1);

                        roboPrimeiro.receberDano(dano);

                        System.out.println(roboSegundo.getNome() + " causou " + dano + " de dano em "+ roboPrimeiro.getNome() + " (energia: " + roboPrimeiro.getEnergia() + ")");

                        if (roboPrimeiro.getEnergia() == 0) {
                            break;
                        }

                    }

                    /*
                    Caso ambos sobrevivam às cinco rodadas, vencerá aquele com mais energia restante. Se as energias forem iguais, haverá empate.
                    O vencedor receberá três pontos e uma vitória; o perdedor receberá uma derrota. Em caso de empate, cada participante receberá um ponto, 
                    sem alteração nas vitórias e derrotas.
                    A energia restante será mantida para os próximos combates.
                    */

                    String resultado;

                    if (roboPrimeiro.getEnergia() == roboSegundo.getEnergia()) {
                        roboPrimeiro.registrarEmpate();
                        roboSegundo.registrarEmpate();
                        resultado = "Empate!";
                    } else if (roboPrimeiro.getEnergia() > roboSegundo.getEnergia()) {
                        roboPrimeiro.registrarVitoria();
                        roboSegundo.registrarDerrota();
                        resultado = "Vencedor: " + roboPrimeiro.getNome();
                    } else {
                        roboSegundo.registrarVitoria();
                        roboPrimeiro.registrarDerrota();
                        resultado = "Vencedor: " + roboSegundo.getNome();
                    }

                    // Grava os dois robôs na mesma transação.
                    // O resultado só é mostrado depois da confirmação da gravação.
                    try {
                        dao.atualizarCombate(roboPrimeiro, roboSegundo);
                        System.out.println(resultado);
                    } catch (Exception e) {
                        System.out.println(e.getMessage());
                        System.out.println("Combate não registrado. Os dados em memória foram descartados e o banco permanece como estava.");
                    }

                    // Em qualquer caso, descarta os objetos: o próximo combate carrega tudo de novo do banco
                    robo1 = null;
                    robo2 = null;
                    roboPrimeiro = null;
                    roboSegundo = null;

                break;
                }

                case 6: { // (6) Recuperar Energia

                    /*
                    **Recuperar energia:** solicitar o código do robô e a quantidade de energia desejada, que deverá ser um número positivo e múltiplo de 10. 
                    Cada bloco de 10 de energia custará um ponto do campeonato. A operação somente será aceita se o robô tiver pontos suficientes e a energia 
                    final não ultrapassar 100. Se alguma condição falhar, a operação inteira deverá ser recusada.
                    */
                    try {
                        Robo robo = buscaRobo(scanner, dao, 0);

                        System.out.println("Informe a quantidade de energia: ");
                        int qtdEnergia = scanner.nextInt();

                        // a regra é validada no objeto; só se for válida é que o banco é atualizado
                        robo.recuperarEnergia(qtdEnergia);
                        dao.atualizar(robo);
                        // se atualizar() falhar, o objeto "robo" (local) é descartado e não é reutilizado
                        System.out.println("Energia recuperada! Energia atual: " + robo.getEnergia());

                    } catch (InputMismatchException e) {
                        System.out.println("Entrada inválida, informe um número.");
                        scanner.nextLine();
                    } catch (Exception e) {
                        System.out.println(e.getMessage());
                    }
                    break;
                }
                
                case 7:{
                    System.out.println("Saindo...!");
                break;
                }
            
                default:
                    System.out.println("Entrada inválida");
                break;
            }
       } while (escolha != 7);
        
        scanner.close();
    }

    public static Robo buscaRobo(Scanner scanner, RoboDAO dao, int numero) throws Exception {
        int cdg;
        try {
            System.out.println("Informe o código do robô " + (numero > 0 ? numero + " " : "") + "que deseja buscar:");
            cdg = scanner.nextInt();
        } catch (InputMismatchException e) {
            throw new Exception("Entrada inválida, informe um número."); 
        }
        Robo roboEncontrado = dao.buscarPorCodigo(cdg);

        if (roboEncontrado == null) {
            throw new Exception("Código do robô não encontrado.");
        }

        return roboEncontrado;
    }
}
