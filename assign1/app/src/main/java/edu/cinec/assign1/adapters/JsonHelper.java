package edu.cinec.assign1.adapters;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.JsonReader;
import edu.cinec.assign1.models.Question;
import edu.cinec.assign1.R;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class JsonHelper {

    public static List<Question> loadQuestionsFromJson(Context context) {
        List<Question> questions = new ArrayList<>();

        // Load from JSON file
        List<Question> jsonQuestions = loadFromJsonFile(context);

        // Load from SharedPreferences (custom questions)
        List<Question> customQuestions = loadCustomQuestions(context);

        // Combine both lists
        questions.addAll(jsonQuestions);
        questions.addAll(customQuestions);

        return questions;
    }

    private static List<Question> loadFromJsonFile(Context context) {
        List<Question> questions = new ArrayList<>();

        try {
            InputStream is = context.getResources().openRawResource(R.raw.questions);
            JsonReader reader = new JsonReader(new InputStreamReader(is, "UTF-8"));

            reader.beginArray();
            while (reader.hasNext()) {
                questions.add(readQuestion(reader));
            }
            reader.endArray();
            reader.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return questions;
    }

    private static Question readQuestion(JsonReader reader) throws Exception {
        String id = "";
        String question = "";
        String answer = "";
        String category = "";

        reader.beginObject();
        while (reader.hasNext()) {
            String name = reader.nextName();
            switch (name) {
                case "id":
                    id = reader.nextString();
                    break;
                case "question":
                    question = reader.nextString();
                    break;
                case "answer":
                    answer = reader.nextString();
                    break;
                case "category":
                    category = reader.nextString();
                    break;
                default:
                    reader.skipValue();
                    break;
            }
        }
        reader.endObject();

        return new Question(id, question, answer, category);
    }

    private static List<Question> loadCustomQuestions(Context context) {
        List<Question> questions = new ArrayList<>();
        SharedPreferences prefs = context.getSharedPreferences("custom_questions", Context.MODE_PRIVATE);
        String questionsJson = prefs.getString("questions", "[]");

        try {
            JSONArray jsonArray = new JSONArray(questionsJson);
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
}