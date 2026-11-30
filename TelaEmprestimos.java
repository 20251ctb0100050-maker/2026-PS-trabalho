import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class TelaEmprestimos extends JFrame {

    private final EmprestimoDAO dao = new EmprestimoDAO();
    private final DefaultTableModel modelo;
    private final JTable tabela;

    private final JTextField campoLivroId = new JTextField(6);
    private final JTextField campoMatricula = new JTextField(12);
    private final JLabel status = new JLabel("Pronto.");

    public TelaEmprestimos() {
        setTitle("BiblioTech - Empréstimos (Balcão)");
        setSize(900, 440);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        modelo = new DefaultTableModel(
            new Object[]{"ID", "Livro", "Leitor", "Matrícula", "Retirada", "Prazo", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };

        tabela = new JTable(modelo);
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        JPanel formulario = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton botaoEmprestar = new JButton("Registrar empréstimo");
        JButton botaoDevolver = new JButton("Devolver selecionado");
        JButton botaoAtualizar = new JButton("Atualizar");

        formulario.add(new JLabel("ID do Livro:"));
        formulario.add(campoLivroId);
        formulario.add(new JLabel("Matrícula do Leitor:"));
        formulario.add(campoMatricula);
        formulario.add(botaoEmprestar);
        formulario.add(botaoDevolver);
        formulario.add(botaoAtualizar);

        add(formulario, BorderLayout.NORTH);
        add(status, BorderLayout.SOUTH);

        botaoEmprestar.addActionListener(e -> registrarEmprestimo());
        botaoDevolver.addActionListener(e -> devolverSelecionado());
        botaoAtualizar.addActionListener(e -> carregarEmprestimos());

        carregarEmprestimos();
    }

    private void carregarEmprestimos() {
        try {
            List<Emprestimo> lista = dao.listarTodos();
            modelo.setRowCount(0);

            for (Emprestimo emp : lista) {
                String situacao = emp.isEmAberto()
                        ? "Em aberto"
                        : "Devolvido em " + emp.getDataDevolucao();

                modelo.addRow(new Object[]{
                    emp.getId(),
                    emp.getTituloLivro(),
                    emp.getNomeLeitor(),
                    emp.getMatriculaLeitor(),
                    emp.getDataEmprestimo(),
                    emp.getDataPrevista(),
                    situacao
                });
            }
            status.setText("Total de registros: " + lista.size());
        } catch (PersistenciaException e) {
            status.setText("Erro ao carregar empréstimos: " + e.getMessage());
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void registrarEmprestimo() {
        String textoId = campoLivroId.getText().trim();
        String matricula = campoMatricula.getText().trim();

        if (textoId.isEmpty() || matricula.isEmpty()) {
            status.setText("Preencha o ID do livro e a matrícula do leitor.");
            return;
        }

        int livroId;
        try {
            livroId = Integer.parseInt(textoId);
        } catch (NumberFormatException e) {
            status.setText("O ID do livro deve ser um número inteiro.");
            return;
        }

        try {
            String recusa = dao.registrarEmprestimo(livroId, matricula);
            if (recusa != null) {
                status.setText("Recusado: " + recusa);
                JOptionPane.showMessageDialog(this, recusa, "Empréstimo recusado", JOptionPane.WARNING_MESSAGE);
                return;
            }

            campoLivroId.setText("");
            campoMatricula.setText("");
            carregarEmprestimos();
            status.setText("Empréstimo registrado com sucesso!");
        } catch (PersistenciaException e) {
            status.setText("Erro no banco: " + e.getMessage());
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void devolverSelecionado() {
        int linha = tabela.getSelectedRow();
        if (linha == -1) {
            status.setText("Selecione um empréstimo na tabela para devolver.");
            return;
        }

        int emprestimoId = (int) modelo.getValueAt(linha, 0);
        String situacaoAtual = String.valueOf(modelo.getValueAt(linha, 6));

        if (!"Em aberto".equals(situacaoAtual)) {
            status.setText("Este empréstimo já foi devolvido.");
            return;
        }

        try {
            boolean devolveu = dao.devolverEmprestimo(emprestimoId);
            if (devolveu) {
                carregarEmprestimos();
                status.setText("Devolução registrada com sucesso!");
            } else {
                status.setText("Não foi possível concluir a devolução.");
            }
        } catch (PersistenciaException e) {
            status.setText("Erro ao devolver: " + e.getMessage());
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TelaEmprestimos().setVisible(true));
    }
}
