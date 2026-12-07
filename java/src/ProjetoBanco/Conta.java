package ProjetoBanco;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

// Classe base das contas (só se cria ContaCorrente ou ContaPoupanca)
public abstract class Conta {

    private String num;
    private Cliente titular;
    private String agencia;
    protected double saldo;                 // protected: as contas filhas também usam
    private LocalDate dataAbertura;
    protected List<Transacao> transacoes;   // protected: as contas filhas também usam

    // Cria a conta com os dados informados e inicia uma lista vazia de transações
    public Conta(String num, Cliente titular, String agencia, double saldo, LocalDate dataAbertura) {
        this.num = num;
        this.titular = titular;
        this.agencia = agencia;
        this.saldo = saldo;
        this.dataAbertura = dataAbertura;
        this.transacoes = new ArrayList<>();
    }

    // Retorna o número da conta
    public String getNum() {
        return num;
    }

    // Retorna o cliente titular da conta
    public Cliente getTitular() {
        return titular;
    }

    // Retorna a agência onde a conta foi aberta
    public String getAgencia() {
        return agencia;
    }

    // Retorna a data de abertura da conta
    public LocalDate getDataAbertura() {
        return dataAbertura;
    }

    // Retorna a lista de transações realizadas na conta
    public List<Transacao> getTransacoes() {
        return transacoes;
    }

    // Guarda uma operação na lista de transações da conta, gerando o próximo
    // id e usando a data/hora atual
    protected void registrar(String tipo, double valor) {
        int id = transacoes.size() + 1;
        transacoes.add(new Transacao(id, tipo, valor, LocalDateTime.now()));
    }

    // Soma o valor ao saldo e registra a transação como DEPOSITO.
    // Lança BancoException se o valor for menor ou igual a zero
    public void depositar(double valor) throws BancoException {
        if (valor <= 0) {
            throw new BancoException("O valor do depósito deve ser maior que zero.");
        }
        saldo += valor;
        registrar("DEPOSITO", valor);
    }

    // Subtrai o valor do saldo e registra a transação como SAQUE.
    // Lança BancoException se o valor for inválido ou o saldo insuficiente
    public void sacar(double valor) throws BancoException {
        if (valor <= 0) {
            throw new BancoException("O valor do saque deve ser maior que zero.");
        }
        if (valor > saldo) {
            throw new BancoException("Saldo insuficiente para o saque.");
        }
        saldo -= valor;
        registrar("SAQUE", valor);
    }

    // Transfere o valor para outra conta: saca da conta atual e deposita na
    // conta de destino. Lança BancoException se o destino for inválido ou o
    // saque falhar
    public void transferir(Conta destino, double valor) throws BancoException {
        if (destino == null || destino.equals(this)) {
            throw new BancoException("Conta de destino inválida.");
        }
        sacar(valor);              // se o saque falhar, nada é depositado
        destino.depositar(valor);
    }

    // Retorna o saldo atual da conta
    public double consultarSaldo() {
        return saldo;
    }

    // Compara duas contas pelo número: contas com o mesmo número são iguais
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Conta)) {
            return false;
        }
        Conta outra = (Conta) obj;
        return Objects.equals(num, outra.num);
    }

    // Gera o hash a partir do número da conta, coerente com o equals
    @Override
    public int hashCode() {
        return Objects.hash(num);
    }

    // Retorna uma descrição textual da conta com tipo, número, agência,
    // titular e saldo
    @Override
    public String toString() {
        return String.format("[%s] Conta %s | Agência %s | Titular: %s | Saldo: R$ %.2f",
                getClass().getSimpleName(), num, agencia, titular.getNome(), saldo);
    }
}
