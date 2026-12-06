package ProjetoBanco;

import java.time.LocalDate;

public class ContaCorrente extends Conta {

    private double limite;

    public ContaCorrente(String num, Cliente titular, String agencia, double saldo,
                         LocalDate dataAbertura, double limite) {
        super(num, titular, agencia, saldo, dataAbertura);
        this.limite = limite;
    }

    @Override
    public void sacar(double valor) throws BancoException {
        if (valor <= 0) {
            throw new BancoException("O valor do saque negativo! Informe um valor maior que 0");
        }
        if (valor > saldo + limite) {
            throw new BancoException("Saldo + limite insuficientes para o saque.");
        }
        saldo -= valor;
        registrar("SAQUE", valor);
    }

    public double getLimite() {
        return limite;
    }
}
