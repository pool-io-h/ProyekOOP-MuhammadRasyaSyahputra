package com.rasya.frontend.Entities;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Pool.Poolable;

public class Hostage implements Poolable {
    public float x, y;
    public Rectangle bounds;
    private Texture texture;

    // --- VARIABEL BARU UNTUK MEKANIK ESKORT ---
    public boolean isFollowing = false;
    private final float SPEED = 240f; // Sedikit lebih lambat dari player (300) agar membentuk barisan trailing
    private final float MIN_DISTANCE = 55f; // Jarak aman agar tidak menembus player (ukuran player 50)

    public Hostage() {
        bounds = new Rectangle(0, 0, 50, 50);
    }

    public void init(float x, float y, Texture texture) {
        this.x = x;
        this.y = y;
        this.texture = texture;
        this.bounds.set(x, y, 50, 50);
        this.isFollowing = false; // Reset status saat lahir dari pool
    }

    // Fungsi update untuk mengejar player jika sudah disentuh
    public void update(float delta, float targetX, float targetY) {
        if (!isFollowing) return;

        // Hitung jarak antara posisi Hostage saat ini dengan Player
        float distance = Vector2.dst(x, y, targetX, targetY);

        // Hanya bergerak maju jika jaraknya lebih besar dari batas minimal
        if (distance > MIN_DISTANCE) {
            float angle = MathUtils.atan2(targetY - y, targetX - x);
            x += MathUtils.cos(angle) * SPEED * delta;
            y += MathUtils.sin(angle) * SPEED * delta;
            bounds.set(x, y, 50, 50);
        }
    }

    public void draw(SpriteBatch batch) {
        batch.draw(texture, x, y);
    }

    @Override
    public void reset() {
        x = 0; y = 0;
        texture = null;
        bounds.set(0, 0, 0, 0);
        isFollowing = false;
    }
}
