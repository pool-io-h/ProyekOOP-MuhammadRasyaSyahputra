package com.rasya.frontend.Entities;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Pool.Poolable;

public class Projectile implements Poolable {
    public float x, y;
    public Rectangle bounds;
    private Texture texture;

    // Vektor kecepatan (arah terbang peluru)
    private final Vector2 velocity = new Vector2();
    private float SPEED = 500f; // Kecepatan peluru

    // --- VARIABEL BARU UNTUK SNIPER MEKANIK ---
    public boolean isPiercing = false; // Status apakah menembus
    public Array<Object> hitEnemies = new Array<>(); // Daftar ID/instance musuh yang sudah tertembus peluru ini

    public Projectile() {
        // Peluru kita buat lebih kecil, misal 15x15 pixel
        bounds = new Rectangle(0, 0, 15, 15);
    }

    public void init(float startX, float startY, float targetX, float targetY, float angleOffset, Texture texture, boolean isPiercing) {
        this.x = startX;
        this.y = startY;
        this.texture = texture;
        this.isPiercing = isPiercing;

        // SESUAIKAN HITBOX BERDASARKAN TIPE
        if (isPiercing) {
            this.SPEED = 4000f; // Peluru sniper jauh lebih cepat melesat
            this.bounds.set(startX, startY, 150, 5); // Bentuk hitbox menjadi garis horizontal panjang (70x5)
        } else {
            this.SPEED = 500f; // Peluru standard/shotgun
            this.bounds.set(startX, startY, 15, 15); // Hitbox kotak (15x15)
        }

        velocity.set(targetX - startX, targetY - startY);
        velocity.nor();
        velocity.rotateDeg(angleOffset);
        velocity.scl(SPEED);
    }

    public void update(float delta) {
        // Gerakkan peluru berdasarkan kecepatan dan waktu
        x += velocity.x * delta;
        y += velocity.y * delta;
        // Update Hitbox. Agar hitbox garis menempel tepat di ujung moncong player:
        if (isPiercing) {
            // Kalkulasi sudut rotasi vektor agar hitbox garis horizontal berputar menghadap kursor
            float angleRad = velocity.angleRad();
            float centerX = x + bounds.width / 2f;
            float centerY = y + bounds.height / 2f;
            // Catatan: LibGDX Rectangle tidak mendukung rotasi.
            // Untuk akurasi penuh kita butuh Polygon, tapi untuk simplifikasi Object Pool,
            // kita gunakan hitbox horizontal statis untuk saat ini.
            bounds.setCenter(x, y);
        } else {
            bounds.set(x, y, 15, 15);
        }
    }

    public void draw(SpriteBatch batch) {
        if (isPiercing) {
            // Gambar peluru garis panjang dengan rotasi menyudut mengikuti vektor kecepatan
            batch.draw(texture, x, y, 0, 2.5f, 150, 5, 1f, 1f, velocity.angleDeg(), 0, 0, texture.getWidth(), texture.getHeight(), false, false);
        } else {
            batch.draw(texture, x, y); // Gambar kotak standard
        }
    }

    @Override
    public void reset() {
        x = 0; y = 0;
        texture = null;
        bounds.set(0, 0, 0, 0);
        velocity.set(0, 0); // Bersihkan kecepatan
    }
}
