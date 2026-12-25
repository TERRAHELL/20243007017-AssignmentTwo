package com.example.whackamole;

import android.content.Context;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Random;

/**
 * Controls the game timer, mole movement and scoring.
 */
public class GameLogic {

    private static final long MOLE_DISPLAY_TIME = 1000L;
    private static final long GAME_DURATION = 30000L;

    private int currentScore;
    private int timeRemaining;
    private int currentMoleIndex = -1;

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

    // Notify GameActivity when the countdown finishes.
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

        // Create a Mole object for each ImageView.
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
        isGameRunning = true;

        updateScoreText();
        updateTimerText();

        startTimer();
        startMoleLoop();
    }

    // Run a 30-second countdown.
    public void startTimer() {

        if (!isGameRunning) {
            return;
        }

        if (gameTimer != null) {
            gameTimer.cancel();
        }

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

                if (!isGameRunning) {
                    return;
                }

                timeRemaining = 0;
                updateTimerText();

                isGameRunning = false;

                stopMoleLoop();

                gameTimer = null;

                // Send the final score back to GameActivity.
                if (gameFinishedListener != null) {
                    gameFinishedListener.onGameFinished(
                            currentScore);
                }
            }

        };

        gameTimer.start();
    }

    // Display a random mole every second.
    private void startMoleLoop() {

        moleRunnable = new Runnable() {

            @Override
            public void run() {

                if (!isGameRunning) {
                    return;
                }

                hideMole();

                int nextIndex = random.nextInt(moles.size());

                showMole(nextIndex);

                moleHandler.postDelayed(
                        this, MOLE_DISPLAY_TIME);
            }
        };

        moleHandler.post(moleRunnable);
    }

    // Stop scheduled mole updates.
    private void stopMoleLoop() {

        if (moleRunnable != null) {
            moleHandler.removeCallbacks(moleRunnable);
            moleRunnable = null;
        }

        hideMole();
    }

    // Display the mole at the selected position.
    private void showMole(int index) {

        currentMoleIndex = index;

        moles.get(index).setVisible(true);
    }

    // Hide the currently active mole.
    private void hideMole() {

        if (currentMoleIndex >= 0
                && currentMoleIndex < moles.size()) {

            moles.get(currentMoleIndex).setVisible(false);
        }

        currentMoleIndex = -1;
    }

    // Only a visible mole can increase the score.
    private void onMoleClicked(Mole mole) {

        if (isGameRunning
                && mole.isVisible()
                && mole.getIndex() == currentMoleIndex) {

            currentScore++;

            updateScoreText();

            // Prevent repeated scoring from the same mole.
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

    // Stop all game tasks when the activity is closed.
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
