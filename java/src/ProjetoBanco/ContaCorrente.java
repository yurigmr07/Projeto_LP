package ProjetoBanco;

import java.time.LocalDate;

public class ContaCorrente extends Conta {

    private double limite;

    // Cria uma conta corrente com os dados da conta base e o limite do
    // cheque especial
    public ContaCorrente(String num, Cliente titular, String agencia, double saldo,
                         LocalDate dataAbertura, double limite) {
        super(num, titular, agencia, saldo, dataAbertura);
        this.limite = limite;
    }

    // Saca o valor permitindo que o saldo fique negativo até o limite do
    // cheque especial. Lança BancoException se o valor for inválido ou se
    // saldo + limite forem insuficientes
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

    // Retorna o limite do cheque especial da conta
    public double getLimite() {
        return limite;
    }
}
