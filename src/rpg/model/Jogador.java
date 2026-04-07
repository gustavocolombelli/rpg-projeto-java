package rpg.model;

import java.awt.Color;

/**
 * Entidade controlada pelo usuário.
 */
public class Jogador extends Entidade {
    
    public Jogador(int x, int y, int hp, int nivel) {
        super('@', hp, nivel, x, y, Color.GREEN);
    }

    public void adicionarHp(int valor) {
        this.hp += valor;
    }
}