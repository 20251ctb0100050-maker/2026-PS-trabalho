import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LeitorDAO {

    public boolean adicionarLeitor(String nome, String matricula, int limiteEmprestimos) {
        if (buscarLeitorPorMatricula(matricula) != null) {
            return false;
        }

        String sql = "INSERT INTO leitores (nome, matricula, limite_emprestimos) VALUES (?, ?, ?)";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setString(1, nome);
            comando.setString(2, matricula);
            comando.setInt(3, limiteEmprestimos);
            comando.executeUpdate();
            return true;

        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível salvar o leitor.", e);
        }
    }

    public Leitor buscarLeitorPorMatricula(String matricula) {
        String sql = "SELECT id, nome, matricula, limite_emprestimos FROM leitores WHERE matricula = ?";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setString(1, matricula);

            try (ResultSet rs = comando.executeQuery()) {
                if (rs.next()) {
                    return montar(rs);
                }
                return null;
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar leitor por matrícula.", e);
        }
    }

    public List<Leitor> listarLeitores() {
        String sql = "SELECT id, nome, matricula, limite_emprestimos FROM leitores ORDER BY nome";
        List<Leitor> leitores = new ArrayList<>();

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet rs = comando.executeQuery()) {

            while (rs.next()) {
                leitores.add(montar(rs));
            }
            return leitores;

        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar leitores.", e);
        }
    }

    public boolean excluirLeitor(int id) {
        String sql = "DELETE FROM leitores WHERE id = ?";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setInt(1, id);
            return comando.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao excluir leitor.", e);
        }
    }

    private Leitor montar(ResultSet rs) throws SQLException {
        return new Leitor(
            rs.getInt("id"),
            rs.getString("nome"),
            rs.getString("matricula"),
            rs.getInt("limite_emprestimos")
        );
    }
}
