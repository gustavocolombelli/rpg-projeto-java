package rpg.model;

public class Item implements Interactable {
    private String nome;
    private String descricao;
    private float peso;
    private float volume;

    public Item(String nome, String descricao, float peso, float volume) {
        this.nome = nome;
        this.descricao = descricao;
        this.peso = peso;
        this.volume = volume;
    }

    @Override
    public String interagir() {
        return String.format("Item: %s | %s (Peso: %.2fkg | Vol: %.2fL)", 
            nome, descricao, peso, volume);
    }

    // Getters
    public String getNome() { return nome; }
    public String getDescricao() { return descricao; }
    public float getPeso() { return peso; }
    public float getVolume() { return volume; }
}