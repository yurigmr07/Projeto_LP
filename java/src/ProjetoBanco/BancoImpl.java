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


public class BancoImpl implements Banco {

    private List<Conta> contas = new ArrayList<>();

    @Override
    public void cadastrar(Conta conta) throws BancoException {
//contains lista,que se apoia no equals da Conta (compara pelo número). Se existir elemento(existente) e número da conta igual, lança erro
        if (contas.contains(conta)) {   
            throw new BancoException("Já existe uma conta com o número " + conta.getNum() + ".");
        }
        contas.add(conta);
    }

    @Override
    public Conta pesquisar(String num) throws BancoException {
        Conta conta = buscar(num);
        if (conta == null) {
            throw new BancoException("Conta " + num + " não encontrada.");
        }
        return conta;
    }

    @Override
    public void remover(String num) throws BancoException {
        contas.remove(pesquisar(num));
    }

    @Override
    public void depositar(String num, double valor) throws BancoException {
        pesquisar(num).depositar(valor);
    }

    @Override
    public void sacar(String num, double valor) throws BancoException {
        pesquisar(num).sacar(valor);
    }

    @Override
    public void transferir(String origem, String destino, double valor) throws BancoException {
        Conta contaOrigem = pesquisar(origem);
        Conta contaDestino = pesquisar(destino);
        // chama o método transferir que está dentro da classe Conta
        contaOrigem.transferir(contaDestino, valor);
    }

    @Override
    public List<Conta> listar() {
        return new ArrayList<>(contas);
    }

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

    @Override
    public void salvar(String arquivo) throws IOException {
        //abre escrita
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(arquivo))) {
            for (Conta c : contas) {
                String tipo;
                double extra;
                //Descobrir o tipo da conta
                if (c instanceof ContaCorrente) {
                    tipo = "CORRENTE";
                    extra = ((ContaCorrente) c).getLimite();
                } else {
                    tipo = "POUPANCA";
                    extra = ((ContaPoupanca) c).getTaxaRendimento();
                }
                Cliente cli = c.getTitular();
                Endereco end = cli.getEndereco();

                //Escrever a linha da conta
                bw.write("CONTA;" + tipo + ";" + c.getNum() + ";" + limpar(c.getAgencia()) + ";"
                        + c.consultarSaldo() + ";" + c.getDataAbertura() + ";" + extra + ";"
                        + limpar(cli.getCpf()) + ";" + limpar(cli.getNome()) + ";"
                        + cli.getDataNascimento() + ";" + limpar(cli.getTelefone()) + ";"
                        + limpar(end.getRua()) + ";" + end.getNumero() + ";" + limpar(end.getBairro()) + ";"
                        + limpar(end.getCidade()) + ";" + limpar(end.getEstado()));
                bw.newLine();

                //Escrever as transações da conta
                for (Transacao t : c.getTransacoes()) {
                    bw.write("TRANS;" + c.getNum() + ";" + t.getId() + ";" + t.getTipo() + ";"
                            + t.getValor() + ";" + t.getDataHora());
                    bw.newLine();
                }
            }
        }
    }

    @Override
    public void carregar(String arquivo) throws IOException {
        //Verificar se o arquivo existe
        File f = new File(arquivo);
        if (!f.exists()) {
            return;
        }
        //limpa
        contas.clear();
        //Abre para leitura
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String linha;
            //Ler linha e pega a proxima
            while ((linha = br.readLine()) != null) {
                if (linha.trim().isEmpty()) {
                    continue;
                }
                //quebra linha dividindo cada atributo no toString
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

    // Tira o ";" dos textos do arquivo
    private String limpar(String texto) {
        return texto == null ? "" : texto.replace(";", ",");
    }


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
