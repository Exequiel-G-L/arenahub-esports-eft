package cl.arenahub.model.enums;

public enum Videojuego {
    VALORANT("Valorant"),
    LEAGUE_OF_LEGENDS("League of Legends"),
    COUNTER_STRIKE_2("Counter-Strike 2"),
    ROCKET_LEAGUE("Rocket League");

    private final String nombreVisible;

    Videojuego(String nombreVisible) {
        this.nombreVisible = nombreVisible;
    }

    public String getNombreVisible() {
        return nombreVisible;
    }

    @Override
    public String toString() {
        return nombreVisible;
    }
}
