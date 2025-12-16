package edu.cinec.assign1;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import edu.cinec.assign1.adapters.CategoryAdapter;
import edu.cinec.assign1.adapters.JsonHelper;
import edu.cinec.assign1.adapters.QuestionAdapter;
import edu.cinec.assign1.models.Question;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import java.util.ArrayList;
import java.util.List;

public class HomeActivity extends AppCompatActivity implements CategoryAdapter.OnCategoryClickListener, QuestionAdapter.OnQuestionClickListener {

    private RecyclerView rvCategories, rvBookmarkedQuestions;
    private EditText etSearch;
    private TextView tvBookmarkedTitle;
    private QuestionAdapter bookmarkedAdapter;
    private List<Question> allQuestions;
    private List<Question> bookmarkedQuestions;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        initializeViews();
        setupBottomNavigation();
        loadQuestions();
        setupCategories();
        setupBookmarkedQuestions();
        setupSearch();
    }

    private void initializeViews() {
        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setVisibility(View.GONE); // Hide back button on home

        etSearch = findViewById(R.id.etSearch);
        tvBookmarkedTitle = findViewById(R.id.tvBookmarkedTitle);
        rvCategories = findViewById(R.id.rvCategories);
        rvBookmarkedQuestions = findViewById(R.id.rvBookmarkedQuestions);

        rvCategories.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvBookmarkedQuestions.setLayoutManager(new LinearLayoutManager(this));
    }


    private void setupBottomNavigation() {
        BottomNavigationView bottomNavigation = findViewById(R.id.bottomNavigation);
        bottomNavigation.setOnNavigationItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                // Already in home
                return true;
            } else if (itemId == R.id.nav_add) {
                startActivity(new Intent(this, AddQuestionActivity.class));
                return true;
            } else if (itemId == R.id.nav_questions) {
                startActivity(new Intent(this, QuestionListActivity.class));
                return true;
            }
            return false;
        });
        bottomNavigation.setSelectedItemId(R.id.nav_home);
    }

    private void loadQuestions() {
        allQuestions = JsonHelper.loadQuestionsFromJson(this);
        loadBookmarkedQuestions();
    }

    private void loadBookmarkedQuestions() {
        SharedPreferences prefs = getSharedPreferences("bookmarks", MODE_PRIVATE);
        bookmarkedQuestions = new ArrayList<>();

        for (Question question : allQuestions) {
            boolean isBookmarked = prefs.getBoolean(question.getId(), false);
            question.setBookmarked(isBookmarked);
            if (isBookmarked) {
                bookmarkedQuestions.add(question);
            }
        }

        updateBookmarkedTitle();
    }

    private void updateBookmarkedTitle() {
        if (bookmarkedQuestions.isEmpty()) {
            tvBookmarkedTitle.setVisibility(View.GONE);
        } else {
            tvBookmarkedTitle.setVisibility(View.VISIBLE);
        }
    }

    private void setupCategories() {
        List<String> categories = new ArrayList<>();
        categories.add("HR");
        categories.add("Java");
        categories.add("Web");
        categories.add("Soft Skills");
        categories.add("General Knowledge");

        CategoryAdapter categoryAdapter = new CategoryAdapter(categories, this);
        rvCategories.setAdapter(categoryAdapter);
    }

    // setupBookmarkedQuestions method:
    private void setupBookmarkedQuestions() {
        bookmarkedAdapter = new QuestionAdapter(bookmarkedQuestions, this, null); // No delete for bookmarked
        rvBookmarkedQuestions.setAdapter(bookmarkedAdapter);
    }

    private void setupSearch() {
        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            performSearch();
            return true;
        });
    }

    private void performSearch() {
        String query = etSearch.getText().toString().toLowerCase().trim();
        if (query.isEmpty()) {
            bookmarkedAdapter.updateQuestions(bookmarkedQuestions);
        } else {
            List<Question> filtered = new ArrayList<>();
            for (Question question : bookmarkedQuestions) {
                if (question.getQuestion().toLowerCase().contains(query) ||
                        question.getAnswer().toLowerCase().contains(query)) {
                    filtered.add(question);
                }
            }
            bookmarkedAdapter.updateQuestions(filtered);
        }
    }

    @Override
    public void onCategoryClick(String category) {
        Intent intent = new Intent(this, QuestionListActivity.class);
        intent.putExtra("category", category);
        startActivity(intent);
    }

    @Override
    public void onQuestionClick(Question question) {
        Intent intent = new Intent(this, QuestionDetailActivity.class);
        // Pass individual values instead of JSON
        intent.putExtra("question_id", question.getId());
        intent.putExtra("question_text", question.getQuestion());
        intent.putExtra("question_answer", question.getAnswer());
        intent.putExtra("question_category", question.getCategory());
        intent.putExtra("question_bookmarked", question.isBookmarked());
        startActivity(intent);
    }

    @Override
    public void onBookmarkClick(Question question) {
        SharedPreferences prefs = getSharedPreferences("bookmarks", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        if (question.isBookmarked()) {
            editor.putBoolean(question.getId(), false);
            bookmarkedQuestions.remove(question);
        } else {
            editor.putBoolean(question.getId(), true);
            bookmarkedQuestions.add(question);
        }
        editor.apply();

        question.setBookmarked(!question.isBookmarked());
        bookmarkedAdapter.notifyDataSetChanged();
        updateBookmarkedTitle();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBookmarkedQuestions();
        if (bookmarkedAdapter != null) {
            bookmarkedAdapter.updateQuestions(bookmarkedQuestions);
        }
    }
}