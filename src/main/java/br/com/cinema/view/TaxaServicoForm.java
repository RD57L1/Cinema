package br.com.cinema.view;

import br.com.cinema.dao.TaxaServicoDAO;
import br.com.cinema.model.TaxaServico;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class TaxaServicoForm extends BaseCrudForm<TaxaServico> {

    private final TaxaServicoDAO dao = new TaxaServicoDAO();
    private final JTextField txtValor = new JTextField();

    public TaxaServicoForm() {
        super("Cadastro de Taxa de Serviço", new String[]{"ID", "Valor"});
        initForm();
    }

    @Override
    protected JPanel criarPainelCampos() {
        JPanel p = new JPanel(new GridLayout(1, 2, 8, 8));
        p.add(new JLabel("Valor da taxa:")); p.add(txtValor);
        return p;
    }

    @Override
    protected TaxaServico montarEntidade(Integer id) {
        Double valor = doubleC(txtValor.getText().trim());
        if (valor == null) throw new IllegalArgumentException("Valor inválido.");
        TaxaServico t = new TaxaServico();
        t.setTaxaServicoID(id);
        t.setValorTaxa(valor);
        return t;
    }

    @Override
    protected void preencherCamposDaEntidade(TaxaServico t) {
        txtValor.setText(String.valueOf(t.getValorTaxa()));
    }

    @Override
    protected Object[] toRow(TaxaServico t) {
        return new Object[]{t.getTaxaServicoID(), t.getValorTaxa()};
    }

    @Override protected Integer getId(TaxaServico e) { return e.getTaxaServicoID(); }
    @Override protected InsercaoResultado inserir(TaxaServico e) {
        TaxaServicoDAO.ResultadoInsercao r = dao.inserir(e);
        return new InsercaoResultado(r.ok(), r.idGerado(), r.mensagemErro());
    }
    @Override protected boolean atualizar(TaxaServico e) { return dao.atualizar(e); }
    @Override protected boolean excluir(Integer id) { return dao.excluir(id); }
    @Override protected TaxaServico buscarPorId(Integer id) { return dao.buscarPorId(id); }
    @Override protected List<TaxaServico> listarTodos() { return dao.listarTodas(); }

    @Override
    protected void limparCamposEspecificos() {
        txtValor.setText("");
        txtValor.requestFocus();
    }
}
