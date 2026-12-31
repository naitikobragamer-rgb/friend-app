package com.friend.app;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int VOICE = 1;
    private TextView reply;
    private TextToSpeech tts;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setPadding(48, 48, 48, 48);

        reply = new TextView(this);
        reply.setTextSize(22);
        reply.setGravity(Gravity.CENTER);
        reply.setText("Radhe Radhe! Main tumhara Friend hoon.");

        Button talk = new Button(this);
        talk.setText("Bolo");
        talk.setOnClickListener(v -> listen());

        box.addView(reply);
        box.addView(talk);
        setContentView(box);

        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) tts.setLanguage(new Locale("hi", "IN"));
        });
    }

    private void listen() {
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-IN");
        try {
            startActivityForResult(i, VOICE);
        } catch (ActivityNotFoundException e) {
            say("Is phone mein voice input nahi mila.");
        }
    }

    @Override
    protected void onActivityResult(int code, int result, Intent data) {
        super.onActivityResult(code, result, data);
        if (code != VOICE || result != RESULT_OK || data == null) return;
        ArrayList<String> words = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
        if (words != null && !words.isEmpty()) handle(words.get(0).toLowerCase(Locale.ROOT));
    }

    private void handle(String text) {
        if (text.contains("wifi") || text.contains("wi-fi")) {
            open(Settings.ACTION_WIFI_SETTINGS, "Wifi khol raha hoon.");
        } else if (text.contains("bluetooth")) {
            open(Settings.ACTION_BLUETOOTH_SETTINGS, "Bluetooth khol raha hoon.");
        } else if (text.contains("setting")) {
            open(Settings.ACTION_SETTINGS, "Settings khol raha hoon.");
        } else if (text.contains("sad") || text.contains("dukhi") || text.contains("pareshan")) {
            say("Main sun raha hoon. Gehri saans lo, aur kisi apne se bhi baat karo.");
        } else {
            say("Tumne kaha: " + text + ". Ye abhi main seekh raha hoon.");
        }
    }

    private void open(String action, String message) {
        say(message);
        try {
            startActivity(new Intent(action));
        } catch (ActivityNotFoundException e) {
            say("Ye setting is phone mein nahi khul rahi.");
        }
    }

    private void say(String message) {
        reply.setText(message);
        if (tts != null) tts.speak(message, TextToSpeech.QUEUE_FLUSH, null, "friend");
    }

    @Override
    protected void onDestroy() {
        if (tts != null) tts.shutdown();
        super.onDestroy();
    }
}
