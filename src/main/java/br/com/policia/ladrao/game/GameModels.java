package br.com.policia.ladrao.game;

public final class GameModels {
    private GameModels() {}

    public enum GameState { WAITING, STARTING, IN_GAME, ENDING, RESETTING }
    public enum Team { POLICE("Policiais"), THIEF("Ladrões");
        private final String label;
        Team(String label) { this.label = label; }
        public String label() { return label; }
    }
    /** Estado momentâneo; a equipe continua sendo POLICE ou THIEF. */
    public enum PlayerState { ACTIVE, PRISONER, CAPTURED, FUGITIVE, DEAD, SPECTATOR }
}
