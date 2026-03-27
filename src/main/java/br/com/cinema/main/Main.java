package br.com.cinema.main;

import br.com.cinema.view.MenuPrincipalForm;

import javax.swing.SwingUtilities;

/**
 * Ponto de entrada da aplicação desktop de cadastro de filmes.
 * <p>
 * <b>Tecnologias:</b> Java SE (JDK), API Swing para interface gráfica, invocação na thread correta do Swing
 * (EDT — <i>Event Dispatch Thread</i>).
 * <p>
 * <b>Papel no projeto:</b> apenas inicia a janela principal ({@link MenuPrincipalForm}); não contém regra de negócio
 * nem acesso a banco (isso fica em {@code dao} e {@code util}).
 */
public class Main {

    /**
     * Método principal — primeira linha executada pela JVM ao rodar o programa.
     * <p>
     * <b>Tecnologia:</b> {@link SwingUtilities#invokeLater(Runnable)} garante que a criação e exibição da
     * interface Swing ocorram na <i>Event Dispatch Thread</i>, evitando travamentos e comportamento indefinido.
     */
    public static void main(String[] args) {

        // Bloco: agenda a abertura da tela na fila de eventos do Swing (thread EDT).
        SwingUtilities.invokeLater(() -> {

            // Instancia a janela principal (JFrame) com acesso aos cadastros.
            MenuPrincipalForm tela = new MenuPrincipalForm();

            // Exibe a janela na tela (antes ela existe em memória, mas fica invisível).
            tela.setVisible(true);
        });
    }
}
