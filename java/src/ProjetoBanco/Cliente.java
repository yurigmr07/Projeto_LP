package ProjetoBanco;

import java.time.LocalDate;
import java.util.Objects;

public class Cliente {

    private String nome;
    private final String cpf; // não muda depois de criado e são obrigatório colocar os dados
    private final LocalDate dataNascimento;
    private String telefone;
    private Endereco endereco;

    // Cria o cliente com os dados informados; CPF e data de nascimento
    // passam a ser imutáveis
    public Cliente(String nome, String cpf, LocalDate dataNascimento, String telefone, Endereco endereco) {
        this.nome = nome;
        this.cpf = cpf;
        this.dataNascimento = dataNascimento;
        this.telefone = telefone;
        this.endereco = endereco;
    }


    // Retorna o nome do cliente
    public String getNome() {
        return nome;
    }

    // Altera o nome do cliente
    public void setNome(String nome) {
        this.nome = nome;
    }

    // Retorna o CPF do cliente
    public String getCpf() {
        return cpf;
    }

    // Retorna a data de nascimento do cliente
    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    // Retorna o telefone do cliente
    public String getTelefone() {
        return telefone;
    }

    // Altera o telefone do cliente
    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    // Retorna o endereço do cliente
    public Endereco getEndereco() {
        return endereco;
    }

    // Altera o endereço do cliente
    public void setEndereco(Endereco endereco) {
        this.endereco = endereco;
    }

    // Compara dois clientes pelo CPF: CPFs iguais indicam o mesmo cliente
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Cliente)) {
            return false;
        }
        Cliente outro = (Cliente) obj;
        return Objects.equals(cpf, outro.cpf);
    }

    // Gera o hash a partir do CPF, coerente com o equals
    @Override
    public int hashCode() {
        return Objects.hash(cpf);
    }

    // Retorna o nome e o CPF do cliente
    @Override
    public String toString() {
        return nome + " (CPF: " + cpf + ")";
    }
}
