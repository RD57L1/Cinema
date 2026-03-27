package br.com.cinema.view;

import br.com.cinema.dao.ClienteDAO;
import br.com.cinema.model.Cliente;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;
import java.util.List;

public class ClienteForm extends BaseCrudForm<Cliente> {

    private final ClienteDAO dao = new ClienteDAO();
    private final JTextField txtFkUsuario = new JTextField();
    private final JTextField txtFkCidade = new JTextField();
    private final JTextField txtEndereco = new JTextField();
    private final JTextField txtNascimento = new JTextField();
    private final JTextField txtCpf = new JTextField();
    private final JTextField txtCep = new JTextField();
    private final JTextField txtBairro = new JTextField();
    private final JTextField txtRg = new JTextField();
    private final JTextField txtSexo = new JTextField();

    public ClienteForm() {
        super("Cadastro de Clientes", new String[]{"ID", "Usuário", "Cidade", "CPF", "Nascimento"});
        initForm();
    }

    @Override
    protected JPanel criarPainelCampos() {
        JPanel p = new JPanel(new GridLayout(9, 2, 8, 8));
        p.add(new JLabel("ID Usuário:")); p.add(txtFkUsuario);
        p.add(new JLabel("ID Cidade:")); p.add(txtFkCidade);
        p.add(new JLabel("Endereço:")); p.add(txtEndereco);
        p.add(new JLabel("Nascimento (yyyy-MM-ddTHH:mm:ss):")); p.add(txtNascimento);
        p.add(new JLabel("CPF:")); p.add(txtCpf);
        p.add(new JLabel("CEP:")); p.add(txtCep);
        p.add(new JLabel("Bairro:")); p.add(txtBairro);
        p.add(new JLabel("RG:")); p.add(txtRg);
        p.add(new JLabel("Sexo:")); p.add(txtSexo);
        return p;
    }

    @Override
    protected Cliente montarEntidade(Integer id) {
        Integer fkUsuario = intC(txtFkUsuario.getText().trim());
        Integer fkCidade = intC(txtFkCidade.getText().trim());
        LocalDateTime nasc = dateTimeC(txtNascimento.getText().trim());
        if (fkUsuario == null || fkCidade == null || nasc == null) {
            throw new IllegalArgumentException("Preencha IDs e nascimento no formato yyyy-MM-ddTHH:mm:ss.");
        }
        Cliente c = new Cliente();
        c.setClienteID(id);
        c.setFkUsuarioID(fkUsuario);
        c.setFkCidadeID(fkCidade);
        c.setEndereco(txtEndereco.getText().trim());
        c.setDataNascimento(nasc);
        c.setCpf(txtCpf.getText().trim());
        c.setCep(txtCep.getText().trim());
        c.setBairro(txtBairro.getText().trim());
        c.setRg(txtRg.getText().trim());
        c.setSexo(txtSexo.getText().trim());
        return c;
    }

    @Override
    protected void preencherCamposDaEntidade(Cliente c) {
        txtFkUsuario.setText(String.valueOf(c.getFkUsuarioID()));
        txtFkCidade.setText(String.valueOf(c.getFkCidadeID()));
        txtEndereco.setText(s(c.getEndereco()));
        txtNascimento.setText(s(c.getDataNascimento()));
        txtCpf.setText(s(c.getCpf()));
        txtCep.setText(s(c.getCep()));
        txtBairro.setText(s(c.getBairro()));
        txtRg.setText(s(c.getRg()));
        txtSexo.setText(s(c.getSexo()));
    }

    @Override
    protected Object[] toRow(Cliente c) {
        return new Object[]{c.getClienteID(), c.getFkUsuarioID(), c.getFkCidadeID(), c.getCpf(), c.getDataNascimento()};
    }

    @Override protected Integer getId(Cliente e) { return e.getClienteID(); }
    @Override protected InsercaoResultado inserir(Cliente e) {
        ClienteDAO.ResultadoInsercao r = dao.inserir(e);
        return new InsercaoResultado(r.ok(), r.idGerado(), r.mensagemErro());
    }
    @Override protected boolean atualizar(Cliente e) { return dao.atualizar(e); }
    @Override protected boolean excluir(Integer id) { return dao.excluir(id); }
    @Override protected Cliente buscarPorId(Integer id) { return dao.buscarPorId(id); }
    @Override protected List<Cliente> listarTodos() { return dao.listarTodos(); }

    @Override
    protected void limparCamposEspecificos() {
        txtFkUsuario.setText("");
        txtFkCidade.setText("");
        txtEndereco.setText("");
        txtNascimento.setText("");
        txtCpf.setText("");
        txtCep.setText("");
        txtBairro.setText("");
        txtRg.setText("");
        txtSexo.setText("");
        txtFkUsuario.requestFocus();
    }
}
