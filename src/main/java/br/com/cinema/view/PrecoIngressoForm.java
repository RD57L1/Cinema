package br.com.cinema.view;

import br.com.cinema.dao.PrecoIngressoDAO;
import br.com.cinema.model.PrecoIngresso;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class PrecoIngressoForm extends BaseCrudForm<PrecoIngresso> {

    private final PrecoIngressoDAO dao = new PrecoIngressoDAO();
    private final JTextField txtTipo = new JTextField();
    private final JTextField txtPreco = new JTextField();

    public PrecoIngressoForm() {
        super("Cadastro de Preços de Ingresso", new String[]{"ID", "Tipo", "Preço"});
        initForm();
    }

    @Override
    protected JPanel criarPainelCampos() {
        JPanel p = new JPanel(new GridLayout(2, 2, 8, 8));
        p.add(new JLabel("Tipo de ingresso:")); p.add(txtTipo);
        p.add(new JLabel("Preço:")); p.add(txtPreco);
        return p;
    }

    @Override
    protected PrecoIngresso montarEntidade(Integer id) {
        Double preco = doubleC(txtPreco.getText().trim());
        if (preco == null) throw new IllegalArgumentException("Preço inválido.");
        PrecoIngresso p = new PrecoIngresso();
        p.setPrecoIngressoID(id);
        p.setTipoIngresso(txtTipo.getText().trim());
        p.setPrecoIngresso(preco);
        return p;
    }

    @Override
    protected void preencherCamposDaEntidade(PrecoIngresso p) {
        txtTipo.setText(s(p.getTipoIngresso()));
        txtPreco.setText(String.valueOf(p.getPrecoIngresso()));
    }

    @Override
    protected Object[] toRow(PrecoIngresso p) {
        return new Object[]{p.getPrecoIngressoID(), p.getTipoIngresso(), p.getPrecoIngresso()};
    }

    @Override protected Integer getId(PrecoIngresso e) { return e.getPrecoIngressoID(); }
    @Override protected InsercaoResultado inserir(PrecoIngresso e) {
        PrecoIngressoDAO.ResultadoInsercao r = dao.inserir(e);
        return new InsercaoResultado(r.ok(), r.idGerado(), r.mensagemErro());
    }
    @Override protected boolean atualizar(PrecoIngresso e) { return dao.atualizar(e); }
    @Override protected boolean excluir(Integer id) { return dao.excluir(id); }
    @Override protected PrecoIngresso buscarPorId(Integer id) { return dao.buscarPorId(id); }
    @Override protected List<PrecoIngresso> listarTodos() { return dao.listarTodos(); }

    @Override
    protected void limparCamposEspecificos() {
        txtTipo.setText("");
        txtPreco.setText("");
        txtTipo.requestFocus();
    }
}
