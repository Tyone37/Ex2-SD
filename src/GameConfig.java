public class GameConfig {
    private volatile ConfigSnapshot current;

    private GameConfig() {
        current = new ConfigSnapshot("RPG Game", "saves/default", 3000);
    }

    // JVM chi khoi tao Holder khi getInstance() duoc goi lan dau.
    private static class Holder {
        private static final GameConfig INSTANCE = new GameConfig();
    }

    public static GameConfig getInstance() {
        return Holder.INSTANCE;
    }

    public ConfigSnapshot read() {
        return current;
    }

    public void update(String gameName, String savePath, int timeoutMillis) {
        if (gameName == null || gameName.trim().isEmpty()
                || savePath == null || savePath.trim().isEmpty()
                || timeoutMillis <= 0) {
            throw new IllegalArgumentException("Cau hinh khong hop le");
        }
        // Thay ca bo cau hinh, khong sua tung thuoc tinh cua snapshot cu.
        current = new ConfigSnapshot(gameName, savePath, timeoutMillis);
    }
}
