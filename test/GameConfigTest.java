import java.util.concurrent.CountDownLatch;
import org.junit.Test;
import static org.junit.Assert.*;

// Eclipse: Run As > JUnit Test (JUnit 4).
public class GameConfigTest {
    @Test(timeout = 10000)
    public void testConcurrentAccess() throws InterruptedException {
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
        for (GameConfig instance : instances) {
            assertSame("Cac luong phai dung cung instance", GameConfig.getInstance(), instance);
        }
    }

    @Test
    public void testReadAndUpdate() {
        GameConfig config = GameConfig.getInstance();
        config.update("Game A", "saves/a", 3000);
        ConfigSnapshot old = config.read();
        assertEquals("Game A", old.getGameName());
        assertEquals("saves/a", old.getSavePath());
        assertEquals(3000, old.getTimeoutMillis());

        config.update("Game B", "saves/b", 5000);
        ConfigSnapshot current = config.read();
        assertEquals("Game B", current.getGameName());
        assertEquals("saves/b", current.getSavePath());
        assertEquals(5000, current.getTimeoutMillis());
        assertEquals("Game A", old.getGameName());
        assertEquals("saves/a", old.getSavePath());
        assertEquals(3000, old.getTimeoutMillis());
    }

    @Test
    public void testInvalidUpdate() {
        GameConfig config = GameConfig.getInstance();
        config.update("Game A", "saves/a", 3000);
        ConfigSnapshot before = config.read();
        try {
            config.update("Game C", "saves/c", 0);
            fail("Phai tu choi timeout bang 0");
        } catch (IllegalArgumentException expected) {
            assertSame("Cau hinh phai giu nguyen", before, config.read());
        }
    }

    @Test(timeout = 10000)
    public void testConcurrentReadAndUpdate() throws InterruptedException {
        GameConfig config = GameConfig.getInstance();
        config.update("Game0", "saves/0", 1);
        Thread[] threads = new Thread[5];
        Throwable[] errors = new Throwable[5];
        CountDownLatch start = new CountDownLatch(1);

        // Hai luong ghi va ba luong doc cung duoc mo cong bat dau.
        for (int i = 0; i < threads.length; i++) {
            final int index = i;
            threads[i] = new Thread(() -> {
                try {
                    start.await();
                    for (int j = 1; j <= 1000; j++) {
                        if (index < 2) {
                            int version = index * 1000 + j;
                            config.update("Game" + version, "saves/" + version, version + 1);
                        } else {
                            ConfigSnapshot snapshot = config.read();
                            int version = snapshot.getTimeoutMillis() - 1;
                            assertEquals("Game" + version, snapshot.getGameName());
                            assertEquals("saves/" + version, snapshot.getSavePath());
                        }
                    }
                } catch (Throwable error) {
                    errors[index] = error;
                }
            });
            threads[i].start();
        }
        start.countDown();
        for (Thread thread : threads) {
            thread.join();
        }
        for (Throwable error : errors) {
            if (error != null) {
                throw new AssertionError("FAIL: Doc/cap nhat dong thoi", error);
            }
        }
    }
}
