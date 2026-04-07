package rpg.utils;

import rpg.model.Jogador;
import rpg.model.Mapa;
import rpg.model.NPC;
import rpg.model.Tile;

import java.awt.Color;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class MapLoader {

    public static class MapResult {
        public Mapa mapa;
        public Jogador player;
        public List<NPC> npcs = new ArrayList<>();
    }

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
                    for (int y = 0; y < result.mapa.getAltura(); y++) {
                        String[] celulas = br.readLine().trim().split("\\s+");
                        for (int x = 0; x < result.mapa.getLargura(); x++) {
                            processarCelula(celulas[x], x, y, result);
                        }
                    }
                }
            }
        } catch (IOException | NullPointerException e) {
            System.err.println("Erro Crítico no Loader: " + e.getMessage());
        }
        return result;
    }

    private static void processarCelula(String celula, int x, int y, MapResult res) {
        String[] partes = celula.split("\\$");
        char caractere = partes[0].charAt(0);
        int codigoCor = Integer.parseInt(partes[1]);
        Color cor = mapearCor(codigoCor);
        
        if (caractere == '@') {
            res.player = new Jogador(x, y, 100, 1);
            res.mapa.setTile(x, y, new Tile('.', true, mapearCor(0)));
        } else if (caractere == 'N' || caractere == 'M') {
            String msg = (caractere == 'N') ? "Olá!" : "Grrr!";
            res.npcs.add(new NPC(x, y, 50, 1, msg));
            res.mapa.setTile(x, y, new Tile('.', true, mapearCor(0)));
        } else {
            res.mapa.setTile(x, y, new Tile(caractere, caractere != '#', cor));
        }
    }

    private static Color mapearCor(int codigo) {
        return switch (codigo) {
            case 0 -> new Color(50, 50, 50);
            case 1 -> Color.YELLOW;
            case 3 -> Color.GREEN;
            case 5 -> Color.GRAY;
            default -> Color.WHITE;
        };
    }
}