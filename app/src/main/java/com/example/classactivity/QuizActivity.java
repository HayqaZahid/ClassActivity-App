package com.example.classactivity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class QuizActivity extends AppCompatActivity {

    private EditText etQuestion, etAnswer;
    private Button btnAddQuestion, btnTakeQuiz, btnBack;
    private LinearLayout quizContainer;
    private SharedPreferences sharedPreferences;
    private static final String PREFS_NAME = "StudyAppPrefs";
    private static final String QUIZ_KEY = "quiz_questions";
    private static final String RESULTS_KEY = "quiz_results";

    private boolean isTakingQuiz = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        etQuestion = findViewById(R.id.etQuestion);
        etAnswer = findViewById(R.id.etAnswer);
        btnAddQuestion = findViewById(R.id.btnAddQuestion);
        btnTakeQuiz = findViewById(R.id.btnTakeQuiz);
        btnBack = findViewById(R.id.btnBack);
        quizContainer = findViewById(R.id.quizContainer);

        loadQuizView();

        btnAddQuestion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addQuestion();
            }
        });

        btnTakeQuiz.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!isTakingQuiz) {
                    startTakingQuiz();
                } else {
                    submitQuiz();
                }
            }
        });

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void addQuestion() {
        String question = etQuestion.getText().toString().trim();
        String answer = etAnswer.getText().toString().trim();

        if (question.isEmpty() || answer.isEmpty()) {
            Toast.makeText(this, "Please fill both fields", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            JSONArray quizArray = getQuizQuestions();
            JSONObject newQuestion = new JSONObject();
            newQuestion.put("question", question);
            newQuestion.put("answer", answer);

            quizArray.put(newQuestion);

            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putString(QUIZ_KEY, quizArray.toString());
            editor.apply();

            etQuestion.setText("");
            etAnswer.setText("");

            Toast.makeText(this, "Question added!", Toast.LENGTH_SHORT).show();
            loadQuizView();

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void startTakingQuiz() {
        JSONArray quizArray = getQuizQuestions();

        if (quizArray.length() == 0) {
            Toast.makeText(this, "Please add questions first", Toast.LENGTH_SHORT).show();
            return;
        }

        isTakingQuiz = true;
        etQuestion.setVisibility(View.GONE);
        etAnswer.setVisibility(View.GONE);
        btnAddQuestion.setVisibility(View.GONE);
        btnTakeQuiz.setText("Submit Quiz");

        quizContainer.removeAllViews();

        try {
            for (int i = 0; i < quizArray.length(); i++) {
                JSONObject q = quizArray.getJSONObject(i);

                LinearLayout questionCard = new LinearLayout(this);
                questionCard.setOrientation(LinearLayout.VERTICAL);
                questionCard.setPadding(32, 32, 32, 32);

                TextView questionText = new TextView(this);
                questionText.setText((i + 1) + ". " + q.getString("question"));
                questionText.setTextSize(16);
                questionText.setPadding(0, 0, 0, 16);
                questionCard.addView(questionText);

                EditText answerInput = new EditText(this);
                answerInput.setHint("Your answer");
                answerInput.setId(View.generateViewId());
                answerInput.setTag(i);
                questionCard.addView(answerInput);

                quizContainer.addView(questionCard);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void submitQuiz() {
        JSONArray quizArray = getQuizQuestions();
        int correct = 0;
        int total = quizArray.length();

        try {
            for (int i = 0; i < quizContainer.getChildCount(); i++) {
                LinearLayout card = (LinearLayout) quizContainer.getChildAt(i);
                EditText answerInput = (EditText) card.getChildAt(1);
                String userAnswer = answerInput.getText().toString().trim().toLowerCase();

                JSONObject q = quizArray.getJSONObject(i);
                String correctAnswer = q.getString("answer").toLowerCase();

                if (userAnswer.equals(correctAnswer)) {
                    correct++;
                }
            }

            // Save result
            JSONArray results = getQuizResults();
            JSONObject result = new JSONObject();
            result.put("score", correct);
            result.put("total", total);
            result.put("timestamp", System.currentTimeMillis());
            results.put(result);

            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putString(RESULTS_KEY, results.toString());
            editor.apply();

            Toast.makeText(this, "Score: " + correct + "/" + total, Toast.LENGTH_LONG).show();

            isTakingQuiz = false;
            etQuestion.setVisibility(View.VISIBLE);
            etAnswer.setVisibility(View.VISIBLE);
            btnAddQuestion.setVisibility(View.VISIBLE);
            btnTakeQuiz.setText("Take Quiz");
            loadQuizView();

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void loadQuizView() {
        if (isTakingQuiz) return;

        quizContainer.removeAllViews();

        JSONArray quizArray = getQuizQuestions();

        if (quizArray.length() == 0) {
            TextView emptyText = new TextView(this);
            emptyText.setText("No questions yet. Add some questions!");
            emptyText.setPadding(16, 16, 16, 16);
            quizContainer.addView(emptyText);
        } else {
            TextView title = new TextView(this);
            title.setText("Quiz Questions (" + quizArray.length() + ")");
            title.setTextSize(18);
            title.setPadding(16, 16, 16, 16);
            quizContainer.addView(title);
        }

        // Show results
        JSONArray results = getQuizResults();
        if (results.length() > 0) {
            TextView resultsTitle = new TextView(this);
            resultsTitle.setText("\nPrevious Results:");
            resultsTitle.setTextSize(16);
            resultsTitle.setPadding(16, 32, 16, 8);
            quizContainer.addView(resultsTitle);

            try {
                for (int i = results.length() - 1; i >= Math.max(0, results.length() - 3); i--) {
                    JSONObject result = results.getJSONObject(i);
                    TextView resultView = new TextView(this);
                    resultView.setText("Score: " + result.getInt("score") + "/" + result.getInt("total"));
                    resultView.setPadding(16, 8, 16, 8);
                    quizContainer.addView(resultView);
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
    }

    private JSONArray getQuizQuestions() {
        String json = sharedPreferences.getString(QUIZ_KEY, "[]");
        try {
            return new JSONArray(json);
        } catch (JSONException e) {
            return new JSONArray();
        }
    }

    private JSONArray getQuizResults() {
        String json = sharedPreferences.getString(RESULTS_KEY, "[]");
        try {
            return new JSONArray(json);
        } catch (JSONException e) {
            return new JSONArray();
        }
    }
}