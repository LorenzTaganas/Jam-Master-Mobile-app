package com.example.musicquizproject;

import android.content.Context;
import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.android.volley.Response;
import com.android.volley.VolleyError;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class DeezerSongProvider implements SongProvider {
    private Context context;

    public DeezerSongProvider(Context context) {
        this.context = context;
    }

    @Override
    public void fetchSongs(String genre, SongFetchCallback callback) {
        // Example: Get pop genre (id=132), see Deezer docs for more
        String genreId = getGenreId(genre);
        String url = "https://api.deezer.com/chart/" + genreId + "/tracks";

        StringRequest request = new StringRequest(Request.Method.GET, url,
            response -> {
                try {
                    JSONObject json = new JSONObject(response);
                    JSONArray data = json.getJSONArray("data");
                    List<Song> songs = new ArrayList<>();
                    for (int i = 0; i < data.length(); i++) {
                        JSONObject track = data.getJSONObject(i);
                        String id = track.getString("id");
                        String title = track.getString("title");
                        String artist = track.getJSONObject("artist").getString("name");
                        String previewUrl = track.getString("preview");
                        songs.add(new Song(id, title, artist, previewUrl));
                    }
                    callback.onSongsFetched(songs);
                } catch (Exception e) {
                    callback.onError("Parse error: " + e.getMessage());
                }
            },
            error -> callback.onError("Network error: " + error.getMessage())
        );

        Volley.newRequestQueue(context).add(request);
    }

    private String getGenreId(String genre) {
        // Map genre names to Deezer genre IDs (see Deezer docs for more)
        switch (genre.toLowerCase()) {
            case "pop": return "132";
            case "rock": return "152";
            case "electronic": return "106";
            case "hip-hop/rap": return "116";
            case "jazz": return "129";
            case "classical": return "98";
            default: return "0"; // "All" or unknown
        }
    }
}
