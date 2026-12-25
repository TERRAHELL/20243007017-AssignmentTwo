package com.example.whackamole;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class LeaderboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_leaderboard);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.leaderboard_root),
                (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom);

                    return insets;
                });

        displayLeaderboard();
    }

    // Read and display the top five players.
    private void displayLeaderboard() {

        Leaderboard leaderboardInstance =
                Leaderboard.getInstance();

        leaderboardInstance.initialize(this);

        ArrayList<Player> players =
                leaderboardInstance.getLeaderboard();

        // IDs of the five leaderboard rows.
        int[] rowIds = {
                R.id.row_player1,
                R.id.row_player2,
                R.id.row_player3,
                R.id.row_player4,
                R.id.row_player5
        };

        // IDs of the avatar ImageViews.
        int[] avatarIds = {
                R.id.iv_leaderboard_avatar1,
                R.id.iv_leaderboard_avatar2,
                R.id.iv_leaderboard_avatar3,
                R.id.iv_leaderboard_avatar4,
                R.id.iv_leaderboard_avatar5
        };

        // IDs of the player name TextViews.
        int[] nameIds = {
                R.id.tv_leaderboard_name1,
                R.id.tv_leaderboard_name2,
                R.id.tv_leaderboard_name3,
                R.id.tv_leaderboard_name4,
                R.id.tv_leaderboard_name5
        };

        // IDs of the score TextViews.
        int[] scoreIds = {
                R.id.tv_leaderboard_score1,
                R.id.tv_leaderboard_score2,
                R.id.tv_leaderboard_score3,
                R.id.tv_leaderboard_score4,
                R.id.tv_leaderboard_score5
        };

        TextView emptyText = findViewById(
                R.id.tv_leaderboard_empty);

        // Display a message when no scores are available.
        emptyText.setVisibility(
                players.isEmpty() ? View.VISIBLE : View.GONE);

        for (int i = 0; i < rowIds.length; i++) {

            View row = findViewById(rowIds[i]);

            if (i < players.size()) {

                Player player = players.get(i);

                ImageView avatarView =
                        findViewById(avatarIds[i]);

                TextView nameView =
                        findViewById(nameIds[i]);

                TextView scoreView =
                        findViewById(scoreIds[i]);

                // Display the player's avatar.
                avatarView.setImageDrawable(
                        player.getPlayerAvatar());

                // Display the player's name.
                nameView.setText(
                        getString(
                                R.string.leaderboard_player_name,
                                player.getPlayerName()));

                // Display the player's score.
                scoreView.setText(
                        String.valueOf(player.getPlayerScore()));

                row.setVisibility(View.VISIBLE);

            } else {

                // Hide unused leaderboard rows.
                row.setVisibility(View.GONE);
            }
        }
    }
}
