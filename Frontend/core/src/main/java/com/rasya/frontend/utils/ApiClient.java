package com.rasya.frontend.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net.HttpMethods;
import com.badlogic.gdx.Net.HttpRequest;
import com.badlogic.gdx.Net.HttpResponse;
import com.badlogic.gdx.Net.HttpResponseListener;

public class ApiClient {

    // Ganti dengan URL backend kamu (misal: localhost jika masih development)
    private static final String BASE_URL = "http://localhost:8080";

    // Variabel statis untuk menyimpan ID atau Token pemain setelah login berhasil
    public static String currentPlayerId = "";

    /**
     * Memanggil POST /api/players (Dipanggil dari LoginScreen)
     */
    public static void loginPlayer(String username, String password) {
        HttpRequest request = new HttpRequest(HttpMethods.POST);
        request.setUrl(BASE_URL + "/api/players");
        request.setHeader("Content-Type", "application/json");
        request.setHeader("Accept", "application/json");

        // Format body JSON secara manual atau gunakan library seperti Gson/Jackson
        String jsonBody = "{\"username\": \"" + username + "\", \"password\": \"" + password + "\"}";
        request.setContent(jsonBody);

        Gdx.net.sendHttpRequest(request, new HttpResponseListener() {
            @Override
            public void handleHttpResponse(HttpResponse httpResponse) {
                int statusCode = httpResponse.getStatus().getStatusCode();
                String responseString = httpResponse.getResultAsString();

                if (statusCode == 200 || statusCode == 201) {
                    System.out.println("✅ Login Berhasil: " + responseString);
                    // Asumsi: Server membalas dengan ID/Token, simpan ke variabel statis
                    // currentPlayerId = ekstrakIdDariResponse(responseString);
                } else {
                    System.out.println("❌ Login Gagal: " + statusCode);
                }
            }

            @Override
            public void failed(Throwable t) {
                System.out.println("🚨 Koneksi ke Server Gagal: " + t.getMessage());
            }

            @Override
            public void cancelled() {
                System.out.println("⚠️ Request Dibatalkan");
            }
        });
    }

    /**
     * Memanggil POST /api/scores (Dipanggil dari GameScreen saat Game Over)
     * Pastikan dipanggil SETELAH loginPlayer berhasil.
     */
    public static void submitScore(int score, String mode) {
        // Cek apakah player sudah login (mencegah error kirim skor tanpa identitas)
        if (currentPlayerId == null || currentPlayerId.isEmpty()) {
            System.out.println("Gagal mengirim skor: Player belum login (/api/players belum dieksekusi).");
            return;
        }

        HttpRequest request = new HttpRequest(HttpMethods.POST);
        request.setUrl(BASE_URL + "/api/scores");
        request.setHeader("Content-Type", "application/json");

        // Sertakan identitas pemain dan data skor
        String jsonBody = "{\"playerId\": \"" + currentPlayerId + "\", \"score\": " + score + ", \"mode\": \"" + mode + "\"}";
        request.setContent(jsonBody);

        Gdx.net.sendHttpRequest(request, new HttpResponseListener() {
            @Override
            public void handleHttpResponse(HttpResponse httpResponse) {
                System.out.println("✅ Skor Berhasil Disimpan di Database! Code: " + httpResponse.getStatus().getStatusCode());
            }

            @Override
            public void failed(Throwable t) {
                System.out.println("🚨 Gagal menyimpan skor: " + t.getMessage());
            }

            @Override
            public void cancelled() {}
        });
    }
}
