package slidingTiles.core;

import java.util.function.Consumer;
import javafx.application.Platform;

public class GameTimer {
    private volatile boolean running;
    private volatile boolean paused;
    private int seconds;
    private Consumer<Integer> onTickCallback;
    private Thread timerThread;

    public boolean isRunning() {
        return this.running;
    }

    public boolean isPaused() {
        return this.paused;
    }

    public int getSeconds() {
        return this.seconds;
    }

    public GameTimer(Consumer<Integer> onTickCallback) {
        this.onTickCallback = onTickCallback;
        this.paused = false;
        this.running = false;
        this.seconds = 0;
    }

    public void pause() {
        this.paused = true;
    }

    public void resume() {
        if (this.paused && this.running) { // Only resume if it was running and paused
            this.paused = false;
        }
    }

    public void reset() {
        this.seconds = 0;
        Platform.runLater(() -> {
            if (this.onTickCallback != null) {
                this.onTickCallback.accept(this.seconds);
            }
        });
    }

    public void start() {
        if (this.running && this.timerThread != null && this.timerThread.isAlive()) {
            this.reset();
            this.paused = false; 
            return;
        }
        stopInternal();

        this.running = true;
        this.paused = false;
        this.seconds = 0;
        Platform.runLater(() -> {
            if (this.onTickCallback != null) {
                this.onTickCallback.accept(this.seconds);
            }
        });
        this.timerThread = new Thread(this::runTimerLoop);
        this.timerThread.setDaemon(true);
        this.timerThread.setName("GameTimerThread-" + System.currentTimeMillis());
        this.timerThread.start();
    }

    public void stop() {
        stopInternal();
    }
    
    private void stopInternal() {
        this.running = false;
        this.paused = true; 
        if (this.timerThread != null) {
            this.timerThread.interrupt();
            try {
                this.timerThread.join(150);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            this.timerThread = null;
        }
    }

    private void runTimerLoop() {
        while (this.running) {
            try {
                Thread.sleep(1000);
                if (!this.running) break;

                if (!this.paused) {
                    this.seconds++;
                    Platform.runLater(() -> {
                        if (this.running && this.onTickCallback != null) {
                            this.onTickCallback.accept(this.seconds);
                        }
                    });
                }
            } catch (InterruptedException e) {
                this.running = false;
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    public static String formatTime(int totalSeconds) {
        int hours = totalSeconds / 3600;
        int minutes = (totalSeconds % 3600) / 60;
        int secondsValue = totalSeconds % 60;

        if (hours > 0) {
            return String.format("%02d:%02d:%02d", hours, minutes, secondsValue);
        } else {
            return String.format("%02d:%02d", minutes, secondsValue);
        }
    }
}