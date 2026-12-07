package ProjetoBanco;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Transacao {

    private int id;
    private String tipo;
    private double valor;
    private LocalDateTime dataHora;

    // Cria uma transação imutável com id, tipo, valor e data/hora informados
    public Transacao(int id, String tipo, double valor, LocalDateTime dataHora) {
        this.id = id;
        this.tipo = tipo;
        this.valor = valor;
        this.dataHora = dataHora;
    }

    // Só getters: uma transação que já aconteceu não deve ser alterada
    public int getId() {
        return id;
    }

    // Retorna o tipo da transação (DEPOSITO, SAQUE ou RENDIMENTO)
    public String getTipo() {
        return tipo;
    }

    // Retorna o valor movimentado na transação
    public double getValor() {
        return valor;
    }

    // Retorna a data e hora em que a transação foi realizada
    public LocalDateTime getDataHora() {
        return dataHora;
    }

    // Vira uma linha do extrato, formatada como
    // "id | data/hora | tipo | valor"
    @Override
    public String toString() {
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        return String.format(Locale.forLanguageTag("pt-BR"), "%d | %s | %s | R$ %.2f",
                id, dataHora.format(formato), tipo, valor);
    }
}
