package com.rohit.mypersonalai;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.Manifest;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.RecognitionListener;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.LinearLayout;
import android.graphics.Color;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity {

    private TextView status;
    private TextView heard;
    private SpeechRecognizer recognizer;
    private TextToSpeech speaker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(35, 70, 35, 35);
        layout.setGravity(1);
        layout.setBackgroundColor(Color.rgb(12, 18, 35));

        TextView title = new TextView(this);
        title.setText("MY PERSONAL AI");
        title.setTextColor(Color.WHITE);
        title.setTextSize(27);
        title.setGravity(17);

        TextView subtitle = new TextView(this);
        subtitle.setText("Your assistant is ready");
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setTextSize(16);
        subtitle.setGravity(17);

        status = new TextView(this);
        status.setText("Hello! I am Rohit.");
        status.setTextColor(Color.WHITE);
        status.setTextSize(21);
        status.setGravity(17);
        status.setPadding(10, 70, 10, 25);

        heard = new TextView(this);
        heard.setText("Tap the microphone and say Rohit");
        heard.setTextColor(Color.LTGRAY);
        heard.setTextSize(16);
        heard.setGravity(17);
        heard.setPadding(10, 15, 10, 30);

        Button mic = new Button(this);
        mic.setText("🎙  TAP TO TALK");
        mic.setTextSize(18);

        layout.addView(title);
        layout.addView(subtitle);
        layout.addView(status);
        layout.addView(heard);
        layout.addView(mic);

        setContentView(layout);

        speaker = new TextToSpeech(this, result -> {
            if (result == TextToSpeech.SUCCESS) {
                speaker.setLanguage(Locale.getDefault());
            }
        });

        mic.setOnClickListener(v -> startListening());
    }

    private void startListening() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                new String[]{Manifest.permission.RECORD_AUDIO}, 101);
            return;
        }

        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            status.setText("Speech recognition is unavailable.");
            return;
        }

        if (recognizer != null) recognizer.destroy();

        recognizer = SpeechRecognizer.createSpeechRecognizer(this);

        recognizer.setRecognitionListener(new RecognitionListener() {
            @Override public void onReadyForSpeech(Bundle params) {
                status.setText("Listening...");
            }
            @Override public void onBeginningOfSpeech() {}
            @Override public void onRmsChanged(float rmsdB) {}
            @Override public void onBufferReceived(byte[] buffer) {}
            @Override public void onEndOfSpeech() {
                status.setText("Processing...");
            }
            @Override public void onError(int error) {
                status.setText("Didn't catch that. Try again.");
            }
            @Override public void onResults(Bundle results) {
                ArrayList<String> matches =
                    results.getStringArrayList(
                        SpeechRecognizer.RESULTS_RECOGNITION);

                if (matches != null && !matches.isEmpty()) {
                    String command = matches.get(0);
                    heard.setText("You said: " + command);

                    if (command.toLowerCase(Locale.ROOT).contains("rohit")) {
                        reply("Yes, I'm here!");
                    } else {
                        reply("I heard you say " + command);
                    }
                }
            }
            @Override public void onPartialResults(Bundle partialResults) {}
            @Override public void onEvent(int eventType, Bundle params) {}
        });

        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
        intent.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1);

        recognizer.startListening(intent);
    }

    private void reply(String message) {
        status.setText(message);
        if (speaker != null) {
            speaker.speak(message, TextToSpeech.QUEUE_FLUSH, null, "rohit_reply");
        }
    }

    @Override
    protected void onDestroy() {
        if (recognizer != null) recognizer.destroy();
        if (speaker != null) speaker.shutdown();
        super.onDestroy();
    }
}
