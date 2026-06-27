package com.example.mind_mate;

import android.app.AlarmManager;
import android.app.AlertDialog;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.media.MediaRecorder;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class JournalActivity extends BaseActivity {

    Button btnRecord, btnStop, btnView, btnDelete, btnSaveText, btnSetReminder;
    TextView status;
    EditText etJournalText;
    ListView deleteListView;

    MediaRecorder recorder;
    String voicePath;
    ArrayList<String> recordingsList;
    ArrayAdapter<String> adapter;

    FirebaseFirestore db;
    FirebaseStorage storage;
    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_journal);

        btnRecord = findViewById(R.id.btnRecord);
        btnStop = findViewById(R.id.btnStop);
        btnView = findViewById(R.id.btnViewRecordings);
        btnDelete = findViewById(R.id.btnDeleteRecordings);
        btnSaveText = findViewById(R.id.btnSaveText);
        btnSetReminder = findViewById(R.id.btnSetReminder);
        status = findViewById(R.id.status);
        etJournalText = findViewById(R.id.etJournalText);
        deleteListView = findViewById(R.id.deleteListView);

        db = FirebaseFirestore.getInstance();
        storage = FirebaseStorage.getInstance();
        auth = FirebaseAuth.getInstance();

        recordingsList = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, recordingsList);
        deleteListView.setAdapter(adapter);

        btnRecord.setOnClickListener(v -> startRecording());
        btnStop.setOnClickListener(v -> stopRecording());
        btnView.setOnClickListener(v -> startActivity(new Intent(this, RecordingsActivity.class)));
        btnSaveText.setOnClickListener(v -> saveTextJournal());
        btnSetReminder.setOnClickListener(v -> showTimePickerForReminder());

        btnDelete.setOnClickListener(v -> {
            if (deleteListView.getVisibility() == View.GONE) {
                loadRecordings();
                deleteListView.setVisibility(View.VISIBLE);
                btnDelete.setText(R.string.btn_hide_recordings);
            } else {
                deleteListView.setVisibility(View.GONE);
                btnDelete.setText(R.string.btn_delete_recordings);
            }
        });

        deleteListView.setOnItemClickListener((parent, view, position, id) -> showDeleteDialog(position));

        setupCommonButtons();
    }

    private void saveTextJournal() {
        String text = etJournalText.getText().toString().trim();
        if (text.isEmpty()) {
            Toast.makeText(this, "Please write something first", Toast.LENGTH_SHORT).show();
            return;
        }

        String timestamp = String.valueOf(System.currentTimeMillis());
        String fileName = "journal_" + timestamp + ".txt";
        File file = new File(getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), fileName);

        try (FileOutputStream fos = new FileOutputStream(file)) {
            fos.write(text.getBytes());
            etJournalText.setText("");
            Toast.makeText(this, "Journal saved locally", Toast.LENGTH_SHORT).show();
            
            if (auth.getCurrentUser() != null) {
                String userId = auth.getCurrentUser().getUid();
                Map<String, Object> journalData = new HashMap<>();
                journalData.put("content", text);
                journalData.put("timestamp", com.google.firebase.Timestamp.now());
                journalData.put("type", "text");

                db.collection("users").document(userId).collection("journals")
                        .add(journalData)
                        .addOnSuccessListener(doc -> Toast.makeText(this, "Synced with Firebase", Toast.LENGTH_SHORT).show());
            }
        } catch (IOException e) {
            Toast.makeText(this, "Save failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void startRecording() {
        voicePath = getExternalFilesDir(Environment.DIRECTORY_MUSIC) + "/voice_note_" + System.currentTimeMillis() + ".3gp";
        recorder = new MediaRecorder();
        recorder.setAudioSource(MediaRecorder.AudioSource.MIC);
        recorder.setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP);
        recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB);
        recorder.setOutputFile(voicePath);

        try {
            recorder.prepare();
            recorder.start();
            status.setText(R.string.status_recording);
        } catch (IOException e) {
            status.setText(getString(R.string.status_error, e.getMessage()));
        }
    }

    private void stopRecording() {
        if (recorder != null) {
            try {
                recorder.stop();
                recorder.release();
                recorder = null;
                status.setText("Voice note saved!");
                uploadVoiceToFirebase(voicePath);
                if (deleteListView.getVisibility() == View.VISIBLE) {
                    loadRecordings();
                }
            } catch (RuntimeException e) {
                recorder.release();
                recorder = null;
            }
        }
    }

    private void uploadVoiceToFirebase(String path) {
        if (auth.getCurrentUser() == null) return;

        Uri file = Uri.fromFile(new File(path));
        String userId = auth.getCurrentUser().getUid();
        StorageReference voiceRef = storage.getReference().child("users/" + userId + "/voice_notes/" + file.getLastPathSegment());

        voiceRef.putFile(file)
                .addOnSuccessListener(taskSnapshot -> {
                    Toast.makeText(JournalActivity.this, "Voice note synced to Cloud", Toast.LENGTH_SHORT).show();
                    Map<String, Object> voiceData = new HashMap<>();
                    voiceData.put("fileName", file.getLastPathSegment());
                    voiceData.put("timestamp", com.google.firebase.Timestamp.now());
                    voiceData.put("type", "voice");
                    db.collection("users").document(userId).collection("journals").add(voiceData);
                })
                .addOnFailureListener(e -> Toast.makeText(JournalActivity.this, "Cloud sync failed", Toast.LENGTH_SHORT).show());
    }

    private void showTimePickerForReminder() {
        Calendar currentTime = Calendar.getInstance();
        int hour = currentTime.get(Calendar.HOUR_OF_DAY);
        int minute = currentTime.get(Calendar.MINUTE);

        TimePickerDialog timePicker = new TimePickerDialog(this, (view, hourOfDay, selectedMinute) -> {
            setReminder(hourOfDay, selectedMinute);
        }, hour, minute, true);
        timePicker.setTitle("Select Reminder Time");
        timePicker.show();
    }

    private void setReminder(int hour, int minute) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);

        if (calendar.before(Calendar.getInstance())) {
            calendar.add(Calendar.DATE, 1);
        }

        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(this, ReminderReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(this, 100, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        if (alarmManager != null) {
            alarmManager.setRepeating(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), AlarmManager.INTERVAL_DAY, pendingIntent);
            Toast.makeText(this, R.string.reminder_set, Toast.LENGTH_SHORT).show();
        }
    }

    private void loadRecordings() {
        recordingsList.clear();
        File dir = getExternalFilesDir(Environment.DIRECTORY_MUSIC);
        if (dir != null && dir.exists()) {
            File[] files = dir.listFiles();
            if (files != null) {
                for (File file : files) {
                    recordingsList.add(file.getName());
                }
            }
        }
        adapter.notifyDataSetChanged();
    }

    private void showDeleteDialog(int position) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_delete_title)
                .setMessage(R.string.dialog_delete_msg)
                .setPositiveButton(R.string.btn_delete, (dialog, which) -> deleteFile(position))
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }

    private void deleteFile(int position) {
        File dir = getExternalFilesDir(Environment.DIRECTORY_MUSIC);
        if (dir != null) {
            File file = new File(dir, recordingsList.get(position));
            if (file.exists()) {
                file.delete();
            }
            recordingsList.remove(position);
            adapter.notifyDataSetChanged();
        }
    }
}
