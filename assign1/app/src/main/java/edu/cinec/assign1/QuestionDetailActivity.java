package edu.cinec.assign1;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import edu.cinec.assign1.models.Question;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class QuestionDetailActivity extends AppCompatActivity {

    private Question question;
    private ImageButton btnBookmark;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_question_detail);

        initializeViews();
        setupBottomNavigation();
        loadQuestionData();
        updateBookmarkButton();
    }

    private void initializeViews() {
        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> onBackPressed());

        btnBookmark = findViewById(R.id.btnBookmark);
        btnBookmark.setOnClickListener(v -> toggleBookmark());
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNavigation = findViewById(R.id.bottomNavigation);
        bottomNavigation.setOnNavigationItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                startActivity(new Intent(this, HomeActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.nav_add) {
                startActivity(new Intent(this, AddQuestionActivity.class));
                return true;
            } else if (itemId == R.id.nav_questions) {
                startActivity(new Intent(this, QuestionListActivity.class));
                finish();
                return true;
            }
            return false;
        });
    }

    private void loadQuestionData() {
        // Get question data from intent extras
        String questionId = getIntent().getStringExtra("question_id");
        String questionText = getIntent().getStringExtra("question_text");
        String answer = getIntent().getStringExtra("question_answer");
        String category = getIntent().getStringExtra("question_category");
        boolean isBookmarked = getIntent().getBooleanExtra("question_bookmarked", false);

        if (questionText != null && !questionText.isEmpty()) {
            question = new Question(questionId, questionText, answer, category);
            question.setBookmarked(isBookmarked);
        } else {
            // Handle case where no question data is provided
            finish();
            return;
        }

        TextView tvQuestion = findViewById(R.id.tvQuestion);
        TextView tvAnswer = findViewById(R.id.tvAnswer);
        TextView tvCategory = findViewById(R.id.tvCategory);

        tvQuestion.setText(question.getQuestion());
        tvAnswer.setText(question.getAnswer());
        tvCategory.setText(question.getCategory());
    }

    private void updateBookmarkButton() {
        if (question.isBookmarked()) {
            btnBookmark.setImageResource(R.drawable.ic_bookmark_filled);
            btnBookmark.setColorFilter(getResources().getColor(R.color.bookmark_color));
        } else {
            btnBookmark.setImageResource(R.drawable.ic_bookmark_border);
            btnBookmark.setColorFilter(getResources().getColor(R.color.white));
        }
    }

    private void toggleBookmark() {
        SharedPreferences prefs = getSharedPreferences("bookmarks", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        question.setBookmarked(!question.isBookmarked());
        editor.putBoolean(question.getId(), question.isBookmarked());
        editor.apply();

        updateBookmarkButton();
    }
}