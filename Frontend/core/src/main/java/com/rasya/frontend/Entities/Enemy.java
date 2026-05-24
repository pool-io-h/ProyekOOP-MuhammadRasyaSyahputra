package com.rasya.frontend.Entities;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Pool.Poolable;

public class Enemy implements Poolable {
    public float x, y;
    public Rectangle bounds;
    private float speed;
    private Texture texture;
    public int health;

    public Enemy() {
        bounds = new Rectangle(0, 0, 50, 50);
    }

    public void init(float x, float y, float speed, Texture texture) {
        this.x = x;
        this.y = y;
        this.speed = speed;
        this.texture = texture;
        this.health = 3;
        this.bounds.set(x, y, 50, 50);
    }

    // Logika pengejaran kini dipindah ke dalam model Enemy
    public void updateMotion(float delta, float targetX, float targetY) {
        float angle = MathUtils.atan2(targetY - y, targetX - x);
        x += MathUtils.cos(angle) * speed * delta;
        y += MathUtils.sin(angle) * speed * delta;
        bounds.set(x, y, 50, 50);
    }

    public void draw(SpriteBatch batch) {
        batch.draw(texture, x, y);
    }

    @Override
    public void reset() {
        x = 0;
        y = 0;
        speed = 0;
        texture = null;
        bounds.set(0, 0, 0, 0);
    }
}
