package com.studydesk.service;

/**
 * A small, dependency-free countdown timer for the Pomodoro tab.
 *
 * <p>The timer runs on a daemon thread. Every {@code start(...)} call gets a
 * new generation number; an old worker therefore cannot overwrite the state of
 * a newer timer. Pausing simply stops decrementing while the worker sleeps.</p>
 */
public class FocusTimerService {
    public enum State {
        IDLE, RUNNING, PAUSED
    }

    public enum Mode {
        FOCUS, BREAK
    }

    public interface Listener {
        void onTick(int remainingSeconds);

        void onStateChanged(State state);

        /**
         * Called once when the countdown reaches zero. The callback runs on the
         * timer thread, so Swing callers must switch to the EDT.
         */
        void onFinished(Mode mode, int plannedMinutes);
    }

    private final Listener listener;
    private final Object lock = new Object();

    private volatile State state = State.IDLE;
    private volatile Mode mode = Mode.FOCUS;
    private volatile int remainingSeconds;
    private volatile int plannedMinutes;
    private volatile int generation;
    private Thread worker;

    public FocusTimerService(Listener listener) {
        this.listener = listener;
    }

    public void start(Mode mode, int minutes) {
        if (minutes <= 0) {
            throw new IllegalArgumentException("计时分钟数必须大于 0");
        }
        synchronized (lock) {
            stopInternal();
            this.mode = mode;
            this.plannedMinutes = minutes;
            this.remainingSeconds = minutes * 60;
            final int currentGeneration = ++generation;
            this.state = State.RUNNING;
            this.worker = new Thread(
                    () -> runLoop(currentGeneration), "studydesk-pomodoro-timer");
            this.worker.setDaemon(true);
            this.worker.start();
        }
        listener.onStateChanged(State.RUNNING);
        listener.onTick(remainingSeconds);
    }

    public void pause() {
        synchronized (lock) {
            if (state == State.RUNNING) {
                state = State.PAUSED;
                listener.onStateChanged(State.PAUSED);
            }
        }
    }

    public void resume() {
        synchronized (lock) {
            if (state == State.PAUSED) {
                state = State.RUNNING;
                listener.onStateChanged(State.RUNNING);
            }
        }
    }

    /**
     * Stops the countdown and clears the display.
     */
    public void reset() {
        synchronized (lock) {
            stopInternal();
            remainingSeconds = 0;
            plannedMinutes = 0;
        }
        listener.onStateChanged(State.IDLE);
        listener.onTick(0);
    }

    public void stop() {
        boolean wasActive;
        synchronized (lock) {
            wasActive = state != State.IDLE;
            stopInternal();
        }
        if (wasActive) {
            listener.onStateChanged(State.IDLE);
        }
    }

    private void stopInternal() {
        generation++;
        state = State.IDLE;
        Thread currentWorker = worker;
        worker = null;
        if (currentWorker != null) {
            currentWorker.interrupt();
        }
    }

    private void runLoop(int currentGeneration) {
        while (generation == currentGeneration && remainingSeconds > 0) {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                return;
            }
            if (generation != currentGeneration) {
                return;
            }
            if (state == State.RUNNING) {
                remainingSeconds--;
                listener.onTick(remainingSeconds);
            }
        }

        if (generation == currentGeneration && remainingSeconds <= 0) {
            state = State.IDLE;
            listener.onStateChanged(State.IDLE);
            listener.onFinished(mode, plannedMinutes);
        }
    }

    public State getState() {
        return state;
    }

    public Mode getMode() {
        return mode;
    }

    public int getRemainingSeconds() {
        return remainingSeconds;
    }

    public int getPlannedMinutes() {
        return plannedMinutes;
    }

    public double getProgress() {
        int planned = plannedMinutes * 60;
        if (planned <= 0) {
            return 0.0;
        }
        return Math.min(1.0, Math.max(0.0, 1.0 - (remainingSeconds / (double) planned)));
    }
}
