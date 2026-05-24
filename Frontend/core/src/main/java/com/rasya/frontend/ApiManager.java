package com.rasya.frontend;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net;
import com.badlogic.gdx.net.HttpRequestBuilder;
import com.badlogic.gdx.utils.Json;

public class ApiManager {

    // Sesuaikan URL jika nanti server di-hosting, untuk sekarang pakai localhost
    private static final String BASE_URL = "http://localhost:8080/api";

    // Inner class sederhana untuk dibaca oleh Json LibGDX
    public static class LoginData {
        public String username;
        public String password;

        public LoginData(String username, String password) {
            this.username = username;
            this.password = password;
        }
    }

    public static void loginGame(String username, String password) {
        // 1. Ubah data Java menjadi format JSON string
        Json json = new Json();
        String requestData = json.toJson(new LoginData(username, password));

        // 2. Siapkan kerangka Request
        Net.HttpRequest request = new Net.HttpRequest(Net.HttpMethods.POST);
        request.setUrl(BASE_URL + "/auth/login");
        request.setHeader("Content-Type", "application/json");
        request.setHeader("Accept", "application/json");
        request.setContent(requestData);

        // 3. Kirim Request ke Latar Belakang dan dengarkan hasilnya
        Gdx.net.sendHttpRequest(request, new Net.HttpResponseListener() {
            @Override
            public void handleHttpResponse(Net.HttpResponse httpResponse) {
                int statusCode = httpResponse.getStatus().getStatusCode();
                String responseMessage = httpResponse.getResultAsString();

                // Karena ini berjalan di thread lain, gunakan Gdx.app.postRunnable
                // jika ingin mengubah UI (misal ganti layar ke Main Menu)
                Gdx.app.postRunnable(() -> {
                    if (statusCode == 200) {
                        Gdx.app.log("API_SUCCESS", "Berhasil: " + responseMessage);
                        // TODO: Ganti layar (Screen) ke Main Menu
                    } else {
                        Gdx.app.log("API_ERROR", "Gagal: " + responseMessage);
                        // TODO: Tampilkan teks merah "Password Salah" di layar
                    }
                });
            }

            @Override
            public void failed(Throwable t) {
                Gdx.app.postRunnable(() -> {
                    Gdx.app.log("API_FAILED", "Koneksi terputus / Server mati", t);
                });
            }

            @Override
            public void cancelled() {
                Gdx.app.log("API_CANCELLED", "Request dibatalkan");
            }
        });
    }
}
