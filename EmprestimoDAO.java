import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EmprestimoDAO {

    private final LivroDAO livroDAO = new LivroDAO();
    private final LeitorDAO leitorDAO = new LeitorDAO();

    /**
     * Registra um empréstimo aplicando as 4 regras de negócio.
     * Retorna null quando o empréstimo é gravado com sucesso,
     * ou uma mensagem explicando o motivo da recusa.
     */
    public String registrarEmprestimo(int livroId, String matriculaLeitor) {
        // Regra 1: o livro existe?
        Livro livro = livroDAO.buscarLivroPorId(livroId);
        if (livro == null) {
            return "Livro não encontrado (ID " + livroId + ").";
        }

        // Regra 2: o leitor existe?
        Leitor leitor = leitorDAO.buscarLeitorPorMatricula(matriculaLeitor);
        if (leitor == null) {
            return "Leitor não encontrado (matrícula " + matriculaLeitor + ").";
        }

        // Regra 3: o livro está disponível (nenhum empréstimo em aberto)?
        if (estaEmprestado(livroId)) {
            return "O livro \"" + livro.getTitulo() + "\" já está emprestado.";
        }

        // Regra 4: o leitor está abaixo do limite de empréstimos?
        int ativos = contarEmprestimosEmAbertoDoLeitor(leitor.getId());
        if (ativos >= leitor.getLimiteEmprestimos()) {
            return "O leitor " + leitor.getNome() + " já atingiu o limite de "
                    + leitor.getLimiteEmprestimos() + " empréstimo(s).";
        }

        LocalDate hoje = LocalDate.now();
        LocalDate prazo = hoje.plusDays(7);

        String sql = "INSERT INTO emprestimos (livro_id, leitor_id, data_emprestimo, data_prevista, data_devolucao) "
                   + "VALUES (?, ?, ?, ?, NULL)";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setInt(1, livro.getId());
            comando.setInt(2, leitor.getId());
            comando.setDate(3, Date.valueOf(hoje));
            comando.setDate(4, Date.valueOf(prazo));
            comando.executeUpdate();
            return null;

        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível registrar o empréstimo.", e);
        }
    }

    public boolean estaEmprestado(int livroId) {
        String sql = "SELECT COUNT(*) FROM emprestimos WHERE livro_id = ? AND data_devolucao IS NULL";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setInt(1, livroId);
            try (ResultSet rs = comando.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao verificar disponibilidade do livro.", e);
        }
    }

    public int contarEmprestimosEmAbertoDoLeitor(int leitorId) {
        String sql = "SELECT COUNT(*) FROM emprestimos WHERE leitor_id = ? AND data_devolucao IS NULL";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setInt(1, leitorId);
            try (ResultSet rs = comando.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao contar empréstimos do leitor.", e);
        }
    }

    /**
     * Registra a devolução de um empréstimo em aberto.
     * Retorna true se devolveu, ou false se o empréstimo não existir ou já estiver devolvido.
     */
    public boolean devolverEmprestimo(int emprestimoId) {
        String sql = "UPDATE emprestimos SET data_devolucao = ? WHERE id = ? AND data_devolucao IS NULL";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setDate(1, Date.valueOf(LocalDate.now()));
            comando.setInt(2, emprestimoId);
            return comando.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível registrar a devolução.", e);
        }
    }

    public List<Emprestimo> listarEmAberto() {
        String sql = "SELECT e.id, e.livro_id, e.leitor_id, l.titulo, le.nome, le.matricula, "
                   + "e.data_emprestimo, e.data_prevista, e.data_devolucao "
                   + "FROM emprestimos e "
                   + "JOIN livros l ON l.id = e.livro_id "
                   + "JOIN leitores le ON le.id = e.leitor_id "
                   + "WHERE e.data_devolucao IS NULL "
                   + "ORDER BY e.id DESC";

        return executarConsulta(sql);
    }

    public List<Emprestimo> listarTodos() {
        String sql = "SELECT e.id, e.livro_id, e.leitor_id, l.titulo, le.nome, le.matricula, "
                   + "e.data_emprestimo, e.data_prevista, e.data_devolucao "
                   + "FROM emprestimos e "
                   + "JOIN livros l ON l.id = e.livro_id "
                   + "JOIN leitores le ON le.id = e.leitor_id "
                   + "ORDER BY e.id DESC";

        return executarConsulta(sql);
    }

    private List<Emprestimo> executarConsulta(String sql) {
        List<Emprestimo> lista = new ArrayList<>();

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet rs = comando.executeQuery()) {

            while (rs.next()) {
                Date dev = rs.getDate("data_devolucao");
                lista.add(new Emprestimo(
                        rs.getInt("id"),
                        rs.getInt("livro_id"),
                        rs.getInt("leitor_id"),
                        rs.getString("titulo"),
                        rs.getString("nome"),
                        rs.getString("matricula"),
                        rs.getDate("data_emprestimo").toLocalDate(),
                        rs.getDate("data_prevista").toLocalDate(),
                        dev != null ? dev.toLocalDate() : null
                ));
            }
            return lista;

        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar empréstimos.", e);
        }
    }
}
