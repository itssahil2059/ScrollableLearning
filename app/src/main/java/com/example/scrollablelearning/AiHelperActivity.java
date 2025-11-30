package com.example.scrollablelearning;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

public class AiHelperActivity extends AppCompatActivity {

    private EditText aiQuestionEditText;
    private Button askButton;
    private TextView aiAnswerTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai_helper);

        aiQuestionEditText = findViewById(R.id.aiQuestionEditText);
        askButton = findViewById(R.id.askButton);
        aiAnswerTextView = findViewById(R.id.aiAnswerTextView);

        askButton.setOnClickListener(v -> {
            String question = aiQuestionEditText.getText().toString().trim();

            if (question.isEmpty()) {
                aiAnswerTextView.setText("Please type a question about what you're learning.");
                return;
            }

            String answer = buildLocalAiAnswer(question);
            aiAnswerTextView.setText(answer);
        });
    }

    // Simple logic to simulate an AI-style response (no real API yet)
    private String buildLocalAiAnswer(String question) {
        StringBuilder sb = new StringBuilder();
        sb.append("Here's how I would approach this:\n\n");
        sb.append("1. Identify the main concept you're stuck on in this question.\n");
        sb.append("2. Break it into 2–3 smaller ideas and write a one-line note for each.\n");
        sb.append("3. After watching the current video chunk, pause and answer:\n");
        sb.append("   • What is the key definition?\n");
        sb.append("   • What is the main example?\n");
        sb.append("   • Can you explain it in your own words?\n\n");
        sb.append("Based on your question:\n");
        sb.append("\"").append(question).append("\"\n\n");
        sb.append("Try to write 3 bullet-point notes under this video in your notebook or in the app's Notes feature.");

        return sb.toString();
    }
}
