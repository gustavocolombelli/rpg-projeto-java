package rpg.core;

import rpg.model.*;
import java.util.List;

public class Game {
    private Mapa mapa;
    private Jogador player;
    private List<NPC> npcs;

    public Game() {
        MapLoader.MapResult res = MapLoader.carregarDeArquivo("assets/floresta_001.txt");
        this.mapa = res.mapa;
        this.player = res.player;
        this.npcs = res.npcs;
    }

    public Mapa getMapa() { return mapa; }
    public Jogador getPlayer() { return player; }
    public List<NPC> getNpcs() { return npcs; }

    public void moverPlayer(char tecla) {
        int novoX = player.getX();
        int novoY = player.getY();

        switch (Character.toUpperCase(tecla)) {
            case 'W' -> novoY--;
            case 'S' -> novoY++;
            case 'A' -> novoX--;
            case 'D' -> novoX++;
        }

        // Validação de limites e colisão com parede
        if (mapa.isPisavel(novoX, novoY)) {
                player.setX(novoX);
                player.setY(novoY);
            }
    }


    public String realizarInteracao() {
        // Verifica interação com NPCs na mesma posição (prioridade)
        for (NPC npc : npcs) {
            if (npc.getX() == player.getX() && npc.getY() == player.getY()) {
                return npc.interagir();
            }
        }

        Tile tileAtual = mapa.getTile(player.getX(), player.getY());
        
        if (tileAtual.getObjetoInteragivel() != null) {
            return tileAtual.getObjetoInteragivel().interagir();
        }
        return "Você olha em volta, mas não há nada para interagir.";
    }

    /**
     * Gera uma representação em String (ASCII) do estado atual do mapa.
     * Útil para logs ou exibições simples sem cores.
     */
    public String renderizarMapa() {
        StringBuilder sb = new StringBuilder();
        for (int y = 0; y < mapa.getAltura(); y++) {
            for (int x = 0; x < mapa.getLargura(); x++) {
                sb.append(getSimboloNaPosicao(x, y)).append(" ");
            }
            sb.append("\n");
        }
        return sb.toString();
    }

    /**
     * Determina qual caractere exibir em uma coordenada específica.
     * Prioridade: Player > NPCs > Terreno (Tile).
     */
    public char getSimboloNaPosicao(int x, int y) {
        if (player.getX() == x && player.getY() == y) return player.getSimbolo();
        
        for (NPC npc : npcs) {
            if (npc.getX() == x && npc.getY() == y) return npc.getSimbolo();
        }
        
        Tile t = mapa.getTile(x, y);
        return (t != null) ? t.getSimbolo() : ' ';
    }
}
