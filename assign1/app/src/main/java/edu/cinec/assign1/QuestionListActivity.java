package edu.cinec.assign1;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import edu.cinec.assign1.adapters.JsonHelper;
import edu.cinec.assign1.adapters.QuestionAdapter;
import edu.cinec.assign1.models.Question;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class QuestionListActivity extends AppCompatActivity implements QuestionAdapter.OnQuestionClickListener, QuestionAdapter.OnQuestionLongClickListener {

    private RecyclerView rvQuestions;
    private EditText etSearch;
    private TextView tvCategoryTitle;
    private QuestionAdapter questionAdapter;
    private List<Question> allQuestions;
    private List<Question> filteredQuestions;
    private String currentCategory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_question_list);

        initializeViews();
        setupBottomNavigation();
        loadQuestions();
        setupRecyclerView();
        setupSearch();
    }

    private void initializeViews() {
        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> onBackPressed());

        tvCategoryTitle = findViewById(R.id.tvCategoryTitle);
        etSearch = findViewById(R.id.etSearch);
        rvQuestions = findViewById(R.id.rvQuestions);

        currentCategory = getIntent().getStringExtra("category");
        if (currentCategory != null) {
            tvCategoryTitle.setText(currentCategory + " Questions");
        }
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
                // Already in questions
                return true;
            }
            return false;
        });
        bottomNavigation.setSelectedItemId(R.id.nav_questions);
    }

    private void loadQuestions() {
        allQuestions = JsonHelper.loadQuestionsFromJson(this);
        loadBookmarks();
        filterQuestionsByCategory();
    }

    private void loadBookmarks() {
        SharedPreferences prefs = getSharedPreferences("bookmarks", MODE_PRIVATE);
        for (Question question : allQuestions) {
            boolean isBookmarked = prefs.getBoolean(question.getId(), false);
            question.setBookmarked(isBookmarked);
        }
    }

    private void filterQuestionsByCategory() {
        filteredQuestions = new ArrayList<>();
        if (currentCategory == null || currentCategory.equals("All")) {
            filteredQuestions.addAll(allQuestions);
        } else {
            for (Question question : allQuestions) {
                if (question.getCategory().equals(currentCategory)) {
                    filteredQuestions.add(question);
                }
            }
        }
    }

    private void setupRecyclerView() {
        questionAdapter = new QuestionAdapter(filteredQuestions, this, this);
        rvQuestions.setLayoutManager(new LinearLayoutManager(this));
        rvQuestions.setAdapter(questionAdapter);
    }

    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterQuestions(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void filterQuestions(String query) {
        List<Question> filtered = new ArrayList<>();
        String lowerQuery = query.toLowerCase().trim();

        if (lowerQuery.isEmpty()) {
            filtered.addAll(filteredQuestions);
        } else {
            for (Question question : filteredQuestions) {
                if (question.getQuestion().toLowerCase().contains(lowerQuery) ||
                        question.getAnswer().toLowerCase().contains(lowerQuery)) {
                    filtered.add(question);
                }
            }
        }
        questionAdapter.updateQuestions(filtered);
    }

    @Override
    public void onQuestionClick(Question question) {
        Intent intent = new Intent(this, QuestionDetailActivity.class);
        intent.putExtra("question_id", question.getId());
        intent.putExtra("question_text", question.getQuestion());
        intent.putExtra("question_answer", question.getAnswer());
        intent.putExtra("question_category", question.getCategory());
        intent.putExtra("question_bookmarked", question.isBookmarked());
        startActivity(intent);
    }

    @Override
    public void onQuestionLongClick(Question question) {
        // Check if this is a custom question (custom questions have IDs starting with "custom_")
        if (question.getId().startsWith("custom_")) {
            showDeleteDialog(question);
        } else {
            // Show message that only custom questions can be deleted
            Toast.makeText(this, "Only custom questions can be deleted", Toast.LENGTH_SHORT).show();
        }
    }

    private void showDeleteDialog(Question question) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Question")
                .setMessage("Are you sure you want to delete this question?")
                .setPositiveButton("Delete", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        deleteCustomQuestion(question);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteCustomQuestion(Question question) {
        // Load current custom questions
        SharedPreferences prefs = getSharedPreferences("custom_questions", MODE_PRIVATE);
        String questionsJson = prefs.getString("questions", "[]");
        List<Question> customQuestions = parseQuestionsFromJson(questionsJson);

        // Remove the question
        List<Question> updatedQuestions = new ArrayList<>();
        for (Question q : customQuestions) {
            if (!q.getId().equals(question.getId())) {
                updatedQuestions.add(q);
            }
        }

        // Save updated list
        saveCustomQuestions(updatedQuestions);

        // Remove from bookmarks if bookmarked
        SharedPreferences bookmarkPrefs = getSharedPreferences("bookmarks", MODE_PRIVATE);
        SharedPreferences.Editor bookmarkEditor = bookmarkPrefs.edit();
        bookmarkEditor.remove(question.getId());
        bookmarkEditor.apply();

        // Reload questions
        loadQuestions();
        filterQuestionsByCategory();
        questionAdapter.updateQuestions(filteredQuestions);

        Toast.makeText(this, "Question deleted successfully", Toast.LENGTH_SHORT).show();
    }

    private List<Question> parseQuestionsFromJson(String jsonString) {
        List<Question> questions = new ArrayList<>();
        try {
            JSONArray jsonArray = new JSONArray(jsonString);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject jsonObject = jsonArray.getJSONObject(i);
                String id = jsonObject.getString("id");
                String questionText = jsonObject.getString("question");
                String answer = jsonObject.getString("answer");
                String category = jsonObject.getString("category");

                Question question = new Question(id, questionText, answer, category);
                questions.add(question);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return questions;
    }

    private void saveCustomQuestions(List<Question> questions) {
        SharedPreferences prefs = getSharedPreferences("custom_questions", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        String questionsJson = convertQuestionsToJson(questions);
        editor.putString("questions", questionsJson);
        editor.apply();
    }

    private String convertQuestionsToJson(List<Question> questions) {
        JSONArray jsonArray = new JSONArray();
        try {
            for (Question question : questions) {
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("id", question.getId());
                jsonObject.put("question", question.getQuestion());
                jsonObject.put("answer", question.getAnswer());
                jsonObject.put("category", question.getCategory());
                jsonArray.put(jsonObject);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return jsonArray.toString();
    }

    @Override
    public void onBookmarkClick(Question question) {
        SharedPreferences prefs = getSharedPreferences("bookmarks", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean(question.getId(), !question.isBookmarked());
        editor.apply();

        question.setBookmarked(!question.isBookmarked());
        questionAdapter.notifyDataSetChanged();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh when returning to this activity
        loadQuestions();
        filterQuestionsByCategory();
        if (questionAdapter != null) {
            questionAdapter.updateQuestions(filteredQuestions);
        }
    }
}