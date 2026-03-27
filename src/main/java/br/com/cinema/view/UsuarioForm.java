package br.com.cinema.view;

import br.com.cinema.dao.UsuarioDAO;
import br.com.cinema.model.Usuario;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class UsuarioForm extends BaseCrudForm<Usuario> {

    private final UsuarioDAO dao = new UsuarioDAO();
    private final JTextField txtNome = new JTextField();
    private final JTextField txtTelefone = new JTextField();
    private final JTextField txtEmail = new JTextField();
    private final JTextField txtSenha = new JTextField();
    private final JTextField txtFuncionario = new JTextField();

    public UsuarioForm() {
        super("Cadastro de Usuários", new String[]{"ID", "Nome", "Telefone", "Email", "Funcionário"});
        initForm();
    }

    @Override
    protected JPanel criarPainelCampos() {
        JPanel p = new JPanel(new GridLayout(5, 2, 8, 8));
        p.add(new JLabel("Nome:")); p.add(txtNome);
        p.add(new JLabel("Telefone:")); p.add(txtTelefone);
        p.add(new JLabel("Email:")); p.add(txtEmail);
        p.add(new JLabel("Senha:")); p.add(txtSenha);
        p.add(new JLabel("Funcionário (true/false):")); p.add(txtFuncionario);
        return p;
    }

    @Override
    protected Usuario montarEntidade(Integer id) {
        Boolean funcionario = boolC(txtFuncionario.getText());
        if (funcionario == null) throw new IllegalArgumentException("Informe funcionário como true/false.");
        Usuario u = new Usuario();
        u.setUsuarioID(id);
        u.setNomePessoa(txtNome.getText().trim());
        u.setTelefone(txtTelefone.getText().trim());
        u.setEmail(txtEmail.getText().trim());
        u.setSenha(txtSenha.getText().trim());
        u.setFuncionario(funcionario);
        return u;
    }

    @Override
    protected void preencherCamposDaEntidade(Usuario u) {
        txtNome.setText(s(u.getNomePessoa()));
        txtTelefone.setText(s(u.getTelefone()));
        txtEmail.setText(s(u.getEmail()));
        txtSenha.setText(s(u.getSenha()));
        txtFuncionario.setText(String.valueOf(u.getFuncionario()));
    }

    @Override
    protected Object[] toRow(Usuario u) {
        return new Object[]{u.getUsuarioID(), u.getNomePessoa(), u.getTelefone(), u.getEmail(), u.getFuncionario()};
    }

    @Override
    protected Integer getId(Usuario u) { return u.getUsuarioID(); }

    @Override
    protected InsercaoResultado inserir(Usuario entidade) {
        UsuarioDAO.ResultadoInsercao r = dao.inserir(entidade);
        return new InsercaoResultado(r.ok(), r.idGerado(), r.mensagemErro());
    }

    @Override
    protected boolean atualizar(Usuario entidade) { return dao.atualizar(entidade); }

    @Override
    protected boolean excluir(Integer id) { return dao.excluir(id); }

    @Override
    protected Usuario buscarPorId(Integer id) { return dao.buscarPorId(id); }

    @Override
    protected List<Usuario> listarTodos() { return dao.listarTodos(); }

    @Override
    protected void limparCamposEspecificos() {
        txtNome.setText("");
        txtTelefone.setText("");
        txtEmail.setText("");
        txtSenha.setText("");
        txtFuncionario.setText("");
        txtNome.requestFocus();
    }
}
