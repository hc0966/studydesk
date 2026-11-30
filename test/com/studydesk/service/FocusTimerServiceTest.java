package com.studydesk.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FocusTimerServiceTest {
    private FocusTimerService timer;
    private final List<FocusTimerService.State> states = new ArrayList<>();

    @BeforeEach
    void setUp() {
        timer = new FocusTimerService(new FocusTimerService.Listener() {
            @Override
            public void onTick(int remainingSeconds) {
                // Not needed for the state transitions under test.
            }

            @Override
            public void onStateChanged(FocusTimerService.State state) {
                states.add(state);
            }

            @Override
            public void onFinished(FocusTimerService.Mode mode, int plannedMinutes) {
                // The UI handles this; the unit test only checks state.
            }
        });
    }

    @AfterEach
    void tearDown() {
        timer.stop();
    }

    @Test
    void startPauseResumeAndReset() {
        timer.start(FocusTimerService.Mode.FOCUS, 1);
        assertEquals(FocusTimerService.State.RUNNING, timer.getState());
        assertEquals(60, timer.getRemainingSeconds());
        assertEquals(1, timer.getPlannedMinutes());
        assertEquals(0.0, timer.getProgress(), 0.0001);

        timer.pause();
        assertEquals(FocusTimerService.State.PAUSED, timer.getState());
        timer.resume();
        assertEquals(FocusTimerService.State.RUNNING, timer.getState());

        timer.reset();
        assertEquals(FocusTimerService.State.IDLE, timer.getState());
        assertEquals(0, timer.getRemainingSeconds());
        assertEquals(0, timer.getPlannedMinutes());
        assertEquals(0.0, timer.getProgress(), 0.0001);
    }

    @Test
    void startRejectsNonPositiveMinutes() {
        assertThrows(IllegalArgumentException.class,
                () -> timer.start(FocusTimerService.Mode.FOCUS, 0));
        assertThrows(IllegalArgumentException.class,
                () -> timer.start(FocusTimerService.Mode.BREAK, -5));
    }

    @Test
    void resetIsIdempotent() {
        timer.reset();
        timer.reset();
        assertEquals(FocusTimerService.State.IDLE, timer.getState());
        assertEquals(0, timer.getRemainingSeconds());
    }
}
