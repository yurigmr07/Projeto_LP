package ProjetoBanco;

import java.io.IOException;
import java.util.List;


public interface Banco {

    void cadastrar(Conta conta) throws BancoException;

    Conta pesquisar(String num) throws BancoException;

    void remover(String num) throws BancoException;

    void depositar(String num, double valor) throws BancoException;

    void sacar(String num, double valor) throws BancoException;

    void transferir(String origem, String destino, double valor) throws BancoException;

    List<Conta> listar();

    void salvar(String arquivo) throws IOException;

    void carregar(String arquivo) throws IOException;

    void emitirExtrato(String num) throws BancoException;

    List<Transacao> obterTransacoesDoCliente(String cpf) throws BancoException;
}
