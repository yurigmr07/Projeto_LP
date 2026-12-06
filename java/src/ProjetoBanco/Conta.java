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

    public Conta(String num, Cliente titular, String agencia, double saldo, LocalDate dataAbertura) {
        this.num = num;
        this.titular = titular;
        this.agencia = agencia;
        this.saldo = saldo;
        this.dataAbertura = dataAbertura;
        this.transacoes = new ArrayList<>();
    }

    public String getNum() {
        return num;
    }

    public Cliente getTitular() {
        return titular;
    }

    public String getAgencia() {
        return agencia;
    }

    public LocalDate getDataAbertura() {
        return dataAbertura;
    }

    public List<Transacao> getTransacoes() {
        return transacoes;
    }

    // Guarda uma operação na lista de transações da conta
    protected void registrar(String tipo, double valor) {
        int id = transacoes.size() + 1;
        transacoes.add(new Transacao(id, tipo, valor, LocalDateTime.now()));
    }

    public void depositar(double valor) throws BancoException {
        if (valor <= 0) {
            throw new BancoException("O valor do depósito deve ser maior que zero.");
        }
        saldo += valor;
        registrar("DEPOSITO", valor);
    }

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

    public void transferir(Conta destino, double valor) throws BancoException {
        if (destino == null || destino.equals(this)) {
            throw new BancoException("Conta de destino inválida.");
        }
        sacar(valor);              // se o saque falhar, nada é depositado
        destino.depositar(valor);
    }

    public double consultarSaldo() {
        return saldo;
    }

    // Duas contas são a mesma se tiverem o mesmo número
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

    @Override
    public int hashCode() {
        return Objects.hash(num);
    }

    @Override
    public String toString() {
        return String.format("[%s] Conta %s | Agência %s | Titular: %s | Saldo: R$ %.2f",
                getClass().getSimpleName(), num, agencia, titular.getNome(), saldo);
    }
}
