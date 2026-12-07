public class SaveService {
    public void saveGame() {
        ConfigSnapshot config = GameConfig.getInstance().read();
        System.out.println("Luu " + config.getGameName()
                + " tai: " + config.getSavePath());
    }
}
