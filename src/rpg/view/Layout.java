package rpg.view;

import rpg.core.Game;
import rpg.model.*;
import javax.swing.*;
import javax.swing.border.BevelBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import javax.swing.text.*;

/**
 * Interface Gráfica do Usuário (GUI) para o RPG Roguelike.
 * 
 * Esta classe aplica os princípios SOLID:
 * - Single Responsibility: Focada apenas na exibição e captura de eventos da interface.
 * - Open/Closed: Facilmente estendível para novos modos de input (ex: mouse).
 * - Dependency Inversion: Depende da classe Game para obter dados do estado do jogo.
 * 
 * @author IA de Apoio (Aula Didática)
 */
public class Layout extends JFrame {

    // --- DEPENDÊNCIA DO JOGO ---
    private final Game jogo;

    // --- CONSTANTES DE ESTILO (Clean Code) ---
    private static final Color COR_FUNDO_JANELA = new Color(10, 10, 10);
    private static final Color COR_FUNDO_CAMPO = new Color(25, 25, 25);
    private static final Color COR_CHAT_ATIVO = new Color(45, 45, 55);
    private static final Color COR_BORDA_MOVIMENTO = new Color(0, 180, 0);
    private static final Color COR_BORDA_CHAT = new Color(0, 200, 255);
    private static final Color COR_TEXTO_MAPA = new Color(220, 220, 220);
    private static final Color COR_MAPA_NOME = new Color(255, 215, 0);
    
    private static final Font FONTE_MONOSPACED = new Font("Monospaced", Font.BOLD, 22);
    private static final Font FONTE_INTERFACE = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font FONTE_HEADER = new Font("Monospaced", Font.BOLD, 16);

    // --- COMPONENTES DA UI ---
    private JTextPane areaMapa;
    private JTextField campoInput;
    private JLabel labelNomeMapa;
    private JPanel painelTeclasHUD;
    
    // Armazenamento das teclas para manipulação visual (HUD)
    private final JLabel[] teclasHUD = new JLabel[5]; // W, A, S, D, I
    private static final char[] NOMES_TECLAS = {'W', 'A', 'S', 'D', 'I'};

    // --- ESTADO DA INTERFACE ---
    private boolean modoChat = false;

    public Layout(Game jogo) {
        this.jogo = jogo;
        configurarJanela();
        inicializarComponentes();
        montarLayout();
        registrarEventosGlobais();
        
        // Atualização inicial da interface
        atualizarExibicaoMapa();
        definirNomeMapa(jogo.getMapa().getNome());
    }

    // --- MÉTODOS DE CONFIGURAÇÃO (Single Responsibility) ---

    private void configurarJanela() {
        setTitle("RPG - Projeto Mensal");
        setSize(1024, 768);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(COR_FUNDO_JANELA);
    }

    private void inicializarComponentes() {
        // Área Central do Mapa
        areaMapa = new JTextPane();
        areaMapa.setEditable(false);
        areaMapa.setFocusable(false);
        areaMapa.setBackground(COR_FUNDO_JANELA);
        areaMapa.setForeground(COR_TEXTO_MAPA);
        areaMapa.setFont(FONTE_MONOSPACED);
        areaMapa.setMargin(new Insets(20, 20, 20, 20));

        // Label do Nome do Mapa (Top Bar)
        labelNomeMapa = new JLabel("Carregando...");
        labelNomeMapa.setForeground(COR_MAPA_NOME);
        labelNomeMapa.setFont(FONTE_HEADER);
        labelNomeMapa.setHorizontalAlignment(SwingConstants.LEFT);
        labelNomeMapa.setBorder(BorderFactory.createEmptyBorder(15, 25, 10, 0));

        // Campo de Comandos
        campoInput = new JTextField();
        campoInput.setEditable(false);
        campoInput.setFocusable(false);
        campoInput.setBackground(COR_FUNDO_CAMPO);
        campoInput.setForeground(COR_BORDA_MOVIMENTO);
        campoInput.setCaretColor(Color.WHITE);
        campoInput.setFont(new Font("Monospaced", Font.PLAIN, 18));
        atualizarBordaInput(" MOVIMENTO ", COR_BORDA_MOVIMENTO);

        // HUD de Teclas (Painel à Direita)
        painelTeclasHUD = criarPainelTeclasHUD();
    }

    private void montarLayout() {
        setLayout(new BorderLayout());

        // Topo: Nome do Mapa
        add(labelNomeMapa, BorderLayout.NORTH);

        // Centro: Área de Jogo (Sem Scroll para evitar desaparecimento do conteúdo)
        JPanel painelCentro = new JPanel(new BorderLayout());
        painelCentro.setBackground(COR_FUNDO_JANELA);
        painelCentro.add(areaMapa, BorderLayout.CENTER);
        add(painelCentro, BorderLayout.CENTER);

        // Sul: Painel de Controle (Input + HUD Teclas + Dicas)
        JPanel painelControle = new JPanel(new BorderLayout());
        painelControle.setBackground(COR_FUNDO_JANELA);
        painelControle.setPreferredSize(new Dimension(1024, 140));
        painelControle.setBorder(BorderFactory.createEmptyBorder(0, 20, 15, 20));

        painelControle.add(campoInput, BorderLayout.CENTER);
        painelControle.add(painelTeclasHUD, BorderLayout.EAST);

        JLabel labelDica = new JLabel(" [ENTER] Alternar Modo Chat | Use as teclas virtuais ou teclado físico ");
        labelDica.setForeground(new Color(100, 100, 100));
        labelDica.setFont(FONTE_INTERFACE);
        labelDica.setBorder(BorderFactory.createEmptyBorder(8, 5, 0, 0));
        painelControle.add(labelDica, BorderLayout.SOUTH);

        add(painelControle, BorderLayout.SOUTH);
    }

    // --- LÓGICA DE EVENTOS (Key Bindings) ---

    private void registrarEventosGlobais() {
        JComponent root = getRootPane();
        InputMap im = root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = root.getActionMap();

        // Interceptador Global para o ENTER
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(e -> {
            if (e.getID() == KeyEvent.KEY_PRESSED && e.getKeyCode() == KeyEvent.VK_ENTER) {
                if (!modoChat) {
                    alternarEstadoChat(true);
                    return true;
                }
            }
            return false;
        });

        // Ações de Movimentação (W, A, S, D, I)
        for (char tecla : NOMES_TECLAS) {
            String keyStr = String.valueOf(tecla);
            
            // Pressionar
            im.put(KeyStroke.getKeyStroke(keyStr), "press_" + keyStr);
            am.put("press_" + keyStr, new GameAction(tecla, true));

            // Soltar
            im.put(KeyStroke.getKeyStroke("released " + keyStr), "release_" + keyStr);
            am.put("release_" + keyStr, new GameAction(tecla, false));
        }

        // Action Listener no campo de texto para quando o usuário aperta ENTER para enviar
        campoInput.addActionListener(e -> processarEnvioMensagem());
    }

    // --- MÉTODOS DE AÇÃO (Encapsulamento) ---

    private void processarEnvioMensagem() {
        if (!modoChat) return;
        
        String msg = campoInput.getText().trim();
        if (!msg.isEmpty()) {
            imprimirNoConsole("COMANDO: " + msg, COR_BORDA_CHAT);
            atualizarExibicaoMapa();
        }
        alternarEstadoChat(false);
    }

    private void alternarEstadoChat(boolean ativar) {
        this.modoChat = ativar;
        
        if (ativar) {
            resetarVisualTeclasHUD();
            campoInput.setFocusable(true);
            campoInput.setEditable(true);
            campoInput.setBackground(COR_CHAT_ATIVO);
            campoInput.setForeground(COR_BORDA_CHAT);
            atualizarBordaInput(" CHAT ", COR_BORDA_CHAT);
            campoInput.requestFocusInWindow();
        } else {
            campoInput.setText("");
            campoInput.setEditable(false);
            campoInput.setFocusable(false);
            campoInput.setBackground(COR_FUNDO_CAMPO);
            campoInput.setForeground(COR_BORDA_MOVIMENTO);
            atualizarBordaInput(" MOVIMENTO ", COR_BORDA_MOVIMENTO);
            getRootPane().requestFocusInWindow();
        }
    }

    // --- AUXILIARES VISUAIS ---

    private JPanel criarPainelTeclasHUD() {
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBackground(COR_FUNDO_JANELA);
        painel.setBorder(BorderFactory.createEmptyBorder(0, 30, 0, 10));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 3, 3, 3);

        // Mapeamento e criação das teclas
        for (int i = 0; i < NOMES_TECLAS.length; i++) {
            teclasHUD[i] = criarEstiloTecla(String.valueOf(NOMES_TECLAS[i]));
        }

        // Posicionamento no Grid: W (Top Center), ASD (Bottom Row), I (Separado)
        gbc.gridx = 1; gbc.gridy = 0; painel.add(teclasHUD[0], gbc); // W
        gbc.gridx = 0; gbc.gridy = 1; painel.add(teclasHUD[1], gbc); // A
        gbc.gridx = 1; gbc.gridy = 1; painel.add(teclasHUD[2], gbc); // S
        gbc.gridx = 2; gbc.gridy = 1; painel.add(teclasHUD[3], gbc); // D
        
        // Espaçamento visual para separar ação de movimento
        gbc.gridx = 3; gbc.gridy = 0; gbc.insets = new Insets(0, 15, 0, 5);
        painel.add(new JLabel(""), gbc);
        gbc.gridx = 4; gbc.gridy = 1; gbc.insets = new Insets(3, 3, 3, 3);
        painel.add(teclasHUD[4], gbc); // I

        return painel;
    }

    private JLabel criarEstiloTecla(String txt) {
        JLabel lb = new JLabel(txt, SwingConstants.CENTER);
        lb.setPreferredSize(new Dimension(50, 50));
        lb.setOpaque(true);
        lb.setBackground(new Color(40, 40, 40));
        lb.setForeground(new Color(200, 200, 200));
        lb.setFont(new Font("Monospaced", Font.BOLD, 20));
        // Borda bevel mais sutil
        lb.setBorder(BorderFactory.createBevelBorder(BevelBorder.RAISED, new Color(70, 70, 70), new Color(20, 20, 20)));
        return lb;
    }

    private void atualizarBordaInput(String titulo, Color cor) {
        TitledBorder tb = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(cor, 2), " " + titulo + " ");
        tb.setTitleColor(cor);
        tb.setTitleFont(new Font("Monospaced", Font.BOLD, 14));
        campoInput.setBorder(tb);
    }

    private void destacarTeclaHUD(char tecla, boolean pressionada) {
        for (int i = 0; i < NOMES_TECLAS.length; i++) {
            if (NOMES_TECLAS[i] == tecla) {
                JLabel alvo = teclasHUD[i];
                if (pressionada) {
                    alvo.setBackground(new Color(200, 200, 200));
                    alvo.setForeground(Color.BLACK);
                    alvo.setBorder(BorderFactory.createBevelBorder(BevelBorder.LOWERED));
                } else {
                    alvo.setBackground(new Color(40, 40, 40));
                    alvo.setForeground(new Color(200, 200, 200));
                    alvo.setBorder(BorderFactory.createBevelBorder(BevelBorder.RAISED, new Color(70, 70, 70), new Color(20, 20, 20)));
                }
                break;
            }
        }
    }

    private void resetarVisualTeclasHUD() {
        for (char t : NOMES_TECLAS) destacarTeclaHUD(t, false);
    }

    // --- MÉTODOS PÚBLICOS DE ATUALIZAÇÃO (API da Interface) ---

    public void atualizarExibicaoMapa() {
        SwingUtilities.invokeLater(() -> {
            StyledDocument doc = areaMapa.getStyledDocument();
            try {
                doc.remove(0, doc.getLength()); // Limpa o mapa
                Mapa mapa = jogo.getMapa();

                for (int y = 0; y < mapa.getAltura(); y++) {
                    for (int x = 0; x < mapa.getLargura(); x++) {
                        renderizarCelulaColorida(x, y, doc);
                    }
                    doc.insertString(doc.getLength(), "\n", null);
                }
            } catch (BadLocationException e) {
                e.printStackTrace();
            }
        });
    }

    private void renderizarCelulaColorida(int x, int y, StyledDocument doc) throws BadLocationException {
        char c;
        Color cor;

        // Lógica de cores baseada na entidade ou tile
        if (x == jogo.getPlayer().getX() && y == jogo.getPlayer().getY()) {
            c = jogo.getPlayer().getSimbolo();
            cor = jogo.getPlayer().getCor();
        } else {
            NPC npcEncontrado = jogo.getNpcs().stream()
                .filter(n -> n.getX() == x && n.getY() == y)
                .findFirst().orElse(null);

            if (npcEncontrado != null) {
                c = npcEncontrado.getSimbolo();
                cor = npcEncontrado.getCor();
            } else {
                Tile t = jogo.getMapa().getTile(x, y);
                c = (t != null) ? t.getSimbolo() : ' ';
                cor = (t != null) ? t.getCor() : COR_TEXTO_MAPA;
            }
        }

        SimpleAttributeSet style = new SimpleAttributeSet();
        StyleConstants.setForeground(style, cor);
        doc.insertString(doc.getLength(), c + " ", style);
    }
    
    public void imprimirNoConsole(String texto, Color cor) {
         System.out.println(texto);
    }

    public void definirNomeMapa(String nome) {
        SwingUtilities.invokeLater(() -> labelNomeMapa.setText(nome.toUpperCase()));
    }

    public void start() {
        SwingUtilities.invokeLater(() -> {
            this.setVisible(true);
            getRootPane().requestFocusInWindow();
        });
    }

    // --- CLASSE INTERNA DE AÇÃO (Command Pattern) ---
    
    private class GameAction extends AbstractAction {
        private final char tecla;
        private final boolean pressionada;

        public GameAction(char tecla, boolean pressionada) {
            this.tecla = tecla;
            this.pressionada = pressionada;
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            if (modoChat) return;

            destacarTeclaHUD(tecla, pressionada);
            
            if (pressionada) {
                if (tecla == 'I') {
                    String resultado = jogo.realizarInteracao();
                    imprimirNoConsole(resultado, Color.LIGHT_GRAY);
                    atualizarExibicaoMapa();
                } else {
                    jogo.moverPlayer(tecla);
                    atualizarExibicaoMapa();
                }
            }
        }
    }
}