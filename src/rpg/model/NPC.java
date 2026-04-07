package rpg.model;

import java.awt.Color;

/**
 * Entidade não-jogável que contém diálogos.
 */
public class NPC extends Entidade implements Interactable {
    private final String dialogo;

    public NPC(int x, int y, int hp, int nivel, String dialogo) {
        super('N', hp, nivel, x, y, Color.RED);
        this.dialogo = dialogo;
    }

    @Override
    public String interagir() {
        return "[NPC Nível " + nivel + "] diz: " + dialogo + " (HP: " + hp + ")";
    }
}