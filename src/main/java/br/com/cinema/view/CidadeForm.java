package br.com.cinema.view;

import br.com.cinema.dao.CidadeDAO;
import br.com.cinema.model.Cidade;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class CidadeForm extends BaseCrudForm<Cidade> {

    private final CidadeDAO dao = new CidadeDAO();
    private final JTextField txtNomeCidade = new JTextField();
    private final JTextField txtEstado = new JTextField();

    public CidadeForm() {
        super("Cadastro de Cidades", new String[]{"ID", "Cidade", "Estado"});
        initForm();
    }

    @Override
    protected JPanel criarPainelCampos() {
        JPanel p = new JPanel(new GridLayout(2, 2, 8, 8));
        p.add(new JLabel("Nome da cidade:")); p.add(txtNomeCidade);
        p.add(new JLabel("Estado (UF):")); p.add(txtEstado);
        return p;
    }

    @Override
    protected Cidade montarEntidade(Integer id) {
        Cidade c = new Cidade();
        c.setCidadeID(id);
        c.setNomeCidade(txtNomeCidade.getText().trim());
        c.setEstado(txtEstado.getText().trim());
        return c;
    }

    @Override
    protected void preencherCamposDaEntidade(Cidade c) {
        txtNomeCidade.setText(s(c.getNomeCidade()));
        txtEstado.setText(s(c.getEstado()));
    }

    @Override
    protected Object[] toRow(Cidade c) {
        return new Object[]{c.getCidadeID(), c.getNomeCidade(), c.getEstado()};
    }

    @Override protected Integer getId(Cidade c) { return c.getCidadeID(); }
    @Override protected InsercaoResultado inserir(Cidade e) {
        CidadeDAO.ResultadoInsercao r = dao.inserir(e);
        return new InsercaoResultado(r.ok(), r.idGerado(), r.mensagemErro());
    }
    @Override protected boolean atualizar(Cidade e) { return dao.atualizar(e); }
    @Override protected boolean excluir(Integer id) { return dao.excluir(id); }
    @Override protected Cidade buscarPorId(Integer id) { return dao.buscarPorId(id); }
    @Override protected List<Cidade> listarTodos() { return dao.listarTodas(); }

    @Override
    protected void limparCamposEspecificos() {
        txtNomeCidade.setText("");
        txtEstado.setText("");
        txtNomeCidade.requestFocus();
    }
}
