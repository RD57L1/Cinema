package br.com.cinema.view;

import br.com.cinema.dao.SalaDAO;
import br.com.cinema.model.Sala;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class SalaForm extends BaseCrudForm<Sala> {

    private final SalaDAO dao = new SalaDAO();
    private final JTextField txtNomeSala = new JTextField();
    private final JTextField txtCapacidade = new JTextField();

    public SalaForm() {
        super("Cadastro de Salas", new String[]{"ID", "Nome", "Capacidade"});
        initForm();
    }

    @Override
    protected JPanel criarPainelCampos() {
        JPanel p = new JPanel(new GridLayout(2, 2, 8, 8));
        p.add(new JLabel("Nome da sala:")); p.add(txtNomeSala);
        p.add(new JLabel("Capacidade:")); p.add(txtCapacidade);
        return p;
    }

    @Override
    protected Sala montarEntidade(Integer id) {
        Integer capacidade = intC(txtCapacidade.getText().trim());
        if (capacidade == null) throw new IllegalArgumentException("Capacidade inválida.");
        Sala s = new Sala();
        s.setIdSala(id);
        s.setNomeSala(txtNomeSala.getText().trim());
        s.setCapacidade(capacidade);
        return s;
    }

    @Override
    protected void preencherCamposDaEntidade(Sala s) {
        txtNomeSala.setText(BaseCrudForm.s(s.getNomeSala()));
        txtCapacidade.setText(String.valueOf(s.getCapacidade()));
    }

    @Override
    protected Object[] toRow(Sala s) {
        return new Object[]{s.getIdSala(), s.getNomeSala(), s.getCapacidade()};
    }

    @Override protected Integer getId(Sala e) { return e.getIdSala(); }
    @Override protected InsercaoResultado inserir(Sala e) {
        SalaDAO.ResultadoInsercao r = dao.inserir(e);
        return new InsercaoResultado(r.ok(), r.idGerado(), r.mensagemErro());
    }
    @Override protected boolean atualizar(Sala e) { return dao.atualizar(e); }
    @Override protected boolean excluir(Integer id) { return dao.excluir(id); }
    @Override protected Sala buscarPorId(Integer id) { return dao.buscarPorId(id); }
    @Override protected List<Sala> listarTodos() { return dao.listarTodas(); }

    @Override
    protected void limparCamposEspecificos() {
        txtNomeSala.setText("");
        txtCapacidade.setText("");
        txtNomeSala.requestFocus();
    }
}
