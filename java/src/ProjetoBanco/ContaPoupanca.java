package ProjetoBanco;

import java.time.LocalDate;

// não fica negativa e rende juros
public class ContaPoupanca extends Conta {

    private double taxaRendimento;   // em %

    public ContaPoupanca(String num, Cliente titular, String agencia, double saldo,
                         LocalDate dataAbertura, double taxaRendimento) {
        super(num, titular, agencia, saldo, dataAbertura);
        this.taxaRendimento = taxaRendimento;
    }

    public void renderJuros() {
        double rendimento = saldo * taxaRendimento / 100;
        if (rendimento > 0) {
            saldo += rendimento;
            registrar("RENDIMENTO", rendimento);
        }
    }

    public double getTaxaRendimento() {
        return taxaRendimento;
    }
}
