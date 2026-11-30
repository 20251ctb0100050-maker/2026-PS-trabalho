public class Leitor {

    private int id;
    private String nome;
    private String matricula;
    private int limiteEmprestimos;
    private int livrosEmMaos;

    public Leitor(String nome, String matricula, int limiteEmprestimos) {
        this.nome = nome;
        this.matricula = matricula;
        this.limiteEmprestimos = limiteEmprestimos;
        this.livrosEmMaos = 0;
    }

    public Leitor(int id, String nome, String matricula, int limiteEmprestimos) {
        this(nome, matricula, limiteEmprestimos);
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getMatricula() {
        return matricula;
    }

    public int getLimiteEmprestimos() {
        return limiteEmprestimos;
    }

    public int getLivrosEmMaos() {
        return livrosEmMaos;
    }

    public boolean podePegarEmprestado() {
        return livrosEmMaos < limiteEmprestimos;
    }

    public void registrarEmprestimo() {
        if (podePegarEmprestado()) {
            livrosEmMaos++;
        }
    }

    public void registrarDevolucao() {
        if (livrosEmMaos > 0) {
            livrosEmMaos--;
        }
    }
}
