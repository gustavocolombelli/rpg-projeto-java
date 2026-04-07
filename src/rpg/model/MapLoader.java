package rpg.model;

import java.awt.Color;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Responsável por carregar dados do mapa e entidades de um arquivo.
 * Segue o Princípio da Responsabilidade Única (SOLID).
 */
public class MapLoader {

    /**
     * Classe interna para encapsular os resultados do carregamento do mapa.
     */
    public static class MapResult {
        public Mapa mapa;
        public Jogador player;
        public final List<NPC> npcs = new ArrayList<>();
    }

    /**
     * Carrega um mapa, jogador e NPCs de um arquivo de texto.
     * @param caminho O caminho para o arquivo do mapa.
     * @return Um objeto MapResult contendo o mapa, jogador e NPCs carregados.
     */
    public static MapResult carregarDeArquivo(String caminho) {
        MapResult result = new MapResult();
        
        try (BufferedReader br = new BufferedReader(new FileReader(caminho))) {
            String linha;
            while ((linha = br.readLine()) != null) {
                if (linha.startsWith("NOME:")) {
                    String nome = linha.substring(5).trim();
                    linha = br.readLine(); // Próxima linha deve ser DIMENSOES
                    String[] dim = linha.substring(10).trim().split("x");
                    int larg = Integer.parseInt(dim[0]);
                    int alt = Integer.parseInt(dim[1]);
                    result.mapa = new Mapa(nome, larg, alt);
                } else if (linha.startsWith("MAPA:")) {
                    if (result.mapa == null) {
                        throw new IllegalStateException("Dimensões do mapa não definidas antes do bloco MAPA.");
                    }
                    for (int y = 0; y < result.mapa.getAltura(); y++) {
                        String[] celulas = br.readLine().trim().split("\\s+");
                        for (int x = 0; x < result.mapa.getLargura(); x++) {
                            processarCelula(celulas[x], x, y, result);
                        }
                    }
                }
            }
        } catch (IOException | NullPointerException | IllegalStateException e) {
            System.err.println("Erro ao carregar o mapa do arquivo " + caminho + ": " + e.getMessage());
            // Em um jogo real, você pode querer lançar uma exceção personalizada ou retornar um mapa padrão.
        }
        return result;
    }

    /**
     * Processa uma célula individual do arquivo do mapa e cria os objetos correspondentes.
     */
    private static void processarCelula(String celula, int x, int y, MapResult res) {
        String[] partes = celula.split("\\$");
        char caractere = partes[0].charAt(0);
        int codigoCor = Integer.parseInt(partes[1]);
        Color cor = mapearCor(codigoCor);
        
        if (caractere == '@') {
            res.player = new Jogador(x, y, 100, 1);
            // O tile onde o jogador está é um chão normal
            res.mapa.setTile(x, y, new Tile('.', true, mapearCor(0))); 
        } else if (caractere == 'N' || caractere == 'M') { // Exemplo de NPC ou Monstro
            String msg = (caractere == 'N') ? "Olá!" : "Prepare-se para lutar!";
            res.npcs.add(new NPC(x, y, 50, 1, msg));
            // O tile onde o NPC/Monstro está é um chão normal
            res.mapa.setTile(x, y, new Tile('.', true, mapearCor(0))); 
        } else {
            // Cria um tile normal com base no caractere e cor
            res.mapa.setTile(x, y, new Tile(caractere, caractere != '#', cor));
        }
    }

    /**
     * Mapeia um código numérico para um objeto Color.
     */
    private static Color mapearCor(int codigo) {
        return switch (codigo) {
            case 0 -> new Color(50, 50, 50); // Chão escuro
            case 1 -> Color.YELLOW;          // Tesouro
            case 3 -> Color.GREEN;           // Grama
            case 5 -> Color.GRAY;            // Parede
            default -> Color.WHITE;          // Padrão
        };
    }
}