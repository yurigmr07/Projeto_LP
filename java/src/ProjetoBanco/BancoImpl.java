package ProjetoBanco;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// guarda as contas em um Array e grava/lê o arquivo
public class BancoImpl implements Banco {

    private List<Conta> contas = new ArrayList<>();

    // Cadastra a conta na lista, rejeitando números de conta já existentes
    @Override
    public void cadastrar(Conta conta) throws BancoException {
        if (contas.contains(conta)) {   // usa o equals da Conta (compara pelo número)
            throw new BancoException("Já existe uma conta com o número " + conta.getNum() + ".");
        }
        contas.add(conta);
    }

    // Pesquisa a conta pelo número e a retorna; lança BancoException se não
    // for encontrada
    @Override
    public Conta pesquisar(String num) throws BancoException {
        Conta conta = buscar(num);
        if (conta == null) {
            throw new BancoException("Conta " + num + " não encontrada.");
        }
        return conta;
    }

    // Remove a conta com o número informado; lança BancoException se ela
    // não existir
    @Override
    public void remover(String num) throws BancoException {
        contas.remove(pesquisar(num));
    }

    // Localiza a conta pelo número e delega o depósito para ela
    @Override
    public void depositar(String num, double valor) throws BancoException {
        pesquisar(num).depositar(valor);
    }

    // Localiza a conta pelo número e delega o saque para ela
    @Override
    public void sacar(String num, double valor) throws BancoException {
        pesquisar(num).sacar(valor);
    }

    // Localiza as contas de origem e destino e delega a transferência entre elas
    @Override
    public void transferir(String origem, String destino, double valor) throws BancoException {
        Conta contaOrigem = pesquisar(origem);
        Conta contaDestino = pesquisar(destino);
        contaOrigem.transferir(contaDestino, valor);
    }

    // Retorna uma cópia da lista de contas, protegendo a lista interna
    @Override
    public List<Conta> listar() {
        return new ArrayList<>(contas);
    }

    // Imprime no console o cabeçalho, as transações e o saldo atual da conta
    @Override
    public void emitirExtrato(String num) throws BancoException {
        Conta conta = pesquisar(num);
        System.out.println("===== EXTRATO - Conta " + conta.getNum() + " =====");
        System.out.println("Titular: " + conta.getTitular().getNome());
        if (conta.getTransacoes().isEmpty()) {
            System.out.println("Nenhuma transação realizada.");
        }
        for (Transacao t : conta.getTransacoes()) {
            System.out.println(t);
        }
        System.out.printf("Saldo atual: R$ %.2f%n", conta.consultarSaldo());
    }

    // ---------- ARQUIVO ----------
    // Formato (um registro por linha, campos separados por ";"):
    // CONTA;tipo;num;agencia;saldo;dataAbertura;limite ou taxa;cpf;nome;dataNasc;telefone;rua;numero;bairro;cidade;estado
    // TRANS;numDaConta;id;tipo;valor;dataHora

    // Grava todas as contas e suas transações no arquivo, uma linha por
    // conta (CONTA) e uma linha por transação (TRANS)
    @Override
    public void salvar(String arquivo) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(arquivo))) {
            for (Conta c : contas) {
                String tipo;
                double extra;
                if (c instanceof ContaCorrente) {
                    tipo = "CORRENTE";
                    extra = ((ContaCorrente) c).getLimite();
                } else {
                    tipo = "POUPANCA";
                    extra = ((ContaPoupanca) c).getTaxaRendimento();
                }
                Cliente cli = c.getTitular();
                Endereco end = cli.getEndereco();

                bw.write("CONTA;" + tipo + ";" + c.getNum() + ";" + limpar(c.getAgencia()) + ";"
                        + c.consultarSaldo() + ";" + c.getDataAbertura() + ";" + extra + ";"
                        + limpar(cli.getCpf()) + ";" + limpar(cli.getNome()) + ";"
                        + cli.getDataNascimento() + ";" + limpar(cli.getTelefone()) + ";"
                        + limpar(end.getRua()) + ";" + end.getNumero() + ";" + limpar(end.getBairro()) + ";"
                        + limpar(end.getCidade()) + ";" + limpar(end.getEstado()));
                bw.newLine();

                for (Transacao t : c.getTransacoes()) {
                    bw.write("TRANS;" + c.getNum() + ";" + t.getId() + ";" + t.getTipo() + ";"
                            + t.getValor() + ";" + t.getDataHora());
                    bw.newLine();
                }
            }
        }
    }

    // Lê o arquivo e reconstrói as contas e transações em memória; linhas
    // inválidas são ignoradas e, se o arquivo não existir, nada é feito
    @Override
    public void carregar(String arquivo) throws IOException {
        File f = new File(arquivo);
        if (!f.exists()) {
            return;   // primeira execução: ainda não existe arquivo
        }
        contas.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String linha;
            while ((linha = br.readLine()) != null) {
                if (linha.trim().isEmpty()) {
                    continue;
                }
                String[] p = linha.split(";", -1);
                try {
                    if (p[0].equals("CONTA")) {
                        Endereco end = new Endereco(Integer.parseInt(p[12]), p[11], p[13], p[14], p[15]);
                        Cliente cli = new Cliente(p[8], p[7], LocalDate.parse(p[9]), p[10], end);
                        double saldo = Double.parseDouble(p[4]);
                        LocalDate abertura = LocalDate.parse(p[5]);
                        double extra = Double.parseDouble(p[6]);

                        Conta c;
                        if (p[1].equals("CORRENTE")) {
                            c = new ContaCorrente(p[2], cli, p[3], saldo, abertura, extra);
                        } else {
                            c = new ContaPoupanca(p[2], cli, p[3], saldo, abertura, extra);
                        }
                        if (!contas.contains(c)) {
                            contas.add(c);
                        }
                    } else if (p[0].equals("TRANS")) {
                        Conta c = buscar(p[1]);
                        if (c != null) {
                            c.getTransacoes().add(new Transacao(Integer.parseInt(p[2]), p[3],
                                    Double.parseDouble(p[4]), LocalDateTime.parse(p[5])));
                        }
                    }
                } catch (RuntimeException e) {
                    System.out.println("Linha ignorada no arquivo (formato inválido): " + linha);
                }
            }
        }
    }

    // Procura a conta pelo número; devolve null se não achar
    private Conta buscar(String num) {
        for (Conta c : contas) {
            if (c.getNum().equals(num)) {
                return c;
            }
        }
        return null;
    }

    // Tira o ";" dos textos do arquivo, substituindo por vírgula para não
    // quebrar o formato separado por ";"
    private String limpar(String texto) {
        return texto == null ? "" : texto.replace(";", ",");
    }


    // Junta as transações de todas as contas do cliente com o CPF informado
    // e as ordena da mais antiga para a mais recente (bubble sort)
    @Override
    public List<Transacao> obterTransacoesDoCliente(String cpf) throws BancoException {
        List<Transacao> resultado = new ArrayList<>();
        boolean achou = false;
        for (Conta c : contas) {
            if (c.getTitular().getCpf().equals(cpf)) {   // o cliente pode ter mais de uma conta
                achou = true;
                resultado.addAll(c.getTransacoes());
            }
        }
        if (!achou) {
            throw new BancoException("Nenhum cliente com o CPF " + cpf + " encontrado.");
        }
        for (int i = 0; i < resultado.size() - 1; i++) {
            for (int j = 0; j < resultado.size() - 1 - i; j++) {
                Transacao atual = resultado.get(j);
                Transacao proxima = resultado.get(j + 1);
                if (atual.getDataHora().isAfter(proxima.getDataHora())) {
                    resultado.set(j, proxima);       // troca de lugar
                    resultado.set(j + 1, atual);
                }
            }
        }
        return resultado;
    }
}
