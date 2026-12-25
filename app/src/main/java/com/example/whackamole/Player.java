package com.example.whackamole;

import android.graphics.drawable.Drawable;

/**
 * Stores a player's name, avatar and final score.
 */
public class Player {

    private final String playerName;
    private final Drawable playerAvatar;
    private final int playerScore;

    // Resource ID used for saving the avatar.
    private final int avatarResourceId;

    public Player(String name, Drawable avatar, int score) {
        this(name, avatar, score, 0);
    }

    public Player(String name, Drawable avatar,
                  int score, int avatarResourceId) {

        this.playerName = name;
        this.playerAvatar = avatar;
        this.playerScore = score;
        this.avatarResourceId = avatarResourceId;
    }

    public String getPlayerName() {
        return playerName;
    }

    public Drawable getPlayerAvatar() {
        return playerAvatar;
    }

    public int getPlayerScore() {
        return playerScore;
    }

    public int getAvatarResourceId() {
        return avatarResourceId;
    }
}
