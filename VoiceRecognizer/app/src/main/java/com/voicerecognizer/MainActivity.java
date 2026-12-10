package com.voicerecognizer;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity {

    private static final int PERMISSION_REQUEST_CODE = 100;

    private Button btnRecord;
    private TextView tvResult;
    private SpeechRecognizer speechRecognizer;
    private Intent recognizerIntent;
    private boolean isListening = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnRecord = findViewById(R.id.btnRecord);
        tvResult = findViewById(R.id.tvResult);

        checkPermissions();

        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this);
        speechRecognizer.setRecognitionListener(new MyRecognitionListener());

        recognizerIntent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        recognizerIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        recognizerIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
        recognizerIntent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Говорите...");

        btnRecord.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isListening) {
                    stopListening();
                } else {
                    startListening();
                }
            }
        });
    }

    private void checkPermissions() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                    new String[]{Manifest.permission.RECORD_AUDIO},
                    PERMISSION_REQUEST_CODE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions,
                                           int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Разрешение получено", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Нужно разрешение на запись аудио", Toast.LENGTH_LONG).show();
            }
        }
    }

    private void startListening() {
        if (SpeechRecognizer.isRecognitionAvailable(this)) {
            isListening = true;
            btnRecord.setText("Стоп");
            tvResult.setText("Слушаю...");
            speechRecognizer.startListening(recognizerIntent);
        } else {
            Toast.makeText(this, "Распознавание речи недоступно на этом устройстве",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void stopListening() {
        isListening = false;
        btnRecord.setText("Запись");
        speechRecognizer.stopListening();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (speechRecognizer != null) {
            speechRecognizer.destroy();
        }
    }

    private class MyRecognitionListener implements RecognitionListener {

        @Override
        public void onReadyForSpeech(Bundle params) {
        }

        @Override
        public void onBeginningOfSpeech() {
        }

        @Override
        public void onRmsChanged(float rmsdB) {
        }

        @Override
        public void onBufferReceived(byte[] buffer) {
        }

        @Override
        public void onEndOfSpeech() {
            isListening = false;
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    btnRecord.setText("Запись");
                }
            });
        }

        @Override
        public void onError(int error) {
            isListening = false;
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    btnRecord.setText("Запись");
                    String errorMsg = "Ошибка: ";
                    switch (error) {
                        case SpeechRecognizer.ERROR_AUDIO:
                            errorMsg += "проблема с аудио";
                            break;
                        case SpeechRecognizer.ERROR_CLIENT:
                            errorMsg += "ошибка клиента";
                            break;
                        case SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS:
                            errorMsg += "нет разрешений";
                            break;
                        case SpeechRecognizer.ERROR_NETWORK:
                            errorMsg += "нет сети";
                            break;
                        case SpeechRecognizer.ERROR_NETWORK_TIMEOUT:
                            errorMsg += "таймаут сети";
                            break;
                        case SpeechRecognizer.ERROR_NO_MATCH:
                            errorMsg += "ничего не распознано";
                            break;
                        case SpeechRecognizer.ERROR_RECOGNIZER_BUSY:
                            errorMsg += "распознаватель занят";
                            break;
                        case SpeechRecognizer.ERROR_SERVER:
                            errorMsg += "ошибка сервера";
                            break;
                        case SpeechRecognizer.ERROR_SPEECH_TIMEOUT:
                            errorMsg += "слишком тихо";
                            break;
                        default:
                            errorMsg += error;
                            break;
                    }
                    tvResult.setText(errorMsg);
                }
            });
        }

        @Override
        public void onResults(Bundle results) {
            isListening = false;
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    btnRecord.setText("Запись");
                    ArrayList<String> matches = results
                            .getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                    if (matches != null && !matches.isEmpty()) {
                        tvResult.setText(matches.get(0));
                    }
                }
            });
        }

        @Override
        public void onPartialResults(Bundle partialResults) {
            ArrayList<String> matches = partialResults
                    .getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
            if (matches != null && !matches.isEmpty()) {
                final String partialText = matches.get(0);
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        tvResult.setText("... " + partialText);
                    }
                });
            }
        }

        @Override
        public void onEvent(int eventType, Bundle params) {
        }
    }
}
