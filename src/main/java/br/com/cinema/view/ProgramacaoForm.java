package br.com.cinema.view;

import br.com.cinema.dao.ProgramacaoDAO;
import br.com.cinema.model.Programacao;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class ProgramacaoForm extends BaseCrudForm<Programacao> {

    private final ProgramacaoDAO dao = new ProgramacaoDAO();
    private final JTextField txtFkFilme = new JTextField();
    private final JTextField txtFkSala = new JTextField();
    private final JTextField txtInicio = new JTextField();
    private final JTextField txtFim = new JTextField();

    public ProgramacaoForm() {
        super("Cadastro de Programação", new String[]{"ID", "Filme", "Sala", "Início", "Fim"});
        initForm();
    }

    @Override
    protected JPanel criarPainelCampos() {
        JPanel p = new JPanel(new GridLayout(4, 2, 8, 8));
        p.add(new JLabel("ID Filme:")); p.add(txtFkFilme);
        p.add(new JLabel("ID Sala:")); p.add(txtFkSala);
        p.add(new JLabel("Período inicial (yyyy-MM-dd):")); p.add(txtInicio);
        p.add(new JLabel("Período final (yyyy-MM-dd):")); p.add(txtFim);
        return p;
    }

    @Override
    protected Programacao montarEntidade(Integer id) {
        Integer fkFilme = intC(txtFkFilme.getText().trim());
        Integer fkSala = intC(txtFkSala.getText().trim());
        LocalDate inicio = dateC(txtInicio.getText().trim());
        LocalDate fim = dateC(txtFim.getText().trim());
        if (fkFilme == null || fkSala == null || inicio == null || fim == null) {
            throw new IllegalArgumentException("Preencha IDs e datas no formato yyyy-MM-dd.");
        }
        Programacao p = new Programacao();
        p.setIdProgramacao(id);
        p.setFkIdFilme(fkFilme);
        p.setFkIdSala(fkSala);
        p.setPeriodoExibicaoInicial(inicio);
        p.setPeriodoExibicaoFinal(fim);
        return p;
    }

    @Override
    protected void preencherCamposDaEntidade(Programacao p) {
        txtFkFilme.setText(String.valueOf(p.getFkIdFilme()));
        txtFkSala.setText(String.valueOf(p.getFkIdSala()));
        txtInicio.setText(s(p.getPeriodoExibicaoInicial()));
        txtFim.setText(s(p.getPeriodoExibicaoFinal()));
    }

    @Override
    protected Object[] toRow(Programacao p) {
        return new Object[]{p.getIdProgramacao(), p.getFkIdFilme(), p.getFkIdSala(), p.getPeriodoExibicaoInicial(), p.getPeriodoExibicaoFinal()};
    }

    @Override protected Integer getId(Programacao e) { return e.getIdProgramacao(); }
    @Override protected InsercaoResultado inserir(Programacao e) {
        ProgramacaoDAO.ResultadoInsercao r = dao.inserir(e);
        return new InsercaoResultado(r.ok(), r.idGerado(), r.mensagemErro());
    }
    @Override protected boolean atualizar(Programacao e) { return dao.atualizar(e); }
    @Override protected boolean excluir(Integer id) { return dao.excluir(id); }
    @Override protected Programacao buscarPorId(Integer id) { return dao.buscarPorId(id); }
    @Override protected List<Programacao> listarTodos() { return dao.listarTodas(); }

    @Override
    protected void limparCamposEspecificos() {
        txtFkFilme.setText("");
        txtFkSala.setText("");
        txtInicio.setText("");
        txtFim.setText("");
        txtFkFilme.requestFocus();
    }
}
