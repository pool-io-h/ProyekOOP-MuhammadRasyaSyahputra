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

public class LoginScreen extends ScreenAdapter {

    private SpriteBatch batch;
    private BitmapFont fontTitle;
    private BitmapFont fontButton;
    private OrthographicCamera camera;

    private Texture btnLogin;
    private Rectangle boundsLogin;
    private final Vector3 mousePos = new Vector3();

    public LoginScreen() {
        batch = new SpriteBatch();

        fontTitle = new BitmapFont();
        fontTitle.getData().setScale(3f);

        fontButton = new BitmapFont();
        fontButton.getData().setScale(1.5f);

        camera = new OrthographicCamera();
        camera.setToOrtho(false, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());

        // Membuat tombol login berwarna Coral berukuran 220x60
        btnLogin = createColorTexture(Color.CORAL, 220, 60);

        float centerX = Gdx.graphics.getWidth() / 2f - 110;
        float centerY = Gdx.graphics.getHeight() / 2f - 30;
        boundsLogin = new Rectangle(centerX, centerY, 220, 60);
    }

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
        if (Gdx.input.justTouched()) {
            mousePos.set(Gdx.input.getX(), Gdx.input.getY(), 0);
            camera.unproject(mousePos);

            if (boundsLogin.contains(mousePos.x, mousePos.y)) {
                System.out.println("Login Sukses! Beralih ke Main Menu.");
                // Pindah ke Main Menu
                ((Game) Gdx.app.getApplicationListener()).setScreen(new MainMenuScreen());
            }
        }

        Gdx.gl.glClearColor(0.05f, 0.05f, 0.1f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        camera.update();
        batch.setProjectionMatrix(camera.combined);

        batch.begin();
        fontTitle.setColor(Color.WHITE);
        fontTitle.draw(batch, "SPACE INVASION", Gdx.graphics.getWidth() / 2f - 170, Gdx.graphics.getHeight() - 150);

        batch.draw(btnLogin, boundsLogin.x, boundsLogin.y);
        fontButton.setColor(Color.WHITE);
        fontButton.draw(batch, "MASUK / LOGIN", boundsLogin.x + 30, boundsLogin.y + 40);
        batch.end();
    }

    @Override
    public void resize(int width, int height) {
        camera.setToOrtho(false, width, height);
        camera.update();
        if (boundsLogin != null) {
            float centerX = width / 2f - 110;
            float centerY = height / 2f - 30;
            boundsLogin.set(centerX, centerY, 220, 60);
        }
    }

    @Override
    public void dispose() {
        batch.dispose();
        fontTitle.dispose();
        fontButton.dispose();
        btnLogin.dispose();
    }
}
