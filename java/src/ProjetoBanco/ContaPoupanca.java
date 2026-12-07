package ProjetoBanco;

import java.time.LocalDate;

// não fica negativa e rende juros
public class ContaPoupanca extends Conta {

    private double taxaRendimento;   // em %

    // Cria uma conta poupança com os dados da conta base e a taxa de
    // rendimento mensal em porcentagem
    public ContaPoupanca(String num, Cliente titular, String agencia, double saldo,
                         LocalDate dataAbertura, double taxaRendimento) {
        super(num, titular, agencia, saldo, dataAbertura);
        this.taxaRendimento = taxaRendimento;
    }

    // Calcula o rendimento sobre o saldo atual, soma-o ao saldo e registra
    // a transação como RENDIMENTO quando o valor é positivo
    public void renderJuros() {
        double rendimento = saldo * taxaRendimento / 100;
        if (rendimento > 0) {
            saldo += rendimento;
            registrar("RENDIMENTO", rendimento);
        }
    }

    // Retorna a taxa de rendimento da poupança em porcentagem
    public double getTaxaRendimento() {
        return taxaRendimento;
    }
}
