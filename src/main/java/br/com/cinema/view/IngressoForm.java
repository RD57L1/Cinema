package br.com.cinema.view;

import br.com.cinema.dao.IngressoDAO;
import br.com.cinema.model.Ingresso;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;
import java.util.List;

public class IngressoForm extends BaseCrudForm<Ingresso> {

    private final IngressoDAO dao = new IngressoDAO();
    private final JTextField txtFkCliente = new JTextField();
    private final JTextField txtFkProgramacao = new JTextField();
    private final JTextField txtDataSessao = new JTextField();
    private final JTextField txtProtocolo = new JTextField();
    private final JTextField txtStatus = new JTextField();

    public IngressoForm() {
        super("Cadastro de Ingressos", new String[]{"ID", "Cliente", "Programação", "Protocolo", "Status"});
        initForm();
    }

    @Override
    protected JPanel criarPainelCampos() {
        JPanel p = new JPanel(new GridLayout(5, 2, 8, 8));
        p.add(new JLabel("ID Cliente:")); p.add(txtFkCliente);
        p.add(new JLabel("ID Programação:")); p.add(txtFkProgramacao);
        p.add(new JLabel("Data sessão (yyyy-MM-ddTHH:mm:ss):")); p.add(txtDataSessao);
        p.add(new JLabel("Número protocolo:")); p.add(txtProtocolo);
        p.add(new JLabel("Status:")); p.add(txtStatus);
        return p;
    }

    @Override
    protected Ingresso montarEntidade(Integer id) {
        Integer fkCliente = intC(txtFkCliente.getText().trim());
        Integer fkProgramacao = intC(txtFkProgramacao.getText().trim());
        LocalDateTime dtSessao = dateTimeC(txtDataSessao.getText().trim());
        Integer protocolo = intC(txtProtocolo.getText().trim());
        if (fkCliente == null || fkProgramacao == null || dtSessao == null || protocolo == null) {
            throw new IllegalArgumentException("Preencha IDs, protocolo e data no formato yyyy-MM-ddTHH:mm:ss.");
        }
        Ingresso i = new Ingresso();
        i.setIngressoID(id);
        i.setFkClienteID(fkCliente);
        i.setFkIdProgramacao(fkProgramacao);
        i.setFkDataHoraSessao(dtSessao);
        i.setNumeroProtocolo(protocolo);
        i.setStatusIngresso(txtStatus.getText().trim());
        return i;
    }

    @Override
    protected void preencherCamposDaEntidade(Ingresso i) {
        txtFkCliente.setText(String.valueOf(i.getFkClienteID()));
        txtFkProgramacao.setText(String.valueOf(i.getFkIdProgramacao()));
        txtDataSessao.setText(s(i.getFkDataHoraSessao()));
        txtProtocolo.setText(String.valueOf(i.getNumeroProtocolo()));
        txtStatus.setText(s(i.getStatusIngresso()));
    }

    @Override
    protected Object[] toRow(Ingresso i) {
        return new Object[]{i.getIngressoID(), i.getFkClienteID(), i.getFkIdProgramacao(), i.getNumeroProtocolo(), i.getStatusIngresso()};
    }

    @Override protected Integer getId(Ingresso e) { return e.getIngressoID(); }
    @Override protected InsercaoResultado inserir(Ingresso e) {
        IngressoDAO.ResultadoInsercao r = dao.inserir(e);
        return new InsercaoResultado(r.ok(), r.idGerado(), r.mensagemErro());
    }
    @Override protected boolean atualizar(Ingresso e) { return dao.atualizar(e); }
    @Override protected boolean excluir(Integer id) { return dao.excluir(id); }
    @Override protected Ingresso buscarPorId(Integer id) { return dao.buscarPorId(id); }
    @Override protected List<Ingresso> listarTodos() { return dao.listarTodos(); }

    @Override
    protected void limparCamposEspecificos() {
        txtFkCliente.setText("");
        txtFkProgramacao.setText("");
        txtDataSessao.setText("");
        txtProtocolo.setText("");
        txtStatus.setText("");
        txtFkCliente.requestFocus();
    }
}
