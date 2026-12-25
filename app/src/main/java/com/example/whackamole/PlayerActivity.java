package com.example.whackamole;

import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class PlayerActivity extends AppCompatActivity {

    public static final String EXTRA_FINAL_SCORE = "final_score";

    private TextView tv_playerscore;
    private EditText et_playername;
    private RadioGroup rg_avatar;

    private int finalScore;

    private Leaderboard leaderboardInstance;

    private boolean scoreSubmitted;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_player);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.player_root), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom);

                    return insets;
                });

        tv_playerscore = findViewById(R.id.tv_playerscore);
        et_playername = findViewById(R.id.et_playername);
        rg_avatar = findViewById(R.id.rg_avatar);

        // Receive the final score.
        finalScore = getIntent().getIntExtra(
                EXTRA_FINAL_SCORE, 0);

        tv_playerscore.setText(
                getString(R.string.score_format, finalScore));

        // Obtain the shared leaderboard instance.
        leaderboardInstance = Leaderboard.getInstance();

        leaderboardInstance.initialize(this);

        findViewById(R.id.player_root).requestFocus();

        // Prevent duplicate submissions after recreation.
        if (savedInstanceState != null) {

            scoreSubmitted = savedInstanceState.getBoolean(
                    "score_submitted", false);

            if (scoreSubmitted) {

                findViewById(R.id.btn_submit)
                        .setEnabled(false);

                showLeaderboardPreview();
            }
        }
    }

    // Validate and submit the player information.
    public void onclickSubmit(View view) {

        if (scoreSubmitted) {
            return;
        }

        String playerName = et_playername.getText()
                .toString().trim();

        if (playerName.isEmpty()) {

            et_playername.setError(
                    getString(R.string.name_required));

            return;
        }

        int avatarResource = getSelectedAvatarResource();

        if (avatarResource == 0) {

            Toast.makeText(
                    this,
                    R.string.avatar_required,
                    Toast.LENGTH_SHORT).show();

            return;
        }

        // Convert the resource ID to a Drawable.
        Drawable playerAvatar = ContextCompat.getDrawable(
                getApplicationContext(), avatarResource);

        // Create a Player object.
        Player newPlayer = new Player(
                playerName,
                playerAvatar,
                finalScore,
                avatarResource);

        // Add the player to the shared leaderboard.
        leaderboardInstance.updateLeaderboard(newPlayer);

        scoreSubmitted = true;

        view.setEnabled(false);

        // Temporary leaderboard preview.
        showLeaderboardPreview();
    }

    private int getSelectedAvatarResource() {

        int selectedId = rg_avatar.getCheckedRadioButtonId();

        if (selectedId == R.id.rb_grey) {
            return R.drawable.img_grey_mole;

        } else if (selectedId == R.id.rb_blue) {
            return R.drawable.img_blue_mole;

        } else if (selectedId == R.id.rb_orange) {
            return R.drawable.img_orange_mole;

        } else if (selectedId == R.id.rb_green) {
            return R.drawable.img_green_mole;

        } else if (selectedId == R.id.rb_purple) {
            return R.drawable.img_purple_mole;

        } else if (selectedId == R.id.rb_pink) {
            return R.drawable.img_pink_mole;
        }

        return 0;
    }

    // Temporary dialog for testing leaderboard data.
    private void showLeaderboardPreview() {

        ArrayList<Player> players =
                leaderboardInstance.getLeaderboard();

        StringBuilder result = new StringBuilder();

        for (int i = 0; i < players.size(); i++) {

            Player player = players.get(i);

            result.append(i + 1)
                    .append(". ")
                    .append(getString(
                            R.string.leaderboard_entry,
                            player.getPlayerName(),
                            player.getPlayerScore()))
                    .append("\n");
        }

        String message = players.isEmpty()
                ? getString(R.string.leaderboard_empty)
                : result.toString();

        new AlertDialog.Builder(this)
                .setTitle(R.string.leaderboard)
                .setMessage(message)
                .setCancelable(false)
                .setPositiveButton(
                        R.string.return_to_menu,
                        (dialog, which) -> finish())
                .show();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {

        outState.putBoolean(
                "score_submitted", scoreSubmitted);

        super.onSaveInstanceState(outState);
    }
}
