package com.rasya.frontend.Entities;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Pool.Poolable;

public class ChargerEnemy implements Poolable {
    public float x, y;
    public Rectangle bounds;
    private Texture texture;
    public int health;

    // --- STATE MACHINE ---
    public enum State { NORMAL, PREPARING, CHARGING }
    public State state = State.NORMAL;

    private float normalSpeed = 80f;  // Kecepatan normal (lebih lambat dari musuh biasa)
    private float chargeSpeed = 700f; // Kecepatan menyeruduk (sangat cepat)
    private float stateTimer = 0f;
    private float lockedAngle = 0f;

    // Parameter Aturan Serudukan
    private final float CHARGE_RANGE = 300f; // Jarak trigger mulai mengunci
    private final float PREPARE_TIME = 0.8f; // Waktu diam bergetar sebelum menyeruduk
    private final float CHARGE_TIME = 0.6f;  // Durasi melesat

    public ChargerEnemy() {
        bounds = new Rectangle(0, 0, 50, 50);
    }

    public void init(float x, float y, Texture texture) {
        this.x = x;
        this.y = y;
        this.texture = texture;
        this.bounds.set(x, y, 50, 50);
        this.health = 3; // Sesuai permintaan, darah 3
        this.state = State.NORMAL;
        this.stateTimer = 0f;
    }

    public void updateMotion(float delta, float playerX, float playerY) {
        switch(state) {
            case NORMAL:
                // 1. Fase Normal: Maju lambat mengikuti player
                float angle = MathUtils.atan2(playerY - y, playerX - x);
                x += MathUtils.cos(angle) * normalSpeed * delta;
                y += MathUtils.sin(angle) * normalSpeed * delta;

                // Jika jarak dengan player sudah dekat, masuk fase persiapan
                if (Vector2.dst(x, y, playerX, playerY) <= CHARGE_RANGE) {
                    state = State.PREPARING;
                    stateTimer = 0f;
                    lockedAngle = angle; // Kunci sudut tembak / serudukan
                }
                break;

            case PREPARING:
                // 2. Fase Persiapan: Diam di tempat (menunggu sebelum melesat)
                stateTimer += delta;
                if (stateTimer >= PREPARE_TIME) {
                    state = State.CHARGING; // Mulai melesat!
                    stateTimer = 0f;
                }
                break;

            case CHARGING:
                // 3. Fase Serudukan: Melesat lurus tanpa mempedulikan posisi player yang baru
                x += MathUtils.cos(lockedAngle) * chargeSpeed * delta;
                y += MathUtils.sin(lockedAngle) * chargeSpeed * delta;

                stateTimer += delta;
                if (stateTimer >= CHARGE_TIME) {
                    state = State.NORMAL; // Kembali ke fase normal jika sudah selesai melesat
                    stateTimer = 0f;
                }
                break;
        }
        bounds.set(x, y, 50, 50);
    }

    public void draw(SpriteBatch batch) {
        if (state == State.PREPARING) {
            // Efek visual bergetar hebat saat bersiap menyeruduk
            float shakeX = x + MathUtils.random(-3f, 3f);
            float shakeY = y + MathUtils.random(-3f, 3f);
            batch.draw(texture, shakeX, shakeY);
        } else {
            batch.draw(texture, x, y);
        }
    }

    @Override
    public void reset() {
        x = 0; y = 0;
        texture = null;
        bounds.set(0, 0, 0, 0);
        health = 0;
        state = State.NORMAL;
        stateTimer = 0f;
    }
}
