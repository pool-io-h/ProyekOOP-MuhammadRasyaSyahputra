package com.rasya.frontend.Factory;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.Pool;
import com.rasya.frontend.Entities.*;
import com.rasya.frontend.Entities.powerup.PowerUp;

public class EntityFactory {

    // Gudang penyimpanan Hostage
    private final Pool<Hostage> hostagePool = new Pool<Hostage>() {
        @Override
        protected Hostage newObject() {
            return new Hostage(); // Hanya dipanggil jika Pool kosong
        }
    };

    // Gudang penyimpanan Enemy
    private final Pool<Enemy> enemyPool = new Pool<Enemy>() {
        @Override
        protected Enemy newObject() {
            return new Enemy();
        }
    };

    private final Pool<Projectile> projectilePool = new Pool<Projectile>() {
        @Override
        protected Projectile newObject() {
            return new Projectile();
        }
    };

    private final Pool<PowerUp> powerUpPool = new Pool<PowerUp>() {
        @Override
        protected PowerUp newObject() {
            return new PowerUp();
        }
    };

    private final Pool<SplitEnemy> splitEnemyPool = new Pool<SplitEnemy>() {
        @Override
        protected SplitEnemy newObject() {
            return new SplitEnemy();
        }
    };

    private final Pool<ChargerEnemy> chargerEnemyPool = new Pool<ChargerEnemy>() {
        @Override
        protected ChargerEnemy newObject() { return new ChargerEnemy(); }
    };

    public Hostage spawnHostage(float x, float y, Texture texture) {
        Hostage h = hostagePool.obtain(); // Ambil dari gudang
        h.init(x, y, texture); // Hidupkan
        return h;
    }

    public Enemy spawnEnemy(float x, float y, float speed, Texture texture) {
        Enemy e = enemyPool.obtain();
        e.init(x, y, speed, texture);
        return e;
    }

    public void freeHostage(Hostage h) {
        hostagePool.free(h); // Kembalikan ke gudang
    }

    public void freeEnemy(Enemy e) {
        enemyPool.free(e);
    }

    public Projectile spawnProjectile(float startX, float startY, float targetX, float targetY, float angleOffset, Texture texture, boolean isPiercing) {
        Projectile p = projectilePool.obtain();
        p.init(startX, startY, targetX, targetY, angleOffset, texture, isPiercing);
        return p;
    }

    public void freeProjectile(Projectile p) {
        projectilePool.free(p);
    }

    public PowerUp spawnPowerUp(float x, float y, Texture texture, String type) {
        PowerUp p = powerUpPool.obtain();
        p.init(x, y, texture, type);
        return p;
    }

    public void freePowerUp(PowerUp p) {
        powerUpPool.free(p);
    }

    // Fungsi untuk melahirkan SplitEnemy
    public SplitEnemy spawnSplitEnemy(float x, float y, float speed, Texture texture) {
        SplitEnemy se = splitEnemyPool.obtain();
        se.init(x, y, speed, texture);
        return se;
    }

    // Fungsi untuk mengembalikan SplitEnemy ke dalam gudang memori
    public void freeSplitEnemy(SplitEnemy se) {
        splitEnemyPool.free(se);
    }

    public ChargerEnemy spawnChargerEnemy(float x, float y, Texture texture) {
        ChargerEnemy ce = chargerEnemyPool.obtain();
        ce.init(x, y, texture);
        return ce;
    }

    // Fungsi memasukkan kembali ke gudang
    public void freeChargerEnemy(ChargerEnemy ce) {
        chargerEnemyPool.free(ce);
    }

}
