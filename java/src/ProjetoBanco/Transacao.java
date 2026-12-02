package ProjetoBanco;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Transacao {

    private int id;
    private String tipo;
    private double valor;
    private LocalDateTime dataHora;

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

    public String getTipo() {
        return tipo;
    }

    public double getValor() {
        return valor;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    // Vira uma linha do extrato
    @Override
    public String toString() {
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        return String.format(Locale.forLanguageTag("pt-BR"), "%d | %s | %s | R$ %.2f",
                id, dataHora.format(formato), tipo, valor);
    }
}
