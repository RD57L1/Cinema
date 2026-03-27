package br.com.cinema.view;

import br.com.cinema.dao.FilmeDAO;
import br.com.cinema.model.Filme;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Janela principal (formulário) do cadastro de filmes — camada de <b>visão</b> (MVC).
 * <p>
 * <b>Tecnologias:</b>
 * <ul>
 *   <li><b>Swing</b> — {@link JFrame}, {@link JPanel}, {@link JButton}, {@link JTextField}, {@link JTable}, etc.;</li>
 *   <li><b>AWT</b> — {@link BorderLayout}, {@link GridBagLayout}, {@link FlowLayout} para posicionar componentes;</li>
 *   <li><b>Eventos</b> — {@link java.awt.event.ActionListener} (lambdas), {@link javax.swing.event.ListSelectionListener};</li>
 *   <li><b>Diálogos</b> — {@link JOptionPane} para mensagens e entrada rápida de dados;</li>
 *   <li><b>Integração</b> — chama apenas {@link FilmeDAO} (sem SQL aqui); modelo de tabela {@link DefaultTableModel}.</li>
 * </ul>
 */
public class FilmeForm extends JFrame {

    // --- Componentes do formulário (entrada de dados) ---

    /** Exibe o idFilme (somente leitura); o valor vem do banco após salvar ou ao selecionar/buscar. */
    private JLabel lblIdExibicao;
    private JTextField txtTitulo;
    private JTextField txtSiteOficial;
    private JTextArea txtSinopse;

    // --- Botões de ação (cada um dispara um método que conversa com o DAO) ---

    private JButton btnNovo;
    private JButton btnSalvar;
    private JButton btnBuscar;
    private JButton btnAlterar;
    private JButton btnExcluir;
    private JButton btnLimpar;

    // --- Tabela (listagem somente leitura dos filmes vindos do banco) ---

    private JTable tabelaFilmes;
    private DefaultTableModel modeloTabela;

    /** Instância do DAO — encapsula todo acesso JDBC ao MySQL. */
    private final FilmeDAO filmeDAO = new FilmeDAO();

    /**
     * Flag interna: quando {@code true}, ignora eventos da tabela (evita preencher campos no meio de {@link #carregarTabela()}).
     */
    private boolean atualizandoTabela;

    /**
     * Construtor: define título, tamanho, monta a interface e carrega dados iniciais.
     */
    public FilmeForm() {
        setTitle("Cadastro de Filmes");
        setMinimumSize(new Dimension(720, 520));
        setSize(880, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
        carregarTabela();
    }

    /**
     * Monta todos os componentes: painel de dados (GridBag), botões (Flow), tabela (BorderLayout global).
     * <p>
     * <b>Layout geral:</b> {@link BorderLayout} — NORTH = formulário, CENTER = grade, SOUTH = barra de botões.
     */
    private void initComponents() {
        // Bloco: rótulo do ID (somente exibição) e campos de texto do filme.
        lblIdExibicao = new JLabel("—");
        lblIdExibicao.setToolTipText("Número gerado automaticamente pelo banco (AUTO_INCREMENT) ao salvar um novo filme.");
        txtTitulo = new JTextField();
        txtSiteOficial = new JTextField();
        txtSinopse = new JTextArea(5, 40);
        txtSinopse.setLineWrap(true);
        txtSinopse.setWrapStyleWord(true);

        JLabel lblId = new JLabel("ID (automático):");

        // Bloco: GridBagLayout — grade flexível (linhas/colunas) para alinhar rótulos e campos.
        JPanel painelCampos = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        painelCampos.add(lblId, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        painelCampos.add(lblIdExibicao, gbc);

        gbc.gridy = 1;
        gbc.gridx = 0;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        painelCampos.add(new JLabel("Título:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        painelCampos.add(txtTitulo, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        painelCampos.add(new JLabel("Site oficial:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        painelCampos.add(txtSiteOficial, gbc);

        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.weightx = 1;
        gbc.weighty = 1;
        gbc.fill = GridBagConstraints.BOTH;
        painelCampos.add(new JLabel("Sinopse:"), gbc);

        gbc.gridy = 4;
        painelCampos.add(new JScrollPane(txtSinopse), gbc);

        // Bloco: painel com borda e título "Dados do filme" (TitledBorder).
        JPanel painelDados = new JPanel(new BorderLayout());
        painelDados.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createEtchedBorder(),
                        "Dados do filme",
                        TitledBorder.LEFT,
                        TitledBorder.TOP),
                BorderFactory.createEmptyBorder(4, 8, 8, 8)));
        painelDados.add(painelCampos, BorderLayout.CENTER);

        // Bloco: botões em linha horizontal centralizada (FlowLayout).
        btnNovo = new JButton("Novo");
        btnSalvar = new JButton("Salvar");
        btnBuscar = new JButton("Buscar");
        btnAlterar = new JButton("Alterar");
        btnExcluir = new JButton("Excluir");
        btnLimpar = new JButton("Limpar");

        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        painelBotoes.add(btnNovo);
        painelBotoes.add(btnSalvar);
        painelBotoes.add(btnBuscar);
        painelBotoes.add(btnAlterar);
        painelBotoes.add(btnExcluir);
        painelBotoes.add(btnLimpar);

        // Bloco: modelo de tabela (colunas fixas) + JTable não editável para evitar edição direta no grid.
        modeloTabela = new DefaultTableModel(
                new Object[]{"ID", "Título", "Site Oficial", "Sinopse"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelaFilmes = new JTable(modeloTabela);
        tabelaFilmes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelaFilmes.setFillsViewportHeight(true);
        tabelaFilmes.setRowHeight(Math.max(tabelaFilmes.getRowHeight(), 22));

        JScrollPane scrollTabela = new JScrollPane(tabelaFilmes);
        scrollTabela.setBorder(BorderFactory.createTitledBorder("Filmes cadastrados"));

        // Bloco: composição final da janela — regiões NORTH / CENTER / SOUTH do BorderLayout.
        setLayout(new BorderLayout(0, 0));
        add(painelDados, BorderLayout.NORTH);
        add(scrollTabela, BorderLayout.CENTER);
        add(painelBotoes, BorderLayout.SOUTH);

        // Bloco: registro de listeners — cada clique chama um método; seleção na tabela chama preenchimento dos campos.
        btnNovo.addActionListener(e -> novo());
        btnSalvar.addActionListener(e -> salvar());
        btnBuscar.addActionListener(e -> buscar());
        btnAlterar.addActionListener(e -> alterar());
        btnExcluir.addActionListener(e -> excluir());
        btnLimpar.addActionListener(e -> limparCampos());

        tabelaFilmes.getSelectionModel().addListSelectionListener(this::aoSelecionarLinhaNaTabela);
    }

    /**
     * Chamado quando o usuário muda a linha selecionada na tabela.
     * <p>
     * <b>Tecnologia:</b> {@link ListSelectionEvent#getValueIsAdjusting()} evita disparar duas vezes durante a animação da seleção.
     */
    private void aoSelecionarLinhaNaTabela(ListSelectionEvent e) {
        if (e.getValueIsAdjusting()) {
            return;
        }
        if (atualizandoTabela) {
            return;
        }
        preencherCamposDaTabela();
    }

    /** Limpa o formulário para um novo cadastro (equivalente a "Novo"). */
    private void novo() {
        limparCampos();
    }

    /**
     * Monta um {@link Filme} a partir dos campos e chama {@link FilmeDAO#inserir(Filme)} (INSERT no banco).
     */
    private void salvar() {
        Filme filme = new Filme();
        filme.setTitulo(txtTitulo.getText().trim());
        filme.setSiteOficial(txtSiteOficial.getText().trim());
        filme.setSinopse(txtSinopse.getText().trim());

        FilmeDAO.ResultadoInsercao res = filmeDAO.inserir(filme);
        if (res.ok()) {
            JOptionPane.showMessageDialog(this, "Filme salvo com sucesso. ID gerado: " + res.idGerado() + ".");
            carregarTabela();
            limparCampos();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Não foi possível salvar.\n\n" + (res.mensagemErro() != null ? res.mensagemErro()
                            : "Erro desconhecido."),
                    "Erro ao salvar",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Pede o ID em um diálogo e, se existir, carrega o filme com {@link FilmeDAO#buscarPorId(int)} (SELECT por PK).
     */
    private void buscar() {
        try {
            String entrada = JOptionPane.showInputDialog(this, "Informe o ID do filme:", "Buscar", JOptionPane.QUESTION_MESSAGE);
            if (entrada == null) {
                return;
            }
            entrada = entrada.trim();
            if (entrada.isEmpty()) {
                return;
            }
            int id = Integer.parseInt(entrada);
            Filme filme = filmeDAO.buscarPorId(id);

            if (filme != null) {
                lblIdExibicao.setText(String.valueOf(filme.getIdFilme()));
                txtTitulo.setText(nuloParaVazio(filme.getTitulo()));
                txtSiteOficial.setText(nuloParaVazio(filme.getSiteOficial()));
                txtSinopse.setText(nuloParaVazio(filme.getSinopse()));
            } else {
                JOptionPane.showMessageDialog(this, "Filme não encontrado.");
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ID inválido.");
        }
    }

    /**
     * Atualiza o registro existente — {@link FilmeDAO#atualizar(Filme)} (UPDATE SQL).
     */
    private void alterar() {
        try {
            Integer id = obterIdParaOperacao("alterar");
            if (id == null) {
                return;
            }
            Filme filme = new Filme();
            filme.setIdFilme(id);
            filme.setTitulo(txtTitulo.getText().trim());
            filme.setSiteOficial(txtSiteOficial.getText().trim());
            filme.setSinopse(txtSinopse.getText().trim());

            if (filmeDAO.atualizar(filme)) {
                JOptionPane.showMessageDialog(this, "Filme alterado com sucesso!");
                carregarTabela();
                limparCampos();
            } else {
                JOptionPane.showMessageDialog(this, "Nenhum filme foi atualizado. Verifique o ID.");
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ID inválido.");
        }
    }

    /**
     * Confirma e remove o registro — {@link FilmeDAO#excluir(int)} (DELETE SQL).
     */
    private void excluir() {
        try {
            Integer id = obterIdParaOperacao("excluir");
            if (id == null) {
                return;
            }
            int confirma = JOptionPane.showConfirmDialog(this,
                    "Confirma a exclusão do filme ID " + id + "?",
                    "Confirmar exclusão",
                    JOptionPane.YES_NO_OPTION);
            if (confirma != JOptionPane.YES_OPTION) {
                return;
            }

            if (filmeDAO.excluir(id)) {
                JOptionPane.showMessageDialog(this, "Filme excluído com sucesso!");
                carregarTabela();
                limparCampos();
            } else {
                JOptionPane.showMessageDialog(this, "Nenhum filme foi excluído. Verifique o ID.");
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ID inválido.");
        }
    }

    /**
     * Recarrega a tabela a partir do banco — {@link FilmeDAO#listarTodos()}.
     * <p>
     * Usa {@code atualizandoTabela} para não disparar o listener de seleção no meio do reset das linhas.
     */
    private void carregarTabela() {
        atualizandoTabela = true;
        try {
            modeloTabela.setRowCount(0);

            List<Filme> filmes = filmeDAO.listarTodos();
            for (Filme filme : filmes) {
                modeloTabela.addRow(new Object[]{
                        filme.getIdFilme(),
                        nuloParaVazio(filme.getTitulo()),
                        nuloParaVazio(filme.getSiteOficial()),
                        nuloParaVazio(filme.getSinopse())
                });
            }
        } finally {
            atualizandoTabela = false;
        }
    }

    /** Copia a linha selecionada da JTable para os campos do formulário. */
    private void preencherCamposDaTabela() {
        int linha = tabelaFilmes.getSelectedRow();
        if (linha < 0) {
            return;
        }
        lblIdExibicao.setText(String.valueOf(modeloTabela.getValueAt(linha, 0)));
        txtTitulo.setText(valorCelula(linha, 1));
        txtSiteOficial.setText(valorCelula(linha, 2));
        txtSinopse.setText(valorCelula(linha, 3));
    }

    /** Lê o valor da célula como texto, tratando {@code null}. */
    private static String valorCelula(int linha, int coluna, DefaultTableModel modelo) {
        Object v = modelo.getValueAt(linha, coluna);
        return v == null ? "" : v.toString();
    }

    private String valorCelula(int linha, int coluna) {
        return valorCelula(linha, coluna, modeloTabela);
    }

    private static String nuloParaVazio(String s) {
        return s == null ? "" : s;
    }

    /**
     * Obtém o ID para alterar/excluir: usa o valor exibido no rótulo do ID (se válido) ou abre {@link JOptionPane#showInputDialog}.
     */
    private Integer obterIdParaOperacao(String acao) {
        String t = lblIdExibicao.getText().trim();
        if (!t.isEmpty() && !"—".equals(t)) {
            try {
                return Integer.parseInt(t);
            } catch (NumberFormatException ignored) {
                // continua para o diálogo
            }
        }
        String entrada = JOptionPane.showInputDialog(this,
                "Informe o ID do filme para " + acao + ":",
                acao.substring(0, 1).toUpperCase() + acao.substring(1),
                JOptionPane.QUESTION_MESSAGE);
        if (entrada == null) {
            return null;
        }
        entrada = entrada.trim();
        if (entrada.isEmpty()) {
            return null;
        }
        return Integer.parseInt(entrada);
    }

    /** Zera o formulário e a seleção da tabela. */
    private void limparCampos() {
        tabelaFilmes.clearSelection();
        lblIdExibicao.setText("—");
        txtTitulo.setText("");
        txtSiteOficial.setText("");
        txtSinopse.setText("");
        txtTitulo.requestFocus();
    }
}
