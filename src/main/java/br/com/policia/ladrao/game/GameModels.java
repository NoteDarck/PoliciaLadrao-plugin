package br.com.policia.ladrao.game;

public final class GameModels {
    private GameModels() {}

    public enum GameState { WAITING, STARTING, IN_GAME, ENDING, RESETTING }
    public enum Team { POLICE("Policiais"), THIEF("Ladrões");
        private final String label;
        Team(String label) { this.label = label; }
        public String label() { return label; }
    }
    public enum PlayerState { ACTIVE, CAPTURED, FUGITIVE, SPECTATOR }
}
