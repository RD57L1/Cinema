package br.com.cinema.view;

import br.com.cinema.dao.IngressoCompradoDAO;
import br.com.cinema.model.IngressoComprado;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class IngressoCompradoForm extends JFrame {

    private final IngressoCompradoDAO dao = new IngressoCompradoDAO();
    private final JTextField txtIngresso = new JTextField();
    private final JTextField txtPreco = new JTextField();
    private final JTextField txtQuantidade = new JTextField();
    private final DefaultTableModel modelo = new DefaultTableModel(new Object[]{"Ingresso", "Preço", "Quantidade"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };

    public IngressoCompradoForm() {
        setTitle("Cadastro de Ingresso Comprado");
        setMinimumSize(new Dimension(760, 520));
        setSize(900, 620);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel campos = new JPanel(new GridLayout(3, 2, 8, 8));
        campos.add(new JLabel("ID Ingresso:")); campos.add(txtIngresso);
        campos.add(new JLabel("ID Preço:")); campos.add(txtPreco);
        campos.add(new JLabel("Quantidade:")); campos.add(txtQuantidade);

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
            txtIngresso.setText(String.valueOf(modelo.getValueAt(l, 0)));
            txtPreco.setText(String.valueOf(modelo.getValueAt(l, 1)));
            txtQuantidade.setText(String.valueOf(modelo.getValueAt(l, 2)));
        });

        setLayout(new BorderLayout());
        JPanel topo = new JPanel(new BorderLayout());
        topo.setBorder(BorderFactory.createTitledBorder("Dados"));
        topo.add(campos, BorderLayout.CENTER);
        add(topo, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(acoes, BorderLayout.SOUTH);

        carregarTabela();
    }

    private IngressoComprado montar() {
        Integer idIngresso = BaseCrudForm.intC(txtIngresso.getText().trim());
        Integer idPreco = BaseCrudForm.intC(txtPreco.getText().trim());
        Integer quantidade = BaseCrudForm.intC(txtQuantidade.getText().trim());
        if (idIngresso == null || idPreco == null || quantidade == null) {
            throw new IllegalArgumentException("Preencha IDs e quantidade corretamente.");
        }
        IngressoComprado ic = new IngressoComprado();
        ic.setFkIngressoID(idIngresso);
        ic.setFkPrecoIngressoID(idPreco);
        ic.setQuantidade(quantidade);
        return ic;
    }

    private void carregarTabela() {
        modelo.setRowCount(0);
        List<IngressoComprado> list = dao.listarTodos();
        for (IngressoComprado ic : list) {
            modelo.addRow(new Object[]{ic.getFkIngressoID(), ic.getFkPrecoIngressoID(), ic.getQuantidade()});
        }
    }

    private void salvar() {
        try {
            IngressoCompradoDAO.ResultadoInsercao r = dao.inserir(montar());
            if (r.ok()) {
                JOptionPane.showMessageDialog(this, "Registro salvo.");
                carregarTabela();
            } else {
                JOptionPane.showMessageDialog(this, r.mensagemErro(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void buscar() {
        Integer idIngresso = BaseCrudForm.intC(txtIngresso.getText().trim());
        Integer idPreco = BaseCrudForm.intC(txtPreco.getText().trim());
        if (idIngresso == null || idPreco == null) {
            JOptionPane.showMessageDialog(this, "Informe IDs válidos.");
            return;
        }
        IngressoComprado ic = dao.buscarPorIngressoEPreco(idIngresso, idPreco);
        if (ic == null) {
            JOptionPane.showMessageDialog(this, "Registro não encontrado.");
            return;
        }
        txtQuantidade.setText(String.valueOf(ic.getQuantidade()));
    }

    private void alterar() {
        try {
            if (dao.atualizar(montar())) {
                JOptionPane.showMessageDialog(this, "Registro alterado.");
                carregarTabela();
            } else {
                JOptionPane.showMessageDialog(this, "Nenhum registro alterado.");
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void excluir() {
        Integer idIngresso = BaseCrudForm.intC(txtIngresso.getText().trim());
        Integer idPreco = BaseCrudForm.intC(txtPreco.getText().trim());
        if (idIngresso == null || idPreco == null) {
            JOptionPane.showMessageDialog(this, "Informe IDs válidos.");
            return;
        }
        if (dao.excluir(idIngresso, idPreco)) {
            JOptionPane.showMessageDialog(this, "Registro excluído.");
            carregarTabela();
            limpar();
        } else {
            JOptionPane.showMessageDialog(this, "Nenhum registro excluído.");
        }
    }

    private void limpar() {
        txtIngresso.setText("");
        txtPreco.setText("");
        txtQuantidade.setText("");
    }
}
