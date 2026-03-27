package br.com.cinema.view;

import br.com.cinema.dao.SessaoDAO;
import br.com.cinema.model.Sessao;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.util.List;

public class SessaoForm extends JFrame {

    private final SessaoDAO dao = new SessaoDAO();
    private final JTextField txtProgramacao = new JTextField();
    private final JTextField txtDataHora = new JTextField();
    private final JTextField txtVendidos = new JTextField();
    private final DefaultTableModel modelo = new DefaultTableModel(new Object[]{"Programação", "DataHora", "Ingressos Vendidos"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };

    public SessaoForm() {
        setTitle("Cadastro de Sessões");
        setMinimumSize(new Dimension(760, 520));
        setSize(900, 620);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel campos = new JPanel(new GridLayout(3, 2, 8, 8));
        campos.add(new JLabel("ID Programação:")); campos.add(txtProgramacao);
        campos.add(new JLabel("Data/Hora (yyyy-MM-ddTHH:mm:ss):")); campos.add(txtDataHora);
        campos.add(new JLabel("Ingressos vendidos:")); campos.add(txtVendidos);

        JButton btnSalvar = new JButton("Salvar");
        JButton btnBuscar = new JButton("Buscar");
        JButton btnAlterar = new JButton("Alterar");
        JButton btnExcluir = new JButton("Excluir");
        JButton btnLimpar = new JButton("Limpar");
        JButton btnNovo = new JButton("Novo");

        btnSalvar.addActionListener(e -> salvar());
        btnBuscar.addActionListener(e -> buscar());
        btnAlterar.addActionListener(e -> alterar());
        btnExcluir.addActionListener(e -> excluir());
        btnLimpar.addActionListener(e -> limpar());
        btnNovo.addActionListener(e -> limpar());

        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
        acoes.add(btnNovo); acoes.add(btnSalvar); acoes.add(btnBuscar); acoes.add(btnAlterar); acoes.add(btnExcluir); acoes.add(btnLimpar);

        JTable tabela = new JTable(modelo);
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int l = tabela.getSelectedRow();
            if (l < 0) return;
            txtProgramacao.setText(String.valueOf(modelo.getValueAt(l, 0)));
            txtDataHora.setText(String.valueOf(modelo.getValueAt(l, 1)));
            txtVendidos.setText(String.valueOf(modelo.getValueAt(l, 2)));
        });

        setLayout(new BorderLayout());
        JPanel topo = new JPanel(new BorderLayout());
        topo.setBorder(BorderFactory.createTitledBorder("Dados da sessão"));
        topo.add(campos, BorderLayout.CENTER);
        add(topo, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(acoes, BorderLayout.SOUTH);

        carregarTabela();
    }

    private void carregarTabela() {
        modelo.setRowCount(0);
        List<Sessao> list = dao.listarTodas();
        for (Sessao s : list) {
            modelo.addRow(new Object[]{s.getFkIdProgramacao(), s.getDataHora(), s.getIngressosVendidos()});
        }
    }

    private Sessao montar() {
        Integer idProg = BaseCrudForm.intC(txtProgramacao.getText().trim());
        LocalDateTime dataHora = BaseCrudForm.dateTimeC(txtDataHora.getText().trim());
        Integer vendidos = BaseCrudForm.intC(txtVendidos.getText().trim());
        if (idProg == null || dataHora == null || vendidos == null) {
            throw new IllegalArgumentException("Preencha os campos corretamente.");
        }
        Sessao s = new Sessao();
        s.setFkIdProgramacao(idProg);
        s.setDataHora(dataHora);
        s.setIngressosVendidos(vendidos);
        return s;
    }

    private void salvar() {
        try {
            SessaoDAO.ResultadoInsercao r = dao.inserir(montar());
            if (r.ok()) {
                JOptionPane.showMessageDialog(this, "Sessão salva com sucesso.");
                carregarTabela();
            } else {
                JOptionPane.showMessageDialog(this, r.mensagemErro(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void buscar() {
        try {
            Sessao s = dao.buscarPorIdProgramacao(
                    BaseCrudForm.intC(txtProgramacao.getText().trim()),
                    BaseCrudForm.dateTimeC(txtDataHora.getText().trim())
            );
            if (s == null) {
                JOptionPane.showMessageDialog(this, "Sessão não encontrada.");
                return;
            }
            txtVendidos.setText(String.valueOf(s.getIngressosVendidos()));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Informe programação e data/hora válidos.");
        }
    }

    private void alterar() {
        try {
            if (dao.atualizar(montar())) {
                JOptionPane.showMessageDialog(this, "Sessão alterada.");
                carregarTabela();
            } else {
                JOptionPane.showMessageDialog(this, "Nenhum registro alterado.");
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void excluir() {
        try {
            Integer idProg = BaseCrudForm.intC(txtProgramacao.getText().trim());
            LocalDateTime dataHora = BaseCrudForm.dateTimeC(txtDataHora.getText().trim());
            if (idProg == null || dataHora == null) {
                JOptionPane.showMessageDialog(this, "Informe programação e data/hora válidos.");
                return;
            }
            if (dao.excluir(idProg, dataHora)) {
                JOptionPane.showMessageDialog(this, "Sessão excluída.");
                carregarTabela();
                limpar();
            } else {
                JOptionPane.showMessageDialog(this, "Nenhum registro excluído.");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao excluir.");
        }
    }

    private void limpar() {
        txtProgramacao.setText("");
        txtDataHora.setText("");
        txtVendidos.setText("");
    }
}
