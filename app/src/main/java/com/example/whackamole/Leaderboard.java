package com.example.whackamole;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.drawable.Drawable;
import android.util.Log;

import androidx.core.content.ContextCompat;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Comparator;

/**
 * Singleton leaderboard that stores the top five players.
 */
public class Leaderboard {

    private static Leaderboard leaderboardInstance;

    private static final int MAX_LEADERBOARD_SIZE = 5;

    private final ArrayList<Player> leaderboard;

    private static final String PREF_NAME = "leaderboard_data";
    private static final String PREF_KEY = "players";

    private Context applicationContext;
    private SharedPreferences preferences;

    // Private constructor prevents external instantiation.
    private Leaderboard() {
        leaderboard = new ArrayList<>();
    }

    // Return the single shared leaderboard instance.
    public static synchronized Leaderboard getInstance() {

        if (leaderboardInstance == null) {
            leaderboardInstance = new Leaderboard();
        }

        return leaderboardInstance;
    }

    // Initialise local storage once.
    public synchronized void initialize(Context context) {

        if (preferences != null) {
            return;
        }

        applicationContext = context.getApplicationContext();

        preferences = applicationContext.getSharedPreferences(
                PREF_NAME, Context.MODE_PRIVATE);

        loadLeaderboard();
    }

    // Add a player and retain only the top five scores.
    public synchronized void updateLeaderboard(Player newPlayer) {

        leaderboard.add(newPlayer);

        sortAndTrim();

        saveLeaderboard();
    }

    // Sort scores in descending order.
    private void sortAndTrim() {

        leaderboard.sort(
                Comparator.comparingInt(Player::getPlayerScore)
                        .reversed());

        while (leaderboard.size() > MAX_LEADERBOARD_SIZE) {

            leaderboard.remove(leaderboard.size() - 1);
        }
    }

    // Return a copy to protect the internal list.
    public synchronized ArrayList<Player> getLeaderboard() {

        return new ArrayList<>(leaderboard);
    }

    // Save player information as JSON.
    private void saveLeaderboard() {

        if (preferences == null) {
            return;
        }

        JSONArray playersArray = new JSONArray();

        try {

            for (Player player : leaderboard) {

                JSONObject playerObject = new JSONObject();

                int avatarId = player.getAvatarResourceId();

                if (avatarId == 0) {
                    avatarId = R.drawable.img_grey_mole;
                }

                String avatarName = applicationContext
                        .getResources()
                        .getResourceEntryName(avatarId);

                playerObject.put(
                        "name", player.getPlayerName());

                playerObject.put(
                        "score", player.getPlayerScore());

                playerObject.put("avatar", avatarName);

                playersArray.put(playerObject);
            }

            preferences.edit()
                    .putString(PREF_KEY, playersArray.toString())
                    .apply();

        } catch (JSONException e) {

            Log.e("Leaderboard",
                    "Failed to save leaderboard", e);
        }
    }

    // Restore previously saved leaderboard entries.
    private void loadLeaderboard() {

        String savedData = preferences.getString(
                PREF_KEY, "[]");

        leaderboard.clear();

        try {

            JSONArray playersArray = new JSONArray(savedData);

            for (int i = 0; i < playersArray.length(); i++) {

                JSONObject playerObject =
                        playersArray.getJSONObject(i);

                String name = playerObject.optString(
                        "name", "").trim();

                int score = playerObject.optInt("score", 0);

                String avatarName = playerObject.optString(
                        "avatar", "img_grey_mole");

                if (name.isEmpty()) {
                    continue;
                }

                int avatarResourceId = applicationContext
                        .getResources()
                        .getIdentifier(
                                avatarName,
                                "drawable",
                                applicationContext.getPackageName());

                // Use the grey avatar if the resource is missing.
                if (avatarResourceId == 0) {
                    avatarResourceId = R.drawable.img_grey_mole;
                }

                Drawable avatar = ContextCompat.getDrawable(
                        applicationContext, avatarResourceId);

                Player player = new Player(
                        name, avatar, score, avatarResourceId);

                leaderboard.add(player);
            }

            sortAndTrim();

        } catch (JSONException e) {

            Log.e("Leaderboard",
                    "Failed to load leaderboard", e);
        }
    }
}
