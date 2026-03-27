package br.com.cinema.view;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;

abstract class BaseCrudForm<T> extends JFrame {

    protected record InsercaoResultado(boolean ok, Integer idGerado, String erro) {
    }

    private final JLabel lblId = new JLabel("—");
    private JTable tabela;
    private DefaultTableModel modelo;
    private boolean atualizandoTabela;
    private boolean inicializado;
    private final String[] colunas;

    protected BaseCrudForm(String titulo, String[] colunas) {
        setTitle(titulo);
        setMinimumSize(new Dimension(720, 520));
        setSize(900, 620);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        this.colunas = colunas;
    }

    protected final void initForm() {
        if (inicializado) {
            return;
        }
        inicializado = true;
        construirInterface();
        carregarTabela();
    }

    private void construirInterface() {
        modelo = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabela = new JTable(modelo);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setFillsViewportHeight(true);
        tabela.setRowHeight(Math.max(tabela.getRowHeight(), 22));
        tabela.getSelectionModel().addListSelectionListener(this::aoSelecionarLinha);
        lblId.setToolTipText("ID gerado pelo banco de dados.");

        JButton btnNovo = new JButton("Novo");
        JButton btnSalvar = new JButton("Salvar");
        JButton btnBuscar = new JButton("Buscar");
        JButton btnAlterar = new JButton("Alterar");
        JButton btnExcluir = new JButton("Excluir");
        JButton btnLimpar = new JButton("Limpar");

        btnNovo.addActionListener(e -> limparCampos());
        btnSalvar.addActionListener(e -> salvar());
        btnBuscar.addActionListener(e -> buscar());
        btnAlterar.addActionListener(e -> alterar());
        btnExcluir.addActionListener(e -> excluir());
        btnLimpar.addActionListener(e -> limparCampos());

        JPanel painelAcoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        painelAcoes.add(btnNovo);
        painelAcoes.add(btnSalvar);
        painelAcoes.add(btnBuscar);
        painelAcoes.add(btnAlterar);
        painelAcoes.add(btnExcluir);
        painelAcoes.add(btnLimpar);

        JPanel painelTopo = new JPanel(new BorderLayout());
        painelTopo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder(), "Dados do cadastro"),
                BorderFactory.createEmptyBorder(4, 8, 8, 8)));
        painelTopo.add(envolverCampos(criarPainelCampos()), BorderLayout.CENTER);

        JPanel painelId = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        painelId.add(new JLabel("ID:"));
        painelId.add(lblId);
        painelTopo.add(painelId, BorderLayout.NORTH);

        JScrollPane scrollTabela = new JScrollPane(tabela);
        scrollTabela.setBorder(BorderFactory.createTitledBorder("Registros"));

        setLayout(new BorderLayout());
        add(painelTopo, BorderLayout.NORTH);
        add(scrollTabela, BorderLayout.CENTER);
        add(painelAcoes, BorderLayout.SOUTH);

        registrarAtalhos(btnNovo, btnSalvar, btnBuscar, btnAlterar, btnExcluir, btnLimpar);
    }

    private JComponent envolverCampos(JPanel original) {
        original.setBorder(BorderFactory.createEmptyBorder(6, 4, 6, 4));
        return original;
    }

    protected abstract JPanel criarPainelCampos();

    protected abstract T montarEntidade(Integer id) throws IllegalArgumentException;

    protected abstract void preencherCamposDaEntidade(T entidade);

    protected abstract Object[] toRow(T entidade);

    protected abstract Integer getId(T entidade);

    protected abstract InsercaoResultado inserir(T entidade);

    protected abstract boolean atualizar(T entidade);

    protected abstract boolean excluir(Integer id);

    protected abstract T buscarPorId(Integer id);

    protected abstract List<T> listarTodos();

    protected void carregarTabela() {
        atualizandoTabela = true;
        try {
            modelo.setRowCount(0);
            for (T e : listarTodos()) {
                modelo.addRow(toRow(e));
            }
        } finally {
            atualizandoTabela = false;
        }
    }

    protected Integer idSelecionado() {
        String txt = lblId.getText().trim();
        if (txt.isEmpty() || "—".equals(txt)) {
            return null;
        }
        return Integer.parseInt(txt);
    }

    protected void setIdSelecionado(Integer id) {
        lblId.setText(id == null ? "—" : String.valueOf(id));
    }

    protected void limparCampos() {
        tabela.clearSelection();
        setIdSelecionado(null);
        limparCamposEspecificos();
    }

    protected abstract void limparCamposEspecificos();

    private void aoSelecionarLinha(ListSelectionEvent e) {
        if (e.getValueIsAdjusting() || atualizandoTabela) {
            return;
        }
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            return;
        }
        Integer id = intC(valorTabela(linha, 0));
        if (id == null) {
            return;
        }
        T entidade = buscarPorId(id);
        if (entidade != null) {
            setIdSelecionado(getId(entidade));
            preencherCamposDaEntidade(entidade);
        }
    }

    private void salvar() {
        try {
            T entidade = montarEntidade(null);
            InsercaoResultado res = inserir(entidade);
            if (res.ok()) {
                JOptionPane.showMessageDialog(this, "Salvo com sucesso. ID: " + res.idGerado());
                carregarTabela();
                limparCampos();
            } else {
                JOptionPane.showMessageDialog(this, res.erro(), "Erro ao salvar", JOptionPane.ERROR_MESSAGE);
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Dados inválidos", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void buscar() {
        String entrada = JOptionPane.showInputDialog(this, "Informe o ID:");
        if (entrada == null || entrada.trim().isEmpty()) {
            return;
        }
        Integer id = intC(entrada.trim());
        if (id == null) {
            JOptionPane.showMessageDialog(this, "ID inválido.");
            return;
        }
        T entidade = buscarPorId(id);
        if (entidade == null) {
            JOptionPane.showMessageDialog(this, "Registro não encontrado.");
            return;
        }
        setIdSelecionado(getId(entidade));
        preencherCamposDaEntidade(entidade);
    }

    private void alterar() {
        try {
            Integer id = idSelecionado();
            if (id == null) {
                JOptionPane.showMessageDialog(this, "Selecione um registro ou use Buscar.");
                return;
            }
            T entidade = montarEntidade(id);
            if (atualizar(entidade)) {
                JOptionPane.showMessageDialog(this, "Alterado com sucesso.");
                carregarTabela();
            } else {
                JOptionPane.showMessageDialog(this, "Nenhum registro foi alterado.");
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Dados inválidos", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void excluir() {
        Integer id = idSelecionado();
        if (id == null) {
            JOptionPane.showMessageDialog(this, "Selecione um registro ou use Buscar.");
            return;
        }
        int confirma = JOptionPane.showConfirmDialog(this, "Confirmar exclusão do ID " + id + "?", "Excluir", JOptionPane.YES_NO_OPTION);
        if (confirma != JOptionPane.YES_OPTION) {
            return;
        }
        if (excluir(id)) {
            JOptionPane.showMessageDialog(this, "Excluído com sucesso.");
            carregarTabela();
            limparCampos();
        } else {
            JOptionPane.showMessageDialog(this, "Nenhum registro foi excluído.");
        }
    }

    protected static String s(Object o) {
        return o == null ? "" : o.toString();
    }

    protected static Integer intC(String valor) {
        try {
            return Integer.parseInt(valor);
        } catch (Exception e) {
            return null;
        }
    }

    protected static Integer intC(Object valor) {
        return valor == null ? null : intC(valor.toString());
    }

    protected static Double doubleC(String valor) {
        try {
            return Double.parseDouble(valor.replace(",", "."));
        } catch (Exception e) {
            return null;
        }
    }

    protected static Boolean boolC(String valor) {
        String v = valor == null ? "" : valor.trim().toLowerCase();
        if ("true".equals(v) || "sim".equals(v) || "1".equals(v)) return true;
        if ("false".equals(v) || "nao".equals(v) || "não".equals(v) || "0".equals(v)) return false;
        return null;
    }

    protected static LocalDate dateC(String valor) {
        try {
            return LocalDate.parse(valor.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    protected static LocalDateTime dateTimeC(String valor) {
        try {
            return LocalDateTime.parse(valor.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private Object valorTabela(int linha, int coluna) {
        return modelo.getValueAt(linha, coluna);
    }

    private void registrarAtalhos(
            JButton btnNovo,
            JButton btnSalvar,
            JButton btnBuscar,
            JButton btnAlterar,
            JButton btnExcluir,
            JButton btnLimpar
    ) {
        JRootPane root = getRootPane();
        InputMap im = root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = root.getActionMap();

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_N, KeyEvent.CTRL_DOWN_MASK), "novo");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_S, KeyEvent.CTRL_DOWN_MASK), "salvar");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_F, KeyEvent.CTRL_DOWN_MASK), "buscar");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_E, KeyEvent.CTRL_DOWN_MASK), "alterar");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), "excluir");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_L, KeyEvent.CTRL_DOWN_MASK), "limpar");

        am.put("novo", clickAction(btnNovo));
        am.put("salvar", clickAction(btnSalvar));
        am.put("buscar", clickAction(btnBuscar));
        am.put("alterar", clickAction(btnAlterar));
        am.put("excluir", clickAction(btnExcluir));
        am.put("limpar", clickAction(btnLimpar));
    }

    private static Action clickAction(AbstractButton button) {
        return new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                button.doClick();
            }
        };
    }
}
