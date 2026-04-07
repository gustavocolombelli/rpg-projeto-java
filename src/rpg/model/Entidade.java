package rpg.model;

import java.awt.Color;

/**
 * Classe base para qualquer objeto com posição e atributos no mundo.
 * Aplica o Princípio da Responsabilidade Única (SOLID).
 */
public abstract class Entidade {
    protected int x, y;
    protected int hp;
    protected int nivel;
    protected char simbolo;
    protected Color cor;

    public Entidade(char simbolo, int hp, int nivel, int x, int y, Color cor) {
        this.simbolo = simbolo;
        this.hp = hp;
        this.nivel = nivel;
        this.x = x;
        this.y = y;
        this.cor = cor;
    }

    // Getters e Setters
    public int getX() { return x; }
    public void setX(int x) { this.x = x; }
    public int getY() { return y; }
    public void setY(int y) { this.y = y; }
    public int getHp() { return hp; }
    public void setHp(int hp) { this.hp = hp; }
    public char getSimbolo() { return simbolo; }
    public Color getCor() { return cor; }
}