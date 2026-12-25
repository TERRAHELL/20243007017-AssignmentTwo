package com.example.whackamole;

import android.widget.ImageView;

/**
 * Represents a single mole and its display state.
 */
public class Mole {

    private final int index;
    private final ImageView imageView;
    private boolean isVisible;

    public Mole(int index, ImageView imageView) {
        this.index = index;
        this.imageView = imageView;

        setVisible(false);
    }

    public int getIndex() {
        return index;
    }

    public ImageView getImageView() {
        return imageView;
    }

    public boolean isVisible() {
        return isVisible;
    }

    // Change the mole image and update its state.
    public void setVisible(boolean visible) {
        isVisible = visible;

        if (visible) {
            imageView.setImageResource(
                    R.drawable.img_with_mole);

            imageView.setContentDescription(
                    imageView.getContext().getString(
                            R.string.mole_visible));
        } else {
            imageView.setImageResource(
                    R.drawable.img_without_mole);

            imageView.setContentDescription(
                    imageView.getContext().getString(
                            R.string.mole_hole));
        }
    }
}
