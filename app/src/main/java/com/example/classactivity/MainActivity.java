package com.example.classactivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class MainActivity extends AppCompatActivity {

    private EditText etNoteTitle, etNoteContent;
    private Button btnSaveNote, btnGoToQuiz;
    private LinearLayout notesContainer;
    private SharedPreferences sharedPreferences;
    private static final String PREFS_NAME = "StudyAppPrefs";
    private static final String NOTES_KEY = "notes";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize SharedPreferences
        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        // Initialize views
        etNoteTitle = findViewById(R.id.etNoteTitle);
        etNoteContent = findViewById(R.id.etNoteContent);
        btnSaveNote = findViewById(R.id.btnSaveNote);
        btnGoToQuiz = findViewById(R.id.btnGoToQuiz);
        notesContainer = findViewById(R.id.notesContainer);

        // Load existing notes
        loadNotes();

        // Save note button
        btnSaveNote.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveNote();
            }
        });

        // Go to quiz button
        btnGoToQuiz.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, QuizActivity.class);
                startActivity(intent);
            }
        });
    }

    // Feature 1: Create and Save Notes
    private void saveNote() {
        String title = etNoteTitle.getText().toString().trim();
        String content = etNoteContent.getText().toString().trim();

        if (title.isEmpty() || content.isEmpty()) {
            Toast.makeText(this, "Please fill both fields", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            JSONArray notesArray = getNotes();
            JSONObject newNote = new JSONObject();
            newNote.put("id", System.currentTimeMillis());
            newNote.put("title", title);
            newNote.put("content", content);
            newNote.put("timestamp", System.currentTimeMillis());

            notesArray.put(newNote);

            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putString(NOTES_KEY, notesArray.toString());
            editor.apply();

            etNoteTitle.setText("");
            etNoteContent.setText("");

            Toast.makeText(this, "Note saved!", Toast.LENGTH_SHORT).show();
            loadNotes();

        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error saving note", Toast.LENGTH_SHORT).show();
        }
    }

    // Feature 2: View Notes
    private void loadNotes() {
        notesContainer.removeAllViews();

        try {
            JSONArray notesArray = getNotes();

            if (notesArray.length() == 0) {
                TextView emptyText = new TextView(this);
                emptyText.setText("No notes yet. Create your first note!");
                emptyText.setPadding(16, 16, 16, 16);
                notesContainer.addView(emptyText);
                return;
            }

            for (int i = 0; i < notesArray.length(); i++) {
                final JSONObject note = notesArray.getJSONObject(i);
                final long noteId = note.getLong("id");

                // Create note card
                LinearLayout noteCard = new LinearLayout(this);
                noteCard.setOrientation(LinearLayout.VERTICAL);
                noteCard.setPadding(32, 32, 32, 32);
                noteCard.setBackgroundResource(android.R.drawable.dialog_holo_light_frame);

                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
                params.setMargins(0, 0, 0, 24);
                noteCard.setLayoutParams(params);

                // Title
                TextView titleView = new TextView(this);
                titleView.setText(note.getString("title"));
                titleView.setTextSize(18);
                titleView.setTextColor(getResources().getColor(android.R.color.black));
                titleView.setPadding(0, 0, 0, 8);
                noteCard.addView(titleView);

                // Content
                TextView contentView = new TextView(this);
                contentView.setText(note.getString("content"));
                contentView.setTextSize(14);
                contentView.setPadding(0, 0, 0, 8);
                noteCard.addView(contentView);

                // Delete button - Feature 3
                Button deleteBtn = new Button(this);
                deleteBtn.setText("Delete");
                deleteBtn.setBackgroundColor(getResources().getColor(android.R.color.holo_red_light));
                deleteBtn.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        deleteNote(noteId);
                    }
                });
                noteCard.addView(deleteBtn);

                notesContainer.addView(noteCard);
            }

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    // Feature 3: Delete Notes
    private void deleteNote(long noteId) {
        try {
            JSONArray notesArray = getNotes();
            JSONArray newArray = new JSONArray();

            for (int i = 0; i < notesArray.length(); i++) {
                JSONObject note = notesArray.getJSONObject(i);
                if (note.getLong("id") != noteId) {
                    newArray.put(note);
                }
            }

            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putString(NOTES_KEY, newArray.toString());
            editor.apply();

            Toast.makeText(this, "Note deleted", Toast.LENGTH_SHORT).show();
            loadNotes();

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private JSONArray getNotes() {
        String notesJson = sharedPreferences.getString(NOTES_KEY, "[]");
        try {
            return new JSONArray(notesJson);
        } catch (JSONException e) {
            return new JSONArray();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadNotes();
    }
}
