import java.time.LocalDate;

public class Emprestimo {

    private int id;
    private int livroId;
    private int leitorId;
    private String tituloLivro;
    private String nomeLeitor;
    private String matriculaLeitor;
    private LocalDate dataEmprestimo;
    private LocalDate dataPrevista;
    private LocalDate dataDevolucao;

    public Emprestimo(int id, int livroId, int leitorId, String tituloLivro,
                      String nomeLeitor, String matriculaLeitor,
                      LocalDate dataEmprestimo, LocalDate dataPrevista, LocalDate dataDevolucao) {
        this.id = id;
        this.livroId = livroId;
        this.leitorId = leitorId;
        this.tituloLivro = tituloLivro;
        this.nomeLeitor = nomeLeitor;
        this.matriculaLeitor = matriculaLeitor;
        this.dataEmprestimo = dataEmprestimo;
        this.dataPrevista = dataPrevista;
        this.dataDevolucao = dataDevolucao;
    }

    public int getId() {
        return id;
    }

    public int getLivroId() {
        return livroId;
    }

    public int getLeitorId() {
        return leitorId;
    }

    public String getTituloLivro() {
        return tituloLivro;
    }

    public String getNomeLeitor() {
        return nomeLeitor;
    }

    public String getMatriculaLeitor() {
        return matriculaLeitor;
    }

    public LocalDate getDataEmprestimo() {
        return dataEmprestimo;
    }

    public LocalDate getDataPrevista() {
        return dataPrevista;
    }

    public LocalDate getDataDevolucao() {
        return dataDevolucao;
    }

    public boolean isEmAberto() {
        return dataDevolucao == null;
    }
}
