public class ConnectionService {
    public void connect() {
        ConfigSnapshot config = GameConfig.getInstance().read();
        System.out.println("Ket noi " + config.getGameName()
                + ", timeout: " + config.getTimeoutMillis() + " ms");
    }
}
