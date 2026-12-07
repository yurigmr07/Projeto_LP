package ProjetoBanco;

// Exceção específica do sistema bancário, usada para erros de regra de
// negócio, como conta inexistente, saldo insuficiente ou dados inválidos
public class BancoException extends Exception {

    // Cria a exceção com a mensagem que será exibida ao usuário
    public BancoException(String message) {
        super(message);
    }
}
