package ProjetoBanco;

import java.io.IOException;
import java.util.List;

/**
 * Define as operações de um sistema bancário simples: gerenciamento de
 * contas, movimentações financeiras, consulta de transações e persistência
 * dos dados em arquivo.
 */
public interface Banco {

    /**
     * Cadastra uma nova conta no banco.
     *
     * @param conta conta a ser cadastrada (ContaCorrente ou ContaPoupanca)
     * @throws BancoException se já existir uma conta com o mesmo número
     */
    void cadastrar(Conta conta) throws BancoException;

    /**
     * Pesquisa e retorna a conta com o número informado.
     *
     * @param num número da conta procurada
     * @return a conta encontrada
     * @throws BancoException se nenhuma conta com esse número existir
     */
    Conta pesquisar(String num) throws BancoException;

    /**
     * Remove do banco a conta com o número informado.
     *
     * @param num número da conta a ser removida
     * @throws BancoException se a conta não for encontrada
     */
    void remover(String num) throws BancoException;

    /**
     * Deposita um valor em uma conta, somando-o ao saldo e registrando
     * a transação no extrato.
     *
     * @param num   número da conta que receberá o depósito
     * @param valor quantia a ser depositada (deve ser maior que zero)
     * @throws BancoException se a conta não existir ou o valor for inválido
     */
    void depositar(String num, double valor) throws BancoException;

    /**
     * Saca um valor de uma conta, subtraindo-o do saldo e registrando
     * a transação no extrato. Contas correntes podem utilizar o limite.
     *
     * @param num   número da conta de onde o valor será sacado
     * @param valor quantia a ser sacada (deve ser maior que zero)
     * @throws BancoException se a conta não existir, o valor for inválido
     *                        ou o saldo (com limite, quando houver) for insuficiente
     */
    void sacar(String num, double valor) throws BancoException;

    /**
     * Transfere um valor entre duas contas: saca da conta de origem e
     * deposita na conta de destino, registrando as duas transações.
     *
     * @param origem  número da conta de origem
     * @param destino número da conta de destino
     * @param valor   quantia a ser transferida (deve ser maior que zero)
     * @throws BancoException se alguma conta não existir, o valor for inválido,
     *                        a origem e o destino forem iguais ou o saldo for insuficiente
     */
    void transferir(String origem, String destino, double valor) throws BancoException;

    /**
     * Retorna uma lista com todas as contas cadastradas no banco.
     *
     * @return nova lista contendo as contas existentes
     */
    List<Conta> listar();

    /**
     * Grava todas as contas e suas transações no arquivo informado.
     *
     * @param arquivo caminho do arquivo de persistência
     * @throws IOException se ocorrer erro de escrita no arquivo
     */
    void salvar(String arquivo) throws IOException;

    /**
     * Carrega as contas e transações do arquivo informado, substituindo
     * os dados mantidos em memória. Se o arquivo não existir, nada é feito.
     *
     * @param arquivo caminho do arquivo de persistência
     * @throws IOException se ocorrer erro de leitura no arquivo
     */
    void carregar(String arquivo) throws IOException;

    /**
     * Imprime no console o extrato da conta informada, listando suas
     * transações e o saldo atual.
     *
     * @param num número da conta cujo extrato será exibido
     * @throws BancoException se a conta não for encontrada
     */
    void emitirExtrato(String num) throws BancoException;

    /**
     * Retorna todas as transações das contas pertencentes ao cliente com
     * o CPF informado, ordenadas da mais antiga para a mais recente.
     *
     * @param cpf CPF do cliente
     * @return lista com as transações do cliente, em ordem cronológica
     * @throws BancoException se nenhum cliente com esse CPF possuir conta
     */
    List<Transacao> obterTransacoesDoCliente(String cpf) throws BancoException;
}
