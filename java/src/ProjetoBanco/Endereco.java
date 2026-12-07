package ProjetoBanco;

public class Endereco {

    private int numero;
    private String rua;
    private String bairro;
    private String cidade;
    private String estado;

    // Cria o endereço já com todos os campos preenchidos
    public Endereco(int numero, String rua, String bairro, String cidade, String estado) {
        this.numero = numero;
        this.rua = rua;
        this.bairro = bairro;
        this.cidade = cidade;
        this.estado = estado;
    }

    // Cria um endereço vazio para que os campos sejam preenchidos depois
    // pelos setters
    public Endereco() {
    }

    // Retorna o número do imóvel
    public int getNumero() {
        return numero;
    }

    // Altera o número do imóvel
    public void setNumero(int numero) {
        this.numero = numero;
    }

    // Retorna o nome da rua
    public String getRua() {
        return rua;
    }

    // Altera o nome da rua
    public void setRua(String rua) {
        this.rua = rua;
    }

    // Retorna o bairro
    public String getBairro() {
        return bairro;
    }

    // Altera o bairro
    public void setBairro(String bairro) {
        this.bairro = bairro;
    }

    // Retorna a cidade
    public String getCidade() {
        return cidade;
    }

    // Altera a cidade
    public void setCidade(String cidade) {
        this.cidade = cidade;
    }

    // Retorna o estado (UF)
    public String getEstado() {
        return estado;
    }

    // Altera o estado (UF)
    public void setEstado(String estado) {
        this.estado = estado;
    }

    // Retorna o endereço completo formatado em uma única linha
    @Override
    public String toString() {
        return rua + ", " + numero + " - " + bairro + ", " + cidade + "/" + estado;
    }
}
