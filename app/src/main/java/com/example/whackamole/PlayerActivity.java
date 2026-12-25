
package com.example.whackamole;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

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
    }

    // Validate and submit player information.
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

        Drawable playerAvatar = ContextCompat.getDrawable(
                getApplicationContext(), avatarResource);

        // Create a new Player object.
        Player newPlayer = new Player(
                playerName,
                playerAvatar,
                finalScore,
                avatarResource);

        // Update and save the leaderboard.
        leaderboardInstance.updateLeaderboard(newPlayer);

        scoreSubmitted = true;
        view.setEnabled(false);

        // Open the leaderboard screen.
        Intent intent = new Intent(
                PlayerActivity.this,
                LeaderboardActivity.class);

        startActivity(intent);

        // Prevent returning to the submitted player screen.
        finish();
    }

    // Map the selected colour to its drawable resource.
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
}
