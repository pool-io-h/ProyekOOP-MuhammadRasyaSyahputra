package com.rasya.frontend;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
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

import com.rasya.frontend.Strategies.NormalModeStrategy;
import com.rasya.frontend.Strategies.HardcoreModeStrategy;
import com.rasya.frontend.Strategies.RescueModeStrategy;

public class MainMenuScreen extends ScreenAdapter {

    private SpriteBatch batch;
    private BitmapFont fontTitle;
    private BitmapFont fontButton;
    private OrthographicCamera camera;

    // Tekstur untuk tombol
    private Texture btnNormal, btnHardcore, btnRescue, btnUpgrade, btnLogout;

    // Area Hitbox untuk deteksi klik
    private Rectangle boundsNormal, boundsHardcore, boundsRescue, boundsUpgrade, boundsLogout;

    private Vector3 mousePos;

    public MainMenuScreen() {
        batch = new SpriteBatch();

        fontTitle = new BitmapFont();
        fontTitle.getData().setScale(4f);

        fontButton = new BitmapFont();
        fontButton.getData().setScale(1.5f);

        camera = new OrthographicCamera();
        camera.setToOrtho(false, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        mousePos = new Vector3();

        // Buat tekstur kotak warna-warni untuk tombol (Lebar: 250, Tinggi: 60)
        btnNormal = createColorTexture(Color.ROYAL, 250, 60);
        btnHardcore = createColorTexture(Color.FIREBRICK, 250, 60);
        btnRescue = createColorTexture(Color.FOREST, 250, 60);
        btnUpgrade = createColorTexture(Color.GOLDENROD, 250, 60);
        btnLogout = createColorTexture(Color.DARK_GRAY, 250, 60);

        // Kalkulasi posisi agar tombol berada tepat di tengah layar
        float centerX = Gdx.graphics.getWidth() / 2f - 125;
        float startY = Gdx.graphics.getHeight() - 250;

        // Inisialisasi Hitbox Tombol
        boundsNormal = new Rectangle(centerX, startY, 250, 60);
        boundsHardcore = new Rectangle(centerX, startY - 80, 250, 60);
        boundsRescue = new Rectangle(centerX, startY - 160, 250, 60);
        boundsUpgrade = new Rectangle(centerX, startY - 240, 250, 60);
        boundsLogout = new Rectangle(centerX, startY - 320, 250, 60);
    }

    // Fungsi pembantu untuk membuat tekstur solid color
    private Texture createColorTexture(Color color, int width, int height) {
        Pixmap pixmap = new Pixmap(width, height, Pixmap.Format.RGBA8888);
        pixmap.setColor(color);
        pixmap.fill();
        Texture tex = new Texture(pixmap);
        pixmap.dispose();
        return tex;
    }

    @Override
    public void render(float delta) {
        // --- LOGIKA INPUT ---
        if (Gdx.input.justTouched()) {
            mousePos.set(Gdx.input.getX(), Gdx.input.getY(), 0);
            camera.unproject(mousePos); // Terjemahkan klik layar ke koordinat kamera

            if (boundsNormal.contains(mousePos.x, mousePos.y)) {
                System.out.println("Mode Normal Dipilih! (Menunggu implementasi Strategy Pattern)");
                // TODO: Set screen ke GameScreen dengan NormalStrategy
                ((Game) Gdx.app.getApplicationListener()).setScreen(new GameScreen(new NormalModeStrategy()));
            }
            else if (boundsHardcore.contains(mousePos.x, mousePos.y)) {
                System.out.println("Mode Hardcore Dipilih! (Menunggu implementasi Strategy Pattern)");
                // TODO: Set screen ke GameScreen dengan HardcoreStrategy
                ((Game) Gdx.app.getApplicationListener()).setScreen(new GameScreen(new HardcoreModeStrategy()));
            }
            else if (boundsRescue.contains(mousePos.x, mousePos.y)) {
                System.out.println("Mode Rescue Dipilih! (Menunggu implementasi Strategy Pattern)");
                // TODO: Set screen ke GameScreen dengan RescueStrategy
                ((Game) Gdx.app.getApplicationListener()).setScreen(new GameScreen(new RescueModeStrategy()));
            }
            else if (boundsUpgrade.contains(mousePos.x, mousePos.y)) {
                System.out.println("Masuk ke Menu Upgrade Kapal...");
                // TODO: ((Game) Gdx.app.getApplicationListener()).setScreen(new UpgradeScreen());
                System.out.println("Masuk ke Menu Upgrade Kapal...");
            }
            else if (boundsLogout.contains(mousePos.x, mousePos.y)) {
                System.out.println("Logout berhasil. Membersihkan sesi...");
                // TODO: Hapus token autentikasi / kembali ke LoginScreen
                ((Game) Gdx.app.getApplicationListener()).setScreen(new LoginScreen());
            }
        }

        // --- RENDER VISUAL ---
        Gdx.gl.glClearColor(0.1f, 0.1f, 0.15f, 1); // Warna latar gelap yang elegan
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        camera.update();
        batch.setProjectionMatrix(camera.combined);

        batch.begin();

        // Gambar Judul
        fontTitle.setColor(Color.WHITE);
        fontTitle.draw(batch, "NETLAB JOYRIDE", Gdx.graphics.getWidth() / 2f - 190, Gdx.graphics.getHeight() - 80);

        // Gambar Kotak Tombol
        batch.draw(btnNormal, boundsNormal.x, boundsNormal.y);
        batch.draw(btnHardcore, boundsHardcore.x, boundsHardcore.y);
        batch.draw(btnRescue, boundsRescue.x, boundsRescue.y);
        batch.draw(btnUpgrade, boundsUpgrade.x, boundsUpgrade.y);
        batch.draw(btnLogout, boundsLogout.x, boundsLogout.y);

        // Gambar Teks Label Tombol
        fontButton.setColor(Color.WHITE);
        fontButton.draw(batch, "MAIN: NORMAL", boundsNormal.x + 35, boundsNormal.y + 40);
        fontButton.draw(batch, "MAIN: HARDCORE", boundsHardcore.x + 20, boundsHardcore.y + 40);
        fontButton.draw(batch, "MAIN: RESCUE", boundsRescue.x + 40, boundsRescue.y + 40);
        fontButton.draw(batch, "UPGRADE KAPAL", boundsUpgrade.x + 25, boundsUpgrade.y + 40);
        fontButton.draw(batch, "LOGOUT", boundsLogout.x + 80, boundsLogout.y + 40);

        batch.end();
    }

    @Override
    public void resize(int width, int height) {
        camera.setToOrtho(false, width, height);
        camera.update();
        if (boundsNormal != null) {
            float centerX = width / 2f - 125;
            float startY = height - 250;

            boundsNormal.set(centerX, startY, 250, 60);
            boundsHardcore.set(centerX, startY - 80, 250, 60);
            boundsRescue.set(centerX, startY - 160, 250, 60);
            boundsUpgrade.set(centerX, startY - 240, 250, 60);
            boundsLogout.set(centerX, startY - 320, 250, 60);
        }
    }

    @Override
    public void dispose() {
        batch.dispose();
        fontTitle.dispose();
        fontButton.dispose();
        btnNormal.dispose();
        btnHardcore.dispose();
        btnRescue.dispose();
        btnUpgrade.dispose();
        btnLogout.dispose();
    }
}
