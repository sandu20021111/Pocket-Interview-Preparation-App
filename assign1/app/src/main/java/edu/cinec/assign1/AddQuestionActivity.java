package edu.cinec.assign1;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import edu.cinec.assign1.models.Question;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class AddQuestionActivity extends AppCompatActivity {

    private EditText etQuestionTitle, etAnswer;
    private Spinner spinnerCategory;
    private TextView tvQuestionCounter, tvAnswerCounter;
    private List<Question> customQuestions;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_question);

        initializeViews();
        setupBottomNavigation();
        setupCategorySpinner();
        setupCharacterCounters();
        loadCustomQuestions();
    }

    private void initializeViews() {
        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> onBackPressed());

        etQuestionTitle = findViewById(R.id.etQuestionTitle);
        etAnswer = findViewById(R.id.etAnswer);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        tvQuestionCounter = findViewById(R.id.tvQuestionCounter);
        tvAnswerCounter = findViewById(R.id.tvAnswerCounter);

        Button btnSave = findViewById(R.id.btnSave);
        btnSave.setOnClickListener(v -> validateAndSaveQuestion());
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
                // Already in add question
                return true;
            } else if (itemId == R.id.nav_questions) {
                startActivity(new Intent(this, QuestionListActivity.class));
                finish();
                return true;
            }
            return false;
        });
        bottomNavigation.setSelectedItemId(R.id.nav_add);
    }

    private void setupCategorySpinner() {
        String[] categories = {"HR", "Java", "Web", "Soft Skills", "General Knowledge"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);
    }

    private void setupCharacterCounters() {
        // Set max length for EditTexts
        etQuestionTitle.setMaxLines(3); // Limit to 3 lines
        etAnswer.setMaxLines(10); // Limit to 10 lines

        // Question title character counter
        etQuestionTitle.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                int length = s.length();
                tvQuestionCounter.setText(length + "/150");

                // Change color when limit
                if (length > 120) {
                    tvQuestionCounter.setTextColor(getResources().getColor(R.color.colorAccent));
                } else {
                    tvQuestionCounter.setTextColor(getResources().getColor(R.color.text_secondary));
                }

                // Show warning if too long
                if (length > 150) {
                    etQuestionTitle.setError("Question is too long (max 150 characters)");
                } else {
                    etQuestionTitle.setError(null);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Answer character counter
        etAnswer.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                int length = s.length();
                tvAnswerCounter.setText(length + "/1000");

                // Change color when limit
                if (length > 800) {
                    tvAnswerCounter.setTextColor(getResources().getColor(R.color.colorAccent));
                } else {
                    tvAnswerCounter.setTextColor(getResources().getColor(R.color.text_secondary));
                }

                // Show warning if too long
                if (length > 1000) {
                    etAnswer.setError("Answer is too long (max 1000 characters)");
                } else {
                    etAnswer.setError(null);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void loadCustomQuestions() {
        SharedPreferences prefs = getSharedPreferences("custom_questions", MODE_PRIVATE);
        String questionsJson = prefs.getString("questions", "[]");
        customQuestions = parseQuestionsFromJson(questionsJson);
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

    private void validateAndSaveQuestion() {
        String questionText = etQuestionTitle.getText().toString().trim();
        String answer = etAnswer.getText().toString().trim();
        String category = spinnerCategory.getSelectedItem().toString();

        // Clear previous errors
        etQuestionTitle.setError(null);
        etAnswer.setError(null);

        // QUESTION VALIDATION
        if (TextUtils.isEmpty(questionText)) {
            etQuestionTitle.setError("Question is required");
            etQuestionTitle.requestFocus();
            return;
        }

        if (questionText.length() < 10) {
            etQuestionTitle.setError("Question must be at least 10 characters");
            etQuestionTitle.requestFocus();
            return;
        }

        if (questionText.length() > 150) {
            etQuestionTitle.setError("Question is too long (max 150 characters)");
            etQuestionTitle.requestFocus();
            return;
        }

        String cleanQuestion = questionText.replaceAll("[^\\p{L}]", "").trim();

        if (cleanQuestion.length() < 5) {
            etQuestionTitle.setError("Please enter a meaningful question");
            etQuestionTitle.requestFocus();
            return;
        }


        // Check if question ends with a question mark
        if (!questionText.trim().endsWith("?")) {
            etQuestionTitle.setError("Question should end with a question mark (?)");
            etQuestionTitle.requestFocus();
            return;
        }

        // ANSWER VALIDATION
        if (TextUtils.isEmpty(answer)) {
            etAnswer.setError("Answer is required");
            etAnswer.requestFocus();
            return;
        }

        if (answer.length() < 20) {
            etAnswer.setError("Answer must be at least 20 characters");
            etAnswer.requestFocus();
            return;
        }

        if (answer.length() > 1000) {
            etAnswer.setError("Answer is too long (max 1000 characters)");
            etAnswer.requestFocus();
            return;
        }

        String cleanAnswer = answer.replaceAll("[^a-zA-Z0-9\\s.,;!?-]", "").trim();
        if (cleanAnswer.length() < 15) {
            etAnswer.setError("Please enter a more detailed answer");
            etAnswer.requestFocus();
            return;
        }

        // CATEGORY VALIDATION
        if (category == null || category.isEmpty()) {
            Toast.makeText(this, "Please select a category", Toast.LENGTH_SHORT).show();
            return;
        }


        if (isDuplicateQuestion(questionText)) {
            Toast.makeText(this, "Similar question already exists", Toast.LENGTH_LONG).show();
            etQuestionTitle.setError("Similar question already exists");
            etQuestionTitle.requestFocus();
            return;
        }

        // SANITIZE INPUTS
        questionText = sanitizeInput(questionText);
        answer = sanitizeInput(answer);

        // SAVE THE QUESTION
        saveValidatedQuestion(questionText, answer, category);
    }

    private String sanitizeInput(String input) {
        if (input == null) return "";

        // Remove multiple spaces
        input = input.replaceAll("\\s+", " ");

        // Trim and return
        return input.trim();
    }

    private boolean isDuplicateQuestion(String questionText) {
        String normalizedInput = questionText.toLowerCase().trim();

        for (Question q : customQuestions) {
            String normalizedExisting = q.getQuestion().toLowerCase().trim();

            // Check for exact match
            if (normalizedExisting.equals(normalizedInput)) {
                return true;
            }

            if (calculateSimilarity(normalizedExisting, normalizedInput) > 0.8) {
                return true;
            }
        }
        return false;
    }

    private double calculateSimilarity(String s1, String s2) {
        // Simple similarity calculation based on word overlap
        String[] words1 = s1.split("\\s+");
        String[] words2 = s2.split("\\s+");

        int commonWords = 0;
        for (String word1 : words1) {
            for (String word2 : words2) {
                if (word1.length() > 3 && word2.length() > 3 &&
                        word1.equals(word2)) {
                    commonWords++;
                }
            }
        }

        int totalWords = Math.max(words1.length, words2.length);
        return totalWords > 0 ? (double) commonWords / totalWords : 0.0;
    }

    private void saveValidatedQuestion(String questionText, String answer, String category) {
        // Generate a unique ID for the custom question
        String questionId = "custom_" + UUID.randomUUID().toString();

        Question newQuestion = new Question(
                questionId,
                questionText,
                answer,
                category
        );

        customQuestions.add(newQuestion);
        saveCustomQuestionsToPrefs();

        Toast.makeText(this, "Question saved successfully!", Toast.LENGTH_SHORT).show();
        clearForm();

        // Send broadcast to notify other activities to refresh
        sendBroadcast(new Intent("CUSTOM_QUESTION_ADDED"));
    }

    private void saveCustomQuestionsToPrefs() {
        SharedPreferences prefs = getSharedPreferences("custom_questions", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        String questionsJson = convertQuestionsToJson(customQuestions);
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

    private void clearForm() {
        etQuestionTitle.setText("");
        etAnswer.setText("");
        spinnerCategory.setSelection(0);
        tvQuestionCounter.setText("0/150");
        tvAnswerCounter.setText("0/1000");
        tvQuestionCounter.setTextColor(getResources().getColor(R.color.text_secondary));
        tvAnswerCounter.setTextColor(getResources().getColor(R.color.text_secondary));
        etQuestionTitle.requestFocus();
    }
}