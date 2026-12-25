package com.example.whackamole;

import android.content.Context;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Random;

/**
 * Controls game timing, mole movement and scoring.
 */
public class GameLogic {

    private static final long MOLE_DISPLAY_TIME = 1000L;
    private static final long GAME_DURATION = 30000L;

    private int currentScore;
    private int timeRemaining;

    private int currentMoleIndex = -1;
    private int lastMoleIndex = -1;

    private long gameDeadline;

    private final Handler moleHandler;
    private Runnable moleRunnable;

    private CountDownTimer gameTimer;

    private final Random random;
    private final ArrayList<Mole> moles;

    private final TextView scoreTextView;
    private final TextView timerTextView;

    private boolean isGameRunning;

    private final Context context;

    private OnGameFinishedListener gameFinishedListener;

    public interface OnGameFinishedListener {
        void onGameFinished(int finalScore);
    }

    public GameLogic(Context context,
                     ArrayList<ImageView> moleViews,
                     TextView scoreText,
                     TextView timerText) {

        this.context = context;
        this.scoreTextView = scoreText;
        this.timerTextView = timerText;

        moleHandler = new Handler(Looper.getMainLooper());
        random = new Random();

        moles = new ArrayList<>();

        // Initialise all nine mole objects.
        for (int i = 0; i < moleViews.size(); i++) {

            Mole mole = new Mole(i, moleViews.get(i));

            moles.add(mole);

            mole.getImageView().setOnClickListener(
                    view -> onMoleClicked(mole));
        }
    }

    public void setOnGameFinishedListener(
            OnGameFinishedListener listener) {

        gameFinishedListener = listener;
    }

    // Initialise and start a new game.
    public void startGame() {

        stopGame();

        currentScore = 0;
        timeRemaining = (int) (GAME_DURATION / 1000);

        currentMoleIndex = -1;
        lastMoleIndex = -1;

        isGameRunning = true;

        updateScoreText();
        updateTimerText();

        startTimer();
        startMoleLoop();
    }

    // Start the 30-second countdown.
    public void startTimer() {

        if (!isGameRunning) {
            return;
        }

        if (gameTimer != null) {
            gameTimer.cancel();
        }

        gameDeadline = SystemClock.elapsedRealtime()
                + GAME_DURATION;

        gameTimer = new CountDownTimer(
                GAME_DURATION, 1000L) {

            @Override
            public void onTick(long millisUntilFinished) {

                timeRemaining = (int)
                        ((millisUntilFinished + 999) / 1000);

                updateTimerText();
            }

            @Override
            public void onFinish() {

                finishGame();
            }
        };

        gameTimer.start();
    }

    // Display one random mole every second.
    private void startMoleLoop() {

        moleRunnable = new Runnable() {

            @Override
            public void run() {

                if (!isGameRunning) {
                    return;
                }

                if (SystemClock.elapsedRealtime()
                        >= gameDeadline) {

                    finishGame();
                    return;
                }

                hideMole();

                int nextIndex = chooseNextMoleIndex();

                showMole(nextIndex);

                moleHandler.postDelayed(
                        this, MOLE_DISPLAY_TIME);
            }
        };

        moleHandler.post(moleRunnable);
    }

    // Prevent consecutive moles from appearing in the same hole.
    private int chooseNextMoleIndex() {

        int nextIndex;

        if (lastMoleIndex == -1 || moles.size() == 1) {

            nextIndex = random.nextInt(moles.size());

        } else {

            nextIndex = random.nextInt(moles.size() - 1);

            if (nextIndex >= lastMoleIndex) {
                nextIndex++;
            }
        }

        lastMoleIndex = nextIndex;

        return nextIndex;
    }

    private void stopMoleLoop() {

        if (moleRunnable != null) {

            moleHandler.removeCallbacks(moleRunnable);

            moleRunnable = null;
        }

        hideMole();
    }

    private void showMole(int index) {

        currentMoleIndex = index;

        moles.get(index).setVisible(true);
    }

    private void hideMole() {

        if (currentMoleIndex >= 0
                && currentMoleIndex < moles.size()) {

            moles.get(currentMoleIndex).setVisible(false);
        }

        currentMoleIndex = -1;
    }

    // Validate a mole hit before increasing the score.
    private void onMoleClicked(Mole mole) {

        if (!isGameRunning) {
            return;
        }

        // Prevent scoring after the deadline.
        if (SystemClock.elapsedRealtime() >= gameDeadline) {

            finishGame();
            return;
        }

        if (mole.isVisible()
                && mole.getIndex() == currentMoleIndex) {

            currentScore++;

            updateScoreText();

            // Prevent scoring twice from the same mole.
            hideMole();
        }
    }

    private void updateScoreText() {

        scoreTextView.setText(
                context.getString(
                        R.string.score_format, currentScore));
    }

    private void updateTimerText() {

        timerTextView.setText(
                context.getString(
                        R.string.timer_format, timeRemaining));
    }

    // Finish the game exactly once.
    private void finishGame() {

        if (!isGameRunning) {
            return;
        }

        timeRemaining = 0;

        updateTimerText();

        stopGame();

        if (gameFinishedListener != null) {

            gameFinishedListener.onGameFinished(currentScore);
        }
    }

    // Cancel all scheduled tasks without submitting a score.
    public void stopGame() {

        isGameRunning = false;

        stopMoleLoop();

        if (gameTimer != null) {

            gameTimer.cancel();

            gameTimer = null;
        }
    }

    public boolean isGameRunning() {

        return isGameRunning;
    }
}
