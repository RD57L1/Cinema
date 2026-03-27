package br.com.cinema.view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MenuPrincipalForm extends JFrame {

    private final JTextField txtBusca = new JTextField();
    private final JPanel painelBotoes = new JPanel();
    private final List<ItemMenu> itens = new ArrayList<>();

    public MenuPrincipalForm() {
        setTitle("Cinema - Menu Principal");
        setSize(620, 620);
        setMinimumSize(new Dimension(560, 520));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel painelTopo = new JPanel(new BorderLayout(8, 8));
        painelTopo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder(), "Acesso rapido"),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)));
        txtBusca.setToolTipText("Filtre telas por nome. Atalho: Ctrl+F");
        painelTopo.add(new JLabel("Buscar tela:"), BorderLayout.WEST);
        painelTopo.add(txtBusca, BorderLayout.CENTER);
        add(painelTopo, BorderLayout.NORTH);

        painelBotoes.setLayout(new GridLayout(0, 2, 8, 8));
        JPanel conteudo = new JPanel(new BorderLayout());
        conteudo.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        conteudo.add(painelBotoes, BorderLayout.NORTH);
        add(new JScrollPane(conteudo), BorderLayout.CENTER);

        registrarItem("Filmes", () -> new FilmeForm().setVisible(true));
        registrarItem("Usuarios", () -> new UsuarioForm().setVisible(true));
        registrarItem("Cidades", () -> new CidadeForm().setVisible(true));
        registrarItem("Clientes", () -> new ClienteForm().setVisible(true));
        registrarItem("Salas", () -> new SalaForm().setVisible(true));
        registrarItem("Programacoes", () -> new ProgramacaoForm().setVisible(true));
        registrarItem("Sessoes", () -> new SessaoForm().setVisible(true));
        registrarItem("Ingressos", () -> new IngressoForm().setVisible(true));
        registrarItem("Precos de Ingresso", () -> new PrecoIngressoForm().setVisible(true));
        registrarItem("Taxa de Servico", () -> new TaxaServicoForm().setVisible(true));
        registrarItem("Ingressos Comprados", () -> new IngressoCompradoForm().setVisible(true));

        txtBusca.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { aplicarFiltro(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { aplicarFiltro(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { aplicarFiltro(); }
        });

        registrarAtalhos();
        aplicarFiltro();
    }

    private void registrarItem(String texto, Runnable acao) {
        JButton btn = new JButton(texto);
        btn.addActionListener(e -> acao.run());
        itens.add(new ItemMenu(texto, btn));
        painelBotoes.add(btn);
    }

    private void aplicarFiltro() {
        String filtro = normalizar(txtBusca.getText());
        for (ItemMenu item : itens) {
            item.botao.setVisible(filtro.isEmpty() || normalizar(item.nome).contains(filtro));
        }
        painelBotoes.revalidate();
        painelBotoes.repaint();
    }

    private String normalizar(String texto) {
        return texto == null ? "" : texto.toLowerCase(Locale.ROOT).trim();
    }

    private void registrarAtalhos() {
        JRootPane root = getRootPane();
        InputMap im = root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = root.getActionMap();

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_F, KeyEvent.CTRL_DOWN_MASK), "focoBusca");
        am.put("focoBusca", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                txtBusca.requestFocusInWindow();
                txtBusca.selectAll();
            }
        });

        int limite = Math.min(9, itens.size());
        for (int i = 0; i < limite; i++) {
            final int idx = i;
            String acao = "abrir_" + (i + 1);
            im.put(KeyStroke.getKeyStroke(KeyEvent.VK_1 + i, KeyEvent.CTRL_DOWN_MASK), acao);
            am.put(acao, new AbstractAction() {
                @Override
                public void actionPerformed(java.awt.event.ActionEvent e) {
                    itens.get(idx).botao.doClick();
                }
            });
        }
    }

    private static class ItemMenu {
        private final String nome;
        private final JButton botao;

        private ItemMenu(String nome, JButton botao) {
            this.nome = nome;
            this.botao = botao;
        }
    }
}
