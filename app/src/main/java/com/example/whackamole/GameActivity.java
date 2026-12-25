package com.example.whackamole;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class GameActivity extends AppCompatActivity {

    private GameLogic gameLogic;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_game);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.game_root), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom);

                    return insets;
                });

        // Get the timer and score TextViews.
        TextView timerText = findViewById(
                R.id.tv_timer_text);

        TextView scoreText = findViewById(
                R.id.tv_score_text);

        // Store all nine mole ImageViews.
        ArrayList<ImageView> moleViews = new ArrayList<>();

        moleViews.add(findViewById(R.id.iv_without_mole_01));
        moleViews.add(findViewById(R.id.iv_without_mole_02));
        moleViews.add(findViewById(R.id.iv_without_mole_03));

        moleViews.add(findViewById(R.id.iv_without_mole_04));
        moleViews.add(findViewById(R.id.iv_without_mole_05));
        moleViews.add(findViewById(R.id.iv_without_mole_06));

        moleViews.add(findViewById(R.id.iv_without_mole_07));
        moleViews.add(findViewById(R.id.iv_without_mole_08));
        moleViews.add(findViewById(R.id.iv_without_mole_09));

        // Create the game controller.
        gameLogic = new GameLogic(
                this, moleViews, scoreText, timerText);

        gameLogic.setOnGameFinishedListener(
                this::showGameOverDialog);

        // Start the game automatically.
        gameLogic.startGame();
    }

    // Temporary result dialog for gameplay testing.
    private void showGameOverDialog(int finalScore) {

        new AlertDialog.Builder(this)
                .setTitle(R.string.game_over)
                .setMessage(getString(
                        R.string.final_score_message,
                        finalScore))
                .setCancelable(false)
                .setPositiveButton(
                        R.string.return_to_menu,
                        (dialog, which) -> finish())
                .show();
    }

    @Override
    protected void onStop() {
        super.onStop();

        if (gameLogic != null
                && gameLogic.isGameRunning()) {

            gameLogic.stopGame();

            if (!isFinishing()
                    && !isChangingConfigurations()) {

                finish();
            }
        }
    }

    @Override
    protected void onDestroy() {

        if (gameLogic != null) {
            gameLogic.stopGame();
        }

        super.onDestroy();
    }
}
