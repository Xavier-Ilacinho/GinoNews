package com.example.ginxav;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.android.volley.RequestQueue;
import com.android.volley.DefaultRetryPolicy;
import com.bumptech.glide.Glide;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * Menu_Activity displays the main screen of the application after user login.
 * It shows a list of news articles, allows users to search for news,
 * filter by category, and navigate to other sections like profile and favorites.
 */
public class Menu_Activity extends AppCompatActivity {

    private static final String TAG = "Menu_Activity";

    private RecyclerView newsRecyclerView;
    private NewsAdapter newsAdapter;
    private final List<NewsArticle> newsArticleList = new ArrayList<>();
    private RequestQueue requestQueue;

    private ImageView profileImageView;
    private TextView greetingTextView;
    private EditText searchEditText;
    private Spinner categorySpinner;

    private ImageView navigationHome, navigationProfile, navigationFavorites, navigationSettings;
    private FloatingActionButton fab;

    private FirebaseAuth mAuth;
    private FirebaseUser currentUser;

    /**
     * Predefined categories for news filtering.
     */
    private static final String[] NEWS_CATEGORIES = {"General", "Business", "Technology", "Entertainment", "Sports", "Science", "Health"};
    private String selectedCategory = "general"; // Default category

    /**
     * API key for accessing the NewsAPI.
     * TODO: Consider moving API key to a more secure location like build.gradle or local.properties.
     */
    private static final String API_KEY = "66605e37f42a4b83ae178582cab89d0e";
    /**
     * Base URL for the NewsAPI to fetch top headlines from the US.
     */
    private static final String BASE_URL = "https://newsapi.org/v2/top-headlines?country=us";

    /**
     * Called when the activity is first created.
     * Initializes Firebase Auth, UI components, sets up user information,
     * category spinner, RecyclerView for news, search functionality, and bottom navigation.
     * It also performs an initial fetch of news data.
     *
     * @param savedInstanceState If the activity is being re-initialized after
     *                           previously being shut down then this Bundle contains the data it most
     *                           recently supplied in {@link #onSaveInstanceState}. Otherwise, it is null.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);

        mAuth = FirebaseAuth.getInstance();
        currentUser = mAuth.getCurrentUser();

        // If no user is logged in, redirect to LoginActivity
        if (currentUser == null) {
            startActivity(new Intent(Menu_Activity.this, LoginActivity.class));
            finish();
            return;
        }

        requestQueue = Volley.newRequestQueue(this);

        // Initialize Views
        profileImageView = findViewById(R.id.profile_image_view);
        greetingTextView = findViewById(R.id.greeting_text_view);
        searchEditText = findViewById(R.id.editTextText);
        categorySpinner = findViewById(R.id.spinner_categories);
        newsRecyclerView = findViewById(R.id.recyclerViewNews);

        navigationHome = findViewById(R.id.navigation_home);
        navigationProfile = findViewById(R.id.navigation_profile);
        navigationFavorites = findViewById(R.id.navigation_favorites);
        navigationSettings = findViewById(R.id.imageView17); // Consider renaming ID for clarity (e.g., navigation_logout)
        fab = findViewById(R.id.floatingActionButton);

        setupUserInfo();
        setupCategorySpinner();
        setupRecyclerView();
        setupSearch();
        setupBottomNavigation();

        // Fetch initial news data for the default category
        fetchNewsData(selectedCategory, null);
    }

    /**
     * Sets up the user's profile information in the UI.
     * Displays the user's name and profile picture if available.
     * Uses Glide for image loading.
     */
    private void setupUserInfo() {
        if (currentUser != null) {
            String userName = currentUser.getDisplayName();
            Uri photoUrl = currentUser.getPhotoUrl();

            greetingTextView.setText(TextUtils.isEmpty(userName) ? "Hi, User!" : "Hi, " + userName);

            if (photoUrl != null) {
                Glide.with(this)
                        .load(photoUrl)
                        .placeholder(R.drawable.baseline_person_24) // Placeholder image
                        .circleCrop()
                        .into(profileImageView);
            } else {
                profileImageView.setImageResource(R.drawable.baseline_person_24); // Default image
            }
        }
    }

    /**
     * Initializes the category spinner with news categories.
     * Sets up a listener to fetch news when a new category is selected.
     */
    private void setupCategorySpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, NEWS_CATEGORIES);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(adapter);

        categorySpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                selectedCategory = parent.getItemAtPosition(position).toString().toLowerCase();
                fetchNewsData(selectedCategory, searchEditText.getText().toString().trim());
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
    }

    /**
     * Initializes the RecyclerView for displaying news articles.
     * Creates and sets the {@link NewsAdapter} and {@link LinearLayoutManager}.
     */
    private void setupRecyclerView() {
        newsAdapter = new NewsAdapter(this, newsArticleList);
        newsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        newsRecyclerView.setAdapter(newsAdapter);
    }

    /**
     * Sets up the search functionality for the news.
     * Attaches an editor action listener to the search EditText to trigger news fetching
     * when the search action is performed on the soft keyboard.
     */
    private void setupSearch() {
        searchEditText.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH ||
                    (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER && event.getAction() == KeyEvent.ACTION_DOWN)) {
                fetchNewsData(selectedCategory, searchEditText.getText().toString().trim());
                return true;
            }
            return false;
        });
    }

    /**
     * Sets up the click listeners for the bottom navigation bar icons.
     * - Home: Resets category to general, clears search, and fetches news.
     * - Profile: Navigates to {@link ProfileActivity}.
     * - Favorites: Navigates to {@link FavoritesActivity}.
     * - Settings (Logout): Signs out the current user and navigates to {@link LoginActivity}.
     * - FAB: Shows a toast message (placeholder functionality).
     */
    private void setupBottomNavigation() {
        navigationHome.setOnClickListener(v -> {
            selectedCategory = "general"; // Reset to default category
            categorySpinner.setSelection(0); // Update spinner selection
            searchEditText.setText(""); // Clear search field
            fetchNewsData(selectedCategory, null);
        });

        navigationProfile.setOnClickListener(v -> startActivity(new Intent(Menu_Activity.this, ProfileActivity.class)));

        navigationFavorites.setOnClickListener(v -> startActivity(new Intent(Menu_Activity.this, FavoritesActivity.class)));

        // Assuming imageView17 is for settings/logout
        navigationSettings.setOnClickListener(v -> {
            mAuth.signOut();
            startActivity(new Intent(Menu_Activity.this, LoginActivity.class));
            finish(); // Finish Menu_Activity so user cannot go back without logging in
        });

        fab.setOnClickListener(v -> Toast.makeText(this, "FAB clicked", Toast.LENGTH_SHORT).show());
    }

    /**
     * Fetches news data from the NewsAPI based on the selected category and search query.
     * Uses Volley for network requests.
     * Clears the current news list and notifies the adapter before making a new request.
     * Parses the JSON response to create {@link NewsArticle} objects and updates the adapter.
     *
     * @param category The news category to fetch (e.g., "business", "technology").
     * @param query    The search query term. Can be null or empty if no search is performed.
     */
    @SuppressLint("NotifyDataSetChanged")
    private void fetchNewsData(String category, String query) {
        String url = BASE_URL + "&category=" + category + "&apiKey=" + API_KEY;
        if (query != null && !query.isEmpty()) {
            url += "&q=" + Uri.encode(query);
        }

        Log.d(TAG, "Fetching URL: " + url);

        newsArticleList.clear();
        // It's good practice to notify adapter on the UI thread,
        // but since this is followed by a network request,
        // the final notifyDataSetChanged is more critical.
        // Consider removing this immediate notifyDataSetChanged() if it causes UI flickers,
        // and rely on the one in the response handler.
        newsAdapter.notifyDataSetChanged();


        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    Log.d(TAG, "Response received: " + response.toString().substring(0, Math.min(response.toString().length(), 500))); // Log first 500 chars
                    try {
                        JSONArray articlesArray = response.getJSONArray("articles");
                        for (int i = 0; i < articlesArray.length(); i++) {
                            JSONObject articleObj = articlesArray.getJSONObject(i);

                            String title = articleObj.getString("title");
                            String description = articleObj.optString("description", "No description available."); // Provide default
                            String newsUrl = articleObj.optString("url");
                            String imageUrl = articleObj.optString("urlToImage");
                            String publishedAt = articleObj.optString("publishedAt");

                            NewsArticle article = new NewsArticle(title, description, imageUrl, newsUrl, publishedAt);
                            newsArticleList.add(article);
                        }

                        // Ensure UI updates are on the main thread
                        runOnUiThread(() -> newsAdapter.notifyDataSetChanged());

                    } catch (JSONException e) {
                        Log.e(TAG, "JSON parsing error", e);
                        Toast.makeText(Menu_Activity.this, "Error processing news data.", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Log.e(TAG, "Volley error: ", error);
                    // More specific error messages could be helpful for the user or debugging
                    String message = "Error fetching news.";
                    if (error.networkResponse != null) {
                        message += " Status code: " + error.networkResponse.statusCode;
                    }
                    Toast.makeText(Menu_Activity.this, message, Toast.LENGTH_LONG).show();
                }
        ) {
            /**
             * Returns a Map containing the headers for the HTTP request.
             * Adds a User-Agent header to mimic a browser request, which some APIs might require.
             * Adds X-Api-Key header for authentication if API requires it in header.
             * @return A Map of request headers.
             */
            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                headers.put("User-Agent", "Mozilla/5.0"); // Standard User-Agent
                // headers.put("X-Api-Key", API_KEY); // API key is already in URL, but some APIs prefer it in headers.
                return headers;
            }
        };

        // Set a retry policy for the request
        jsonObjectRequest.setRetryPolicy(new DefaultRetryPolicy(
                10000, // 10 seconds timeout
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES, // Default number of retries
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        requestQueue.add(jsonObjectRequest);
    }
}
