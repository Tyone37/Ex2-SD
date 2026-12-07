public final class ConfigSnapshot {
    private final String gameName;
    private final String savePath;
    private final int timeoutMillis;

    public ConfigSnapshot(String gameName, String savePath, int timeoutMillis) {
        this.gameName = gameName;
        this.savePath = savePath;
        this.timeoutMillis = timeoutMillis;
    }

    public String getGameName() {
        return gameName;
    }

    public String getSavePath() {
        return savePath;
    }

    public int getTimeoutMillis() {
        return timeoutMillis;
    }
}
