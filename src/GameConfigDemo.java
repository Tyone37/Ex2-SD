import java.util.concurrent.CountDownLatch;

public class GameConfigDemo {
    public static void main(String[] args) throws InterruptedException {
        // Cho 5 luong cung lay instance, ke ca lan khoi tao dau tien.
        GameConfig[] instances = new GameConfig[5];
        Thread[] threads = new Thread[5];
        CountDownLatch start = new CountDownLatch(1);

        for (int i = 0; i < threads.length; i++) {
            final int index = i;
            threads[i] = new Thread(() -> {
                try {
                    start.await();
                    instances[index] = GameConfig.getInstance();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            threads[i].start();
        }
        start.countDown();
        for (Thread thread : threads) {
            thread.join();
        }

        GameConfig config = GameConfig.getInstance();
        for (int i = 0; i < instances.length; i++) {
            boolean same = instances[i] == config;
            System.out.println("Luong " + (i + 1) + " dung cung instance: " + same);
            if (!same) {
                throw new AssertionError("Khong cung instance");
            }
        }

        SaveService saveService = new SaveService();
        ConnectionService connectionService = new ConnectionService();
        System.out.println("\nTruoc cap nhat:");
        saveService.saveGame();
        connectionService.connect();

        ConfigSnapshot oldSnapshot = config.read();
        config.update("Adventure Game", "saves/player1", 5000);
        System.out.println("\nSau cap nhat:");
        saveService.saveGame();
        connectionService.connect();
        if (!config.read().getSavePath().equals("saves/player1")
                || config.read().getTimeoutMillis() != 5000
                || oldSnapshot.getTimeoutMillis() != 3000) {
            throw new AssertionError("Cap nhat hoac snapshot cu bi sai");
        }

        // Doc va cap nhat dong thoi: cac gia tri phai thuoc cung mot snapshot.
        config.update("Game0", "saves/0", 1);
        boolean[] consistent = {true};
        Thread writer = new Thread(() -> {
            for (int i = 1; i <= 10000; i++) {
                config.update("Game" + i, "saves/" + i, i + 1);
            }
        });
        Thread reader = new Thread(() -> {
            for (int i = 0; i < 10000; i++) {
                ConfigSnapshot snapshot = config.read();
                int version = snapshot.getTimeoutMillis() - 1;
                if (!snapshot.getGameName().equals("Game" + version)
                        || !snapshot.getSavePath().equals("saves/" + version)) {
                    consistent[0] = false;
                    break;
                }
            }
        });
        writer.start();
        reader.start();
        writer.join();
        reader.join();
        if (!consistent[0]) {
            throw new AssertionError("Doc phai cau hinh khong nhat quan");
        }
        System.out.println("\nKiem tra doc/cap nhat dong thoi: DAT");
    }
}
