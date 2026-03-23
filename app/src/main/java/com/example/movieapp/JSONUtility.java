package com.example.movieapp;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class JSONUtility {

    public static List<Movie> loadMovies(Context context) throws Exception {
        List<Movie> movieList = new ArrayList<>();

        // Propagates fully missing file exception to the caller (Global Error)
        InputStream is = context.getAssets().open("movies.json");
        int size = is.available();
        byte[] buffer = new byte[size];
        is.read(buffer);
        is.close();

        String jsonStr = new String(buffer, StandardCharsets.UTF_8);
        
        // Propagates entirely malformed JSON format string (Global Error)
        JSONArray jsonArray = new JSONArray(jsonStr);

        for (int i = 0; i < jsonArray.length(); i++) {
            try {
                JSONObject obj = jsonArray.getJSONObject(i);

                // If object is completely empty `{}`, item-level skip
                if (obj.length() == 0) {
                    continue;
                }

                // Title Validation
                String title = "Unknown Title";
                if (obj.has("title") && !obj.isNull("title")) {
                    title = obj.getString("title");
                }

                // Genre Validation
                String genre = "Unknown Genre";
                if (obj.has("genre") && !obj.isNull("genre")) {
                    genre = obj.getString("genre");
                }

                // Year Validation
                int year = -1;
                if (obj.has("year") && !obj.isNull("year")) {
                    Object yearObj = obj.get("year");
                    if (yearObj instanceof Integer) {
                        year = (Integer) yearObj;
                    } else if (yearObj instanceof Double) {
                        year = ((Double) yearObj).intValue();
                    } else if (yearObj instanceof String) {
                        try {
                            year = Integer.parseInt((String) yearObj);
                        } catch (NumberFormatException e) {
                            year = -1; // gracefully handles "nineteen-ninety-four"
                        }
                    }
                    if (year < 1888) { // The first motion picture was ~1888, negative years are invalid
                        year = -1;
                    }
                }

                // Poster Validation
                int posterResId = android.R.drawable.ic_menu_gallery; // Built-in default placeholder
                if (obj.has("poster") && !obj.isNull("poster")) {
                    String posterName = obj.getString("poster");
                    int resId = context.getResources().getIdentifier(posterName, "drawable", context.getPackageName());
                    if (resId != 0) {
                        posterResId = resId;
                    }
                }

                movieList.add(new Movie(title, year, genre, posterResId));

            } catch (Exception e) {
                // Item-level errors: skip this specific malformed movie but continue the rest
                e.printStackTrace();
            }
        }
        return movieList;
    }
}
