package ProjetoBanco;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final String ARQUIVO = "contas.txt";
    private static Scanner sc = new Scanner(System.in);

    // Ponto de entrada: carrega os dados do arquivo, exibe o menu em loop e
    // executa a opção escolhida, tratando erros de negócio e de arquivo
    public static void main(String[] args) {
        Banco banco = new BancoImpl();

        try {
            banco.carregar(ARQUIVO);
            System.out.println("Dados carregados (" + banco.listar().size() + " conta(s)).");
        } catch (IOException e) {
            System.out.println("Não foi possível ler o arquivo: " + e.getMessage());
        }

        int opcao;
        do {
            mostrarMenu();
            opcao = lerInt("Escolha: ");

            // O try/catch fica aqui: qualquer BancoException vira uma mensagem na tela
            try {
                switch (opcao) {
                    case 1:
                        cadastrar(banco);
                        break;
                    case 2:
                        System.out.println(banco.pesquisar(lerTexto("Número da conta: ")));
                        break;
                    case 3:
                        banco.remover(lerTexto("Número da conta: "));
                        System.out.println("Conta removida.");
                        break;
                    case 4:
                        banco.depositar(lerTexto("Número da conta: "), lerDouble("Valor: "));
                        System.out.println("Depósito realizado.");
                        break;
                    case 5:
                        banco.sacar(lerTexto("Número da conta: "), lerDouble("Valor: "));
                        System.out.println("Saque realizado.");
                        break;
                    case 6:
                        banco.transferir(lerTexto("Conta de origem: "),
                                lerTexto("Conta de destino: "), lerDouble("Valor: "));
                        System.out.println("Transferência realizada.");
                        break;
                    case 7:
                        listar(banco);
                        break;
                    case 8:
                        banco.emitirExtrato(lerTexto("Número da conta: "));
                        break;
                    case 9:
                        banco.salvar(ARQUIVO);
                        System.out.println("Dados salvos em " + ARQUIVO);
                        break;
                    case 10:
                        renderJuros(banco);
                        break;
                    case 11:
                        listarTransacoesDoCliente(banco);
                        break;
                    case 0:
                        banco.salvar(ARQUIVO);
                        System.out.println("Dados salvos. Até logo!");
                        break;
                    default:
                        System.out.println("Opção inválida.");
                }
            } catch (BancoException e) {
                System.out.println("Erro: " + e.getMessage());
            } catch (IOException e) {
                System.out.println("Erro de arquivo: " + e.getMessage());
            }
        } while (opcao != 0);
    }

    // Imprime na tela todas as opções disponíveis no caixa eletrônico
    private static void mostrarMenu() {
        System.out.println("\n===== CAIXA ELETRÔNICO =====");
        System.out.println(" 1 - Cadastrar conta");
        System.out.println(" 2 - Pesquisar conta");
        System.out.println(" 3 - Remover conta");
        System.out.println(" 4 - Depositar");
        System.out.println(" 5 - Sacar");
        System.out.println(" 6 - Transferir");
        System.out.println(" 7 - Listar contas");
        System.out.println(" 8 - Emitir extrato");
        System.out.println(" 9 - Salvar dados");
        System.out.println("10 - Render juros (poupança)");
        System.out.println("11 - Transações de um cliente (CPF)");
        System.out.println(" 0 - Sair (salva automaticamente)");
    }

    // Lê os dados do tipo, da conta, do titular e do endereço, cria a conta
    // correspondente e a cadastra no banco
    private static void cadastrar(Banco banco) throws BancoException {
        int tipo = lerInt("Tipo (1 - Corrente, 2 - Poupança): ");
        if (tipo != 1 && tipo != 2) {
            throw new BancoException("Tipo de conta inválido.");
        }
        String num = lerTexto("Número da conta: ");
        String agencia = lerTexto("Agência: ");
        double saldo = lerDouble("Saldo inicial: ");
        double extra;
        if (tipo == 1) {
            extra = lerDouble("Limite do cheque especial: ");
        } else {
            extra = lerDouble("Taxa de rendimento (%): ");
        }

        System.out.println("--- Dados do titular ---");
        String nome = lerTexto("Nome: ");
        String cpf = lerTexto("CPF: ");
        LocalDate nascimento = lerData("Data de nascimento (dd/mm/aaaa): ");
        String telefone = lerTexto("Telefone: ");

        System.out.println("--- Endereço ---");
        String rua = lerTexto("Rua: ");
        int numeroCasa = lerInt("Número: ");
        String bairro = lerTexto("Bairro: ");
        String cidade = lerTexto("Cidade: ");
        String estado = lerTexto("Estado: ");

        if (saldo < 0 || extra < 0) {
            throw new BancoException("Saldo, limite e taxa não podem ser negativos.");
        }

        Endereco endereco = new Endereco(numeroCasa, rua, bairro, cidade, estado);
        Cliente titular = new Cliente(nome, cpf, nascimento, telefone, endereco);

        Conta conta;
        if (tipo == 1) {
            conta = new ContaCorrente(num, titular, agencia, saldo, LocalDate.now(), extra);
        } else {
            conta = new ContaPoupanca(num, titular, agencia, saldo, LocalDate.now(), extra);
        }
        banco.cadastrar(conta);
        System.out.println("Conta cadastrada.");
    }

    // Lista no console todas as contas cadastradas ou avisa se não há nenhuma
    private static void listar(Banco banco) {
        List<Conta> contas = banco.listar();
        if (contas.isEmpty()) {
            System.out.println("Nenhuma conta cadastrada.");
            return;
        }
        for (Conta c : contas) {
            System.out.println(c);
        }
    }

    // Solicita o CPF e imprime todas as transações do cliente em ordem
    // cronológica, ou avisa se ele ainda não movimentou nenhuma conta
    private static void listarTransacoesDoCliente(Banco banco) throws BancoException {
        List<Transacao> lista = banco.obterTransacoesDoCliente(lerTexto("CPF do cliente: "));
        if (lista.isEmpty()) {
            System.out.println("O cliente ainda não fez nenhuma transação.");
            return;
        }
        for (Transacao t : lista) {
            System.out.println(t);
        }
        System.out.println("Total: " + lista.size() + " transação(ões).");
    }

    // Pesquisa a conta e aplica os juros somente se ela for uma poupança;
    // caso contrário, lança BancoException
    private static void renderJuros(Banco banco) throws BancoException {
        Conta conta = banco.pesquisar(lerTexto("Número da conta: "));
        if (conta instanceof ContaPoupanca) {
            ((ContaPoupanca) conta).renderJuros();
            System.out.println("Juros aplicados. Novo saldo: R$ " + String.format("%.2f", conta.consultarSaldo()));
        } else {
            throw new BancoException("A conta informada não é uma poupança.");
        }
    }

    // ---------- LEITURA DO TECLADO ----------
    // Lê sempre a linha inteira (evita o problema do nextInt() com nextLine())

    // Lê um texto não vazio do teclado, trocando ";" por "," para preservar
    // o formato do arquivo
    private static String lerTexto(String msg) {
        while (true) {
            System.out.print(msg);
            String texto = sc.nextLine().trim().replace(";", ",");
            if (!texto.isEmpty()) {
                return texto;
            }
            System.out.println("Este campo não pode ficar vazio.");
        }
    }

    // Lê um número inteiro do teclado, repetindo a leitura até o valor ser
    // válido
    private static int lerInt(String msg) {
        while (true) {
            System.out.print(msg);
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Digite um número inteiro válido.");
            }
        }
    }

    // Lê um número decimal do teclado, aceitando vírgula ou ponto como
    // separador, e repete a leitura até o valor ser válido
    private static double lerDouble(String msg) {
        while (true) {
            System.out.print(msg);
            try {
                return Double.parseDouble(sc.nextLine().trim().replace(",", "."));
            } catch (NumberFormatException e) {
                System.out.println("Digite um valor válido (ex: 150.50).");
            }
        }
    }

    // Lê uma data no formato dd/mm/aaaa do teclado, repetindo a leitura até
    // a data ser válida
    private static LocalDate lerData(String msg) {
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        while (true) {
            System.out.print(msg);
            try {
                return LocalDate.parse(sc.nextLine().trim(), formato);
            } catch (DateTimeParseException e) {
                System.out.println("Data inválida. Use o formato dd/mm/aaaa.");
            }
        }
    }
}
