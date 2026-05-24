package com.rasya.frontend.Entities.powerup;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Pool.Poolable;

public class PowerUp implements Poolable {
    public float x, y;
    public Rectangle bounds;
    private Texture texture;

    // Properti tipe agar nanti mudah jika ada power-up selain Shotgun
    public String type;

    public PowerUp() {
        bounds = new Rectangle(0, 0, 35, 35);
    }

    public void init(float x, float y, Texture texture, String type) {
        this.x = x;
        this.y = y;
        this.texture = texture;
        this.type = type;
        this.bounds.set(x, y, 35, 35);
    }

    public void draw(SpriteBatch batch) {
        batch.draw(texture, x, y);
    }

    @Override
    public void reset() {
        x = 0; y = 0;
        texture = null;
        type = null;
        bounds.set(0, 0, 0, 0);
    }
}
