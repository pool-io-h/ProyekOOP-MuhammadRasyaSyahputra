package com.rasya.frontend;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Array;
import com.rasya.frontend.Entities.*;
import com.rasya.frontend.Entities.powerup.PowerUp;
import com.rasya.frontend.Factory.EntityFactory;
import com.rasya.frontend.Strategies.GameModeStrategy;

public class GameScreen extends ScreenAdapter {

    private SpriteBatch batch;
    private BitmapFont font;
    private OrthographicCamera camera;

    private EntityFactory factory;
    private Texture hostageTexture, enemyTexture, projectileTexture;

    // --- VARIABEL ANCAMAN BULLET HELL ---
    private Texture enemyProjectileTexture;
    private Array<Projectile> enemyProjectiles;

    private Array<SplitEnemy> activeSplitEnemies;
    private Texture splitEnemyTexture;

    // --- VARIABEL POWERUP (SHOTGUN & SNIPER) ---
    private Texture powerUpTexture;
    private Texture sniperPickupTexture;
    private Texture sniperShotTexture;

    private int shotgunAmmo = 0;
    private int sniperAmmo = 0;

    // --- VARIABEL SENJATA ---
    private final float FIRE_RATE = 0.15f;
    private float fireTimer = 0f;

    private final float FIRE_RATE_SNIPER = 1.2f;
    private float fireTimerSniper = 0f;

    // --- STATUS PLAYER & GAME ---
    private float playerX, playerY;
    private Rectangle playerBounds;
    private final float PLAYER_SPEED = 300f;
    private float playerRotation = 0f;

    private final float WORLD_WIDTH = 2000f;
    private final float WORLD_HEIGHT = 2000f;

    private Array<Hostage> activeHostages;
    private Array<Enemy> activeEnemies;
    private Array<Projectile> activeProjectiles;
    private Array<PowerUp> activePowerUps;

    private int playerHealth;
    private int score = 0;
    private boolean isGameOver = false;
    private GameModeStrategy modeStrategy;

    // --- VARIABEL RAMP-UP (ESKALASI) ---
    private float survivalTimer = 0f;
    private int currentRampUpLevel = 0;

    // --- VARIABEL STATUS INVINCIBILITY ---
    private float invincibilityTimer = 0f;
    private final float INVINCIBILITY_DURATION = 1.0f;
    private float blinkTimer = 0f;
    private final float BLINK_INTERVAL = 0.1f;
    private boolean isVisible = true;

    // --- VARIABEL TOMBOL CONTINUE (MAIN LAGI) ---
    private Texture btnContinueTexture;
    private Rectangle boundsContinue;

    // --- VARIABEL TEKSTUR KAPAL ---
    private Texture shipTextureFull;
    private Texture shipTextureSlightDamage;
    private Texture shipTextureDamaged;
    private Texture shipTextureVeryDamaged;

    // --- VARIABEL EXTRACTION SPOT ---
    private Texture extractionTexture;
    private Rectangle extractionBounds;
    private final float EXTRACTION_X = 200f;
    private final float EXTRACTION_Y = 200f;
    private final float EXTRACTION_SIZE = 120f;

    private Texture chargerEnemyTexture;
    private Array<ChargerEnemy> activeChargerEnemies;

    private final Vector3 mousePosHelper = new Vector3();

    public GameScreen(GameModeStrategy strategy) {
        this.modeStrategy = strategy;

        batch = new SpriteBatch();
        font = new BitmapFont();
        font.getData().setScale(2f);

        camera = new OrthographicCamera();
        camera.setToOrtho(false, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());

        factory = new EntityFactory();
        activeHostages = new Array<>();
        activeEnemies = new Array<>();
        activeProjectiles = new Array<>();
        activePowerUps = new Array<>();
        activeSplitEnemies = new Array<>();
        enemyProjectiles = new Array<>();
        activeChargerEnemies = new Array<>();
        chargerEnemyTexture = createColorTexture(Color.BROWN, 50, 50);

        // Generate Tekstur Kapal
        String basePath = "Foozle_2DS0011_Void_MainShip/Main Ship/Main Ship - Bases/PNGs/";
        shipTextureFull = new Texture(Gdx.files.internal(basePath + "Main Ship - Base - Full health.png"));
        shipTextureSlightDamage = new Texture(Gdx.files.internal(basePath + "Main Ship - Base - Slight damage.png"));
        shipTextureDamaged = new Texture(Gdx.files.internal(basePath + "Main Ship - Base - Damaged.png"));
        shipTextureVeryDamaged = new Texture(Gdx.files.internal(basePath + "Main Ship - Base - Very damaged.png"));

        // Generate Tekstur Entitas
        hostageTexture = createColorTexture(Color.GREEN, 50, 50);
        enemyTexture = createColorTexture(Color.RED, 50, 50);
        splitEnemyTexture = createColorTexture(Color.VIOLET, 50, 50);

        // Generate Tekstur Senjata & Peluru
        projectileTexture = createColorTexture(Color.YELLOW, 15, 15); // Peluru Standard
        enemyProjectileTexture = createColorTexture(Color.WHITE, 15, 15); // Peluru Bullet Hell
        powerUpTexture = createColorTexture(Color.MAGENTA, 35, 35); // Kotak Shotgun
        sniperPickupTexture = createColorTexture(Color.BLUE, 35, 35); // Kotak Sniper
        sniperShotTexture = createColorTexture(Color.YELLOW, 70, 5); // Garis Peluru Sniper

        // Buat Tekstur Tombol Continue (Hijau)
        btnContinueTexture = createColorTexture(Color.GREEN, 220, 50);
        boundsContinue = new Rectangle(Gdx.graphics.getWidth() / 2f - 110, Gdx.graphics.getHeight() / 2f - 80, 220, 50);

        extractionTexture = createColorTexture(Color.ORANGE, (int)EXTRACTION_SIZE, (int)EXTRACTION_SIZE);
        extractionBounds = new Rectangle(EXTRACTION_X, EXTRACTION_Y, EXTRACTION_SIZE, EXTRACTION_SIZE);

        playerBounds = new Rectangle(0, 0, 50, 50);

        initGameWorld();
    }

    private void initGameWorld() {
        // Reset posisi player ke tengah peta
        playerX = WORLD_WIDTH / 2f - 25;
        playerY = WORLD_HEIGHT / 2f - 25;
        playerBounds.set(playerX, playerY, 50, 50);

        // Konfigurasi awal berdasarkan Strategy Pattern aktif
        this.playerHealth = modeStrategy.getInitialPlayerHealth();

        spawnRandomPowerUp();
        for (int i = 0; i < modeStrategy.getInitialHostageCount(); i++) spawnRandomHostage();
        for (int i = 0; i < 5; i++) spawnRandomEnemy();
        for (int i = 0; i < 2; i++) spawnRandomSplitEnemy();
        for (int i = 0; i < 2; i++) spawnRandomChargerEnemy(); // Spawn 2 Charger di awal
    }

    private void resetGame() {
        score = 0;
        isGameOver = false;
        survivalTimer = 0f;
        currentRampUpLevel = 0;
        shotgunAmmo = 0;
        sniperAmmo = 0;
        fireTimer = 0f;
        fireTimerSniper = 0f;
        invincibilityTimer = 0f;
        blinkTimer = 0f;

        // Bersihkan memori Pool
        for (Hostage h : activeHostages) factory.freeHostage(h);
        for (Enemy e : activeEnemies) factory.freeEnemy(e);
        for (SplitEnemy se : activeSplitEnemies) factory.freeSplitEnemy(se);
        for (Projectile p : activeProjectiles) factory.freeProjectile(p);
        for (Projectile p : enemyProjectiles) factory.freeProjectile(p);
        for (PowerUp p : activePowerUps) factory.freePowerUp(p);

        activeHostages.clear();
        activeEnemies.clear();
        activeSplitEnemies.clear();
        activeProjectiles.clear();
        enemyProjectiles.clear();
        activePowerUps.clear();
        activeChargerEnemies.clear();

        initGameWorld();
    }

    private Texture createColorTexture(Color color, int width, int height) {
        Pixmap pixmap = new Pixmap(width, height, Pixmap.Format.RGBA8888);
        pixmap.setColor(color);
        pixmap.fill();
        Texture tex = new Texture(pixmap);
        pixmap.dispose();
        return tex;
    }

    private void spawnRandomHostage() {
        float x = com.badlogic.gdx.math.MathUtils.random(0, WORLD_WIDTH - 50);
        float y = com.badlogic.gdx.math.MathUtils.random(0, WORLD_HEIGHT - 50);
        activeHostages.add(factory.spawnHostage(x, y, hostageTexture));
    }

    private void spawnRandomEnemy() {
        float x, y;
        do {
            x = com.badlogic.gdx.math.MathUtils.random(0, WORLD_WIDTH - 50);
            y = com.badlogic.gdx.math.MathUtils.random(0, WORLD_HEIGHT - 50);
        } while (com.badlogic.gdx.math.Vector2.dst(x, y, playerX, playerY) < 200f);

        float calculatedSpeed = 120f * modeStrategy.getEnemySpeedModifier();
        Enemy e = factory.spawnEnemy(x, y, calculatedSpeed, enemyTexture);
        activeEnemies.add(e);
    }

    private void spawnRandomPowerUp() {
        float x = com.badlogic.gdx.math.MathUtils.random(50, WORLD_WIDTH - 50);
        float y = com.badlogic.gdx.math.MathUtils.random(50, WORLD_HEIGHT - 50);

        if (com.badlogic.gdx.math.MathUtils.randomBoolean()) {
            activePowerUps.add(factory.spawnPowerUp(x, y, powerUpTexture, "SHOTGUN"));
        } else {
            activePowerUps.add(factory.spawnPowerUp(x, y, sniperPickupTexture, "SNIPER"));
        }
    }

    private void spawnRandomSplitEnemy() {
        float x, y;
        do {
            x = com.badlogic.gdx.math.MathUtils.random(0, WORLD_WIDTH - 50);
            y = com.badlogic.gdx.math.MathUtils.random(0, WORLD_HEIGHT - 50);
        } while (com.badlogic.gdx.math.Vector2.dst(x, y, playerX, playerY) < 250f);

        float calculatedSpeed = 100f * modeStrategy.getEnemySpeedModifier();
        SplitEnemy se = factory.spawnSplitEnemy(x, y, calculatedSpeed, splitEnemyTexture);
        activeSplitEnemies.add(se);
    }

    private void spawnRandomChargerEnemy() {
        float x, y;
        do {
            x = com.badlogic.gdx.math.MathUtils.random(0, WORLD_WIDTH - 50);
            y = com.badlogic.gdx.math.MathUtils.random(0, WORLD_HEIGHT - 50);
        } while (com.badlogic.gdx.math.Vector2.dst(x, y, playerX, playerY) < 350f);

        ChargerEnemy ce = factory.spawnChargerEnemy(x, y, chargerEnemyTexture);
        activeChargerEnemies.add(ce);
    }

    @Override
    public void render(float delta) {
        if (isGameOver) {
            if (Gdx.input.justTouched()) {
                float mouseX = Gdx.input.getX();
                float mouseY = Gdx.graphics.getHeight() - Gdx.input.getY();
                if (boundsContinue.contains(mouseX, mouseY)) {
                    resetGame();
                }
            }
        } else {
            updateMotion(delta);
        }

        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        camera.position.set(playerX + 25, playerY + 25, 0);
        camera.update();
        batch.setProjectionMatrix(camera.combined);

        batch.begin();
        batch.draw(extractionTexture, EXTRACTION_X, EXTRACTION_Y, EXTRACTION_SIZE, EXTRACTION_SIZE);

        for (PowerUp p : activePowerUps) p.draw(batch);
        for (Hostage h : activeHostages) h.draw(batch);
        for (Projectile p : activeProjectiles) p.draw(batch);
        for (Projectile p : enemyProjectiles) p.draw(batch);
        for (Enemy e : activeEnemies) e.draw(batch);
        for (SplitEnemy se : activeSplitEnemies) se.draw(batch);
        // Masukkan ke dalam batch.begin() milik Dunia Game
        for (ChargerEnemy ce : activeChargerEnemies) ce.draw(batch);

        Texture currentShipTexture;
        if (playerHealth >= 4) currentShipTexture = shipTextureFull;
        else if (playerHealth == 3) currentShipTexture = shipTextureSlightDamage;
        else if (playerHealth == 2) currentShipTexture = shipTextureDamaged;
        else currentShipTexture = shipTextureVeryDamaged;

        if (invincibilityTimer > 0 && !isVisible) {
            batch.setColor(1, 1, 1, 0.5f);
        } else {
            batch.setColor(1, 1, 1, 1f);
        }

        batch.draw(currentShipTexture, playerX, playerY, 25, 25, 50, 50, 1f, 1f, playerRotation - 90f, 0, 0, currentShipTexture.getWidth(), currentShipTexture.getHeight(), false, false);
        batch.setColor(1, 1, 1, 1f);
        batch.end();

        // --- HUD / UI STATIS ---
        com.badlogic.gdx.math.Matrix4 uiMatrix = new com.badlogic.gdx.math.Matrix4();
        uiMatrix.setToOrtho2D(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        batch.setProjectionMatrix(uiMatrix);

        batch.begin();
        int minutes = (int) (survivalTimer / 60);
        int seconds = (int) (survivalTimer % 60);
        String timeString = String.format("%02d:%02d", minutes, seconds);

        String hudText = "WAKTU: " + timeString + "  |  WAVE: " + currentRampUpLevel + "  |  Skor: " + score + "  |  HP: " + playerHealth + "  |  MODE: " + modeStrategy.getModeName();
        if (sniperAmmo > 0) hudText += "  |  SNIPER: " + sniperAmmo;
        if (shotgunAmmo > 0) hudText += "  |  SHOTGUN: " + shotgunAmmo;

        font.draw(batch, hudText, 20, Gdx.graphics.getHeight() - 20);

        if (isGameOver) {
            font.setColor(Color.RED);
            font.draw(batch, "GAME OVER - Waktu Bertahan: " + timeString, Gdx.graphics.getWidth() / 2f - 180, Gdx.graphics.getHeight() / 2f + 50);

            batch.draw(btnContinueTexture, boundsContinue.x, boundsContinue.y);
            font.setColor(Color.WHITE);
            font.draw(batch, "MAIN LAGI", boundsContinue.x + 45, boundsContinue.y + 35);
        }
        batch.end();
    }

    private void updateMotion(float delta) {
        // --- LOGIKA RAMP-UP BERBASIS WAKTU ---
        survivalTimer += delta;
        float interval = modeStrategy.getRampUpInterval();

        if (survivalTimer >= (currentRampUpLevel + 1) * interval) {
            currentRampUpLevel++;
            spawnRandomEnemy();
            if (currentRampUpLevel % 2 == 0) spawnRandomSplitEnemy();
            if (currentRampUpLevel % 3 == 0) spawnRandomChargerEnemy();
        }

        // --- UPDATE TIMER INVINCIBILITY ---
        if (invincibilityTimer > 0) {
            invincibilityTimer -= delta;
            if (invincibilityTimer < 0) invincibilityTimer = 0;
        }
        blinkTimer += delta;
        if (blinkTimer >= BLINK_INTERVAL) {
            isVisible = !isVisible;
            blinkTimer = 0f;
        }

        // --- PERGERAKAN PLAYER ---
        if (Gdx.input.isKeyPressed(Input.Keys.W)) playerY += PLAYER_SPEED * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.S)) playerY -= PLAYER_SPEED * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.A)) playerX -= PLAYER_SPEED * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.D)) playerX += PLAYER_SPEED * delta;

        playerX = com.badlogic.gdx.math.MathUtils.clamp(playerX, 0, WORLD_WIDTH - 50);
        playerY = com.badlogic.gdx.math.MathUtils.clamp(playerY, 0, WORLD_HEIGHT - 50);
        playerBounds.set(playerX, playerY, 50, 50);

        // --- ROTASI KAPAL MENGHADAP MOUSE ---
        mousePosHelper.set(Gdx.input.getX(), Gdx.input.getY(), 0);
        camera.unproject(mousePosHelper);
        playerRotation = com.badlogic.gdx.math.MathUtils.atan2(mousePosHelper.y - (playerY + 25), mousePosHelper.x - (playerX + 25)) * com.badlogic.gdx.math.MathUtils.radiansToDegrees;

        // --- LOGIKA MENEMBAK (Sniper Semi-Auto / Shotgun Full-Auto) ---
        fireTimer += delta;
        fireTimerSniper += delta;

        if (sniperAmmo > 0 && Gdx.input.justTouched()) {
            if (fireTimerSniper >= FIRE_RATE_SNIPER) {
                Projectile p = factory.spawnProjectile(playerX + 25 - 7, playerY + 25 - 7, mousePosHelper.x, mousePosHelper.y, 0f, sniperShotTexture, true);
                activeProjectiles.add(p);
                sniperAmmo--;
                fireTimerSniper = 0f;
            }
        }
        else if (Gdx.input.isTouched()) {
            if (shotgunAmmo > 0 && fireTimer >= FIRE_RATE) {
                float[] angles = {-20f, -10f, 0f, 10f, 20f};
                for (float angle : angles) {
                    Projectile p = factory.spawnProjectile(playerX + 25 - 7, playerY + 25 - 7, mousePosHelper.x, mousePosHelper.y, angle, projectileTexture, false);
                    activeProjectiles.add(p);
                }
                shotgunAmmo--;
                fireTimer = 0f;
            }
            else if (shotgunAmmo <= 0 && sniperAmmo <= 0 && fireTimer >= FIRE_RATE) {
                Projectile p = factory.spawnProjectile(playerX + 25 - 7, playerY + 25 - 7, mousePosHelper.x, mousePosHelper.y, 0f, projectileTexture, false);
                activeProjectiles.add(p);
                fireTimer = 0f;
            }
        }

        // --- UPDATE PELURU PLAYER ---
        for (int i = activeProjectiles.size - 1; i >= 0; i--) {
            Projectile p = activeProjectiles.get(i);
            p.update(delta);
            if (p.x < -100 || p.x > WORLD_WIDTH + 100 || p.y < -100 || p.y > WORLD_HEIGHT + 100) {
                factory.freeProjectile(p);
                activeProjectiles.removeIndex(i);
            }
        }

        // --- UPDATE PELURU MUSUH ---
        for (int i = enemyProjectiles.size - 1; i >= 0; i--) {
            Projectile p = enemyProjectiles.get(i);
            p.update(delta);
            if (p.x < -100 || p.x > WORLD_WIDTH + 100 || p.y < -100 || p.y > WORLD_HEIGHT + 100) {
                factory.freeProjectile(p);
                enemyProjectiles.removeIndex(i);
            }
        }

        // --- CEK TABRAKAN PELURU MUSUH VS PLAYER ---
        for (int pIdx = enemyProjectiles.size - 1; pIdx >= 0; pIdx--) {
            Projectile p = enemyProjectiles.get(pIdx);
            if (playerBounds.overlaps(p.bounds)) {
                if (invincibilityTimer <= 0) {
                    playerHealth--;
                    invincibilityTimer = INVINCIBILITY_DURATION;
                    blinkTimer = 0f;
                    isVisible = false;
                    if (playerHealth <= 0) {
                        isGameOver = true;
                        playerHealth = 0;
                    }
                }
                factory.freeProjectile(p);
                enemyProjectiles.removeIndex(pIdx);
            }
        }

        // --- CEK PENGAMBILAN POWER-UP ---
        for (int i = activePowerUps.size - 1; i >= 0; i--) {
            PowerUp p = activePowerUps.get(i);
            if (playerBounds.overlaps(p.bounds)) {
                if (p.type.equals("SHOTGUN")) {
                    shotgunAmmo += 15;
                } else if (p.type.equals("SNIPER")) {
                    sniperAmmo += 5; // Diberikan 5 amunisi peluru piercing
                }
                factory.freePowerUp(p);
                activePowerUps.removeIndex(i);
            }
        }

        // --- INTERAKSI SANDERA ---
        for (int i = activeHostages.size - 1; i >= 0; i--) {
            Hostage h = activeHostages.get(i);
            if (!h.isFollowing) {
                if (playerBounds.overlaps(h.bounds)) h.isFollowing = true;
            } else {
                h.update(delta, playerX, playerY);
                if (h.bounds.overlaps(extractionBounds)) {
                    score += 50;
                    factory.freeHostage(h);
                    activeHostages.removeIndex(i);
                    spawnRandomHostage();
                }
            }
        }

        // --- PERGERAKAN & TABRAKAN MUSUH BIASA ---
        for (int eIdx = activeEnemies.size - 1; eIdx >= 0; eIdx--) {
            Enemy e = activeEnemies.get(eIdx);
            e.updateMotion(delta, playerX, playerY);

            // Musuh tabrak Player
            if (playerBounds.overlaps(e.bounds)) {
                if (invincibilityTimer <= 0) {
                    playerHealth--;
                    invincibilityTimer = INVINCIBILITY_DURATION;
                    blinkTimer = 0f;
                    isVisible = false;
                    factory.freeEnemy(e);
                    activeEnemies.removeIndex(eIdx);
                    spawnRandomEnemy();
                    if (playerHealth <= 0) isGameOver = true;
                }
                continue;
            }

            // Peluru Player vs Musuh
            for (int pIdx = activeProjectiles.size - 1; pIdx >= 0; pIdx--) {
                Projectile p = activeProjectiles.get(pIdx);
                if (p.bounds.overlaps(e.bounds)) {
                    boolean hitRegistered = false;

                    if (p.isPiercing) {
                        if (!p.hitEnemies.contains(e, true)) {
                            p.hitEnemies.add(e);
                            e.health -= 3;
                            hitRegistered = true;
                        }
                    } else {
                        factory.freeProjectile(p);
                        activeProjectiles.removeIndex(pIdx);
                        e.health--;
                        hitRegistered = true;
                    }

                    if (hitRegistered && e.health <= 0) {
                        score += 5;
                        factory.freeEnemy(e);
                        activeEnemies.removeIndex(eIdx);
                        spawnRandomEnemy();
                        if (activePowerUps.isEmpty() && com.badlogic.gdx.math.MathUtils.randomBoolean(0.3f)) spawnRandomPowerUp();
                        break;
                    }
                    if (!p.isPiercing && hitRegistered) {
                        break;
                    }
                }
            }
        }

        // --- PERGERAKAN & TABRAKAN SPLIT ENEMY ---
        for (int seIdx = activeSplitEnemies.size - 1; seIdx >= 0; seIdx--) {
            SplitEnemy se = activeSplitEnemies.get(seIdx);
            se.updateMotion(delta, playerX, playerY);

            // Split Enemy tabrak Player
            if (playerBounds.overlaps(se.bounds)) {
                if (invincibilityTimer <= 0) {
                    playerHealth--;
                    invincibilityTimer = INVINCIBILITY_DURATION;
                    blinkTimer = 0f;
                    isVisible = false;
                    factory.freeSplitEnemy(se);
                    activeSplitEnemies.removeIndex(seIdx);
                    spawnRandomSplitEnemy();
                    if (playerHealth <= 0) isGameOver = true;
                }
                continue;
            }

            // Peluru Player vs Split Enemy
            for (int pIdx = activeProjectiles.size - 1; pIdx >= 0; pIdx--) {
                Projectile p = activeProjectiles.get(pIdx);
                if (p.bounds.overlaps(se.bounds)) {
                    boolean hitRegistered = false;

                    if (p.isPiercing) {
                        if (!p.hitEnemies.contains(se, true)) {
                            p.hitEnemies.add(se);
                            se.health -= 3;
                            hitRegistered = true;
                        }
                    } else {
                        factory.freeProjectile(p);
                        activeProjectiles.removeIndex(pIdx);
                        se.health--;
                        hitRegistered = true;
                    }

                    if (hitRegistered && se.health <= 0) {
                        score += 15;

                        // Nova Burst
                        int jumlahPeluru = 12;
                        float sudutPerPeluru = 360f / jumlahPeluru;
                        for (int i = 0; i < jumlahPeluru; i++) {
                            float sudutOffset = i * sudutPerPeluru;
                            Projectile shrapnel = factory.spawnProjectile(se.x + 25 - 7, se.y + 25 - 7, se.x + 10, se.y, sudutOffset, enemyProjectileTexture, false);
                            enemyProjectiles.add(shrapnel);
                        }

                        factory.freeSplitEnemy(se);
                        activeSplitEnemies.removeIndex(seIdx);
                        spawnRandomSplitEnemy();
                        break;
                    }
                    if (!p.isPiercing && hitRegistered) {
                        break;
                    }
                }
            }
        }

        // --- PERGERAKAN & TABRAKAN CHARGER ENEMY ---
        for (int ceIdx = activeChargerEnemies.size - 1; ceIdx >= 0; ceIdx--) {
            ChargerEnemy ce = activeChargerEnemies.get(ceIdx);
            ce.updateMotion(delta, playerX, playerY);

            // 1. Charger Enemy menabrak Player
            if (playerBounds.overlaps(ce.bounds)) {
                if (invincibilityTimer <= 0) {
                    playerHealth--; // Kurangi 1 Health player
                    invincibilityTimer = INVINCIBILITY_DURATION;
                    blinkTimer = 0f;
                    isVisible = false;

                    // Musuh mati seketika setelah menyentuh player
                    factory.freeChargerEnemy(ce);
                    activeChargerEnemies.removeIndex(ceIdx);
                    spawnRandomChargerEnemy();

                    if (playerHealth <= 0) isGameOver = true;
                }
                continue;
            }

            // 2. Peluru Player vs Charger Enemy
            for (int pIdx = activeProjectiles.size - 1; pIdx >= 0; pIdx--) {
                Projectile p = activeProjectiles.get(pIdx);
                if (p.bounds.overlaps(ce.bounds)) {
                    boolean hitRegistered = false;

                    if (p.isPiercing) {
                        if (!p.hitEnemies.contains(ce, true)) {
                            p.hitEnemies.add(ce);
                            ce.health -= 3; // Kena Laser / Sniper = 3 Damage
                            hitRegistered = true;
                        }
                    } else {
                        factory.freeProjectile(p);
                        activeProjectiles.removeIndex(pIdx);
                        ce.health--; // Peluru Biasa = 1 Damage
                        hitRegistered = true;
                    }

                    if (hitRegistered && ce.health <= 0) {
                        score += 10; // Skor sedikit lebih tinggi karena susah
                        factory.freeChargerEnemy(ce);
                        activeChargerEnemies.removeIndex(ceIdx);
                        spawnRandomChargerEnemy();
                        if (activePowerUps.isEmpty() && com.badlogic.gdx.math.MathUtils.randomBoolean(0.3f)) spawnRandomPowerUp();
                        break;
                    }
                    if (!p.isPiercing && hitRegistered) {
                        break;
                    }
                }
            }
        }

    }

    @Override
    public void resize(int width, int height) {
        camera.setToOrtho(false, width, height);
        camera.update();
        if (boundsContinue != null) {
            boundsContinue.set(width / 2f - 110, height / 2f - 80, 220, 50);
        }
    }

    @Override
    public void dispose() {
        batch.dispose();
        font.dispose();
        shipTextureFull.dispose();
        shipTextureSlightDamage.dispose();
        shipTextureDamaged.dispose();
        shipTextureVeryDamaged.dispose();
        hostageTexture.dispose();
        enemyTexture.dispose();
        projectileTexture.dispose();
        powerUpTexture.dispose();
        sniperPickupTexture.dispose();
        sniperShotTexture.dispose();
        splitEnemyTexture.dispose();
        extractionTexture.dispose();
        enemyProjectileTexture.dispose();
        btnContinueTexture.dispose();
        chargerEnemyTexture.dispose();

        activeEnemies.clear();
        activeSplitEnemies.clear();
        activeProjectiles.clear();
        activeHostages.clear();
        activePowerUps.clear();
        activeChargerEnemies.clear();
        enemyProjectiles.clear();
    }
}
