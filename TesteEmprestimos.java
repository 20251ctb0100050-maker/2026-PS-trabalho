import java.util.List;

public class TesteEmprestimos {

    public static void main(String[] args) {
        LivroDAO livroDAO = new LivroDAO();
        LeitorDAO leitorDAO = new LeitorDAO();
        EmprestimoDAO empDAO = new EmprestimoDAO();

        // Garante dados base para o teste automatizado
        livroDAO.adicionarLivro("Dom Casmurro (Teste 49)", "Machado de Assis", 1899);
        livroDAO.adicionarLivro("Memórias Póstumas (Teste 49)", "Machado de Assis", 1881);
        leitorDAO.adicionarLeitor("Leitor Teste 49", "MAT-T49", 1);
        leitorDAO.adicionarLeitor("Leitor Dois 49", "MAT-T49-B", 2);

        List<Livro> livros = livroDAO.listarLivros();
        int idLivro1 = livros.get(0).getId();
        int idLivro2 = livros.get(1).getId();

        // 1. Regra 1: livro inexistente
        String erroLivro = empDAO.registrarEmprestimo(999999, "MAT-T49");
        if (erroLivro == null) throw new AssertionError("Deveria recusar livro inexistente");
        System.out.println("OK Regra 1 (livro inexistente): " + erroLivro);

        // 2. Regra 2: leitor inexistente
        String erroLeitor = empDAO.registrarEmprestimo(idLivro1, "MAT-INEXISTENTE");
        if (erroLeitor == null) throw new AssertionError("Deveria recusar leitor inexistente");
        System.out.println("OK Regra 2 (leitor inexistente): " + erroLeitor);

        // 3. Empréstimo válido
        String ok = empDAO.registrarEmprestimo(idLivro1, "MAT-T49");
        if (ok != null) throw new AssertionError("Empréstimo válido falhou: " + ok);
        System.out.println("OK Empréstimo registrado com sucesso!");

        // 4. Regra 3: livro já emprestado
        String erroIndisponivel = empDAO.registrarEmprestimo(idLivro1, "MAT-T49-B");
        if (erroIndisponivel == null) throw new AssertionError("Deveria recusar livro já emprestado");
        System.out.println("OK Regra 3 (livro emprestado): " + erroIndisponivel);

        // 5. Regra 4: limite do leitor atingido (limite = 1)
        String erroLimite = empDAO.registrarEmprestimo(idLivro2, "MAT-T49");
        if (erroLimite == null) throw new AssertionError("Deveria recusar por limite atingido");
        System.out.println("OK Regra 4 (limite atingido): " + erroLimite);

        // 6. Devolução
        Emprestimo aberto = empDAO.listarEmAberto().get(0);
        boolean devolveu = empDAO.devolverEmprestimo(aberto.getId());
        if (!devolveu) throw new AssertionError("Falha ao devolver empréstimo");
        if (empDAO.estaEmprestado(idLivro1)) throw new AssertionError("Livro deveria estar disponível após devolução");
        System.out.println("OK Devolução registrada! Livro liberado novamente.");

        // Limpa os registros de teste para deixar o banco limpo
        try (java.sql.Connection c = Conexao.conectar();
             java.sql.Statement st = c.createStatement()) {
            st.executeUpdate("DELETE FROM emprestimos WHERE livro_id IN (" + idLivro1 + "," + idLivro2 + ")");
            st.executeUpdate("DELETE FROM livros WHERE id IN (" + idLivro1 + "," + idLivro2 + ")");
            st.executeUpdate("DELETE FROM leitores WHERE matricula IN ('MAT-T49', 'MAT-T49-B')");
        } catch (Exception e) {
            e.printStackTrace();
        }

        System.out.println("\n🎉 TODOS OS TESTES DA AULA 49 PASSARAM!");
    }
}
