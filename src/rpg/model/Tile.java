package rpg.model;

import java.awt.Color;

/**
 * Representa uma célula individual no mapa do jogo.
 */
public class Tile {
    private final char simbolo;
    private final boolean pisavel;
    private final Color cor;
    private Interactable objetoInteragivel;

    public Tile(char simbolo, boolean pisavel, Color cor) {
        this.simbolo = simbolo;
        this.pisavel = pisavel;
        this.cor = cor;
    }

    public char getSimbolo() { return simbolo; }
    public boolean isPisavel() { return pisavel; }
    public Color getCor() { return cor; }
    
    public Interactable getObjetoInteragivel() { return objetoInteragivel; }
    public void setObjetoInteragivel(Interactable objetoInteragivel) { 
        this.objetoInteragivel = objetoInteragivel; 
    }
}