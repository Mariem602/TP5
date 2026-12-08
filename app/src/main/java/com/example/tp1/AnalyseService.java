package com.example.tp1;

import android.app.Service;
import android.content.Intent;
import android.os.Bundle;
import android.os.IBinder;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.util.Log;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

// Service non lié : écoute la parole (micro en direct) avec SpeechRecognizer,
// extrait des préférences par mots-clés et les diffuse par broadcast ciblé.
// SpeechRecognizer doit rester sur le thread principal (cas de onStartCommand).
public class AnalyseService extends Service {

    private static final String TAG = "AnalyseService";

    // Doit être IDENTIQUE à l'action déclarée dans le manifeste pour RetourReceiver.
    public static final String ACTION_PREFERENCES =
            "com.example.tp1.PREFERENCES_ANALYSEES";

    // null = sa propre application. Pour une application externe : son applicationId.
    private static final String PACKAGE_DESTINATAIRE = null;

    private SpeechRecognizer recognizer;

    @Override
    public IBinder onBind(Intent intent) {
        return null; // Service non lié
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        lancerAnalyse();
        return START_NOT_STICKY;
    }

    private void lancerAnalyse() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            Log.e(TAG, "Reconnaissance vocale indisponible");
            stopSelf();
            return;
        }
        // Si une analyse est déjà en cours, on repart proprement.
        if (recognizer != null) {
            recognizer.destroy();
            recognizer = null;
        }
        recognizer = SpeechRecognizer.createSpeechRecognizer(this);
        recognizer.setRecognitionListener(new RecognitionListener() {
            @Override public void onReadyForSpeech(Bundle p) { Log.d(TAG, "Parlez maintenant"); }
            @Override public void onBeginningOfSpeech() { }
            @Override public void onRmsChanged(float rmsdB) { }
            @Override public void onBufferReceived(byte[] buffer) { }
            @Override public void onEndOfSpeech() { }
            @Override public void onPartialResults(Bundle p) { }
            @Override public void onEvent(int type, Bundle p) { }

            @Override public void onResults(Bundle results) {
                ArrayList<String> matches = results.getStringArrayList(
                        SpeechRecognizer.RESULTS_RECOGNITION);
                if (matches != null && !matches.isEmpty()) {
                    diffuserResultats(extrairePreferences(matches.get(0)));
                }
                terminer();
            }

            @Override public void onError(int error) {
                Log.e(TAG, "Erreur SpeechRecognizer : " + error);
                terminer();
            }
        });

        Intent reco = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        reco.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        reco.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "fr-FR");
        recognizer.startListening(reco);
    }

    private Map<String, String> extrairePreferences(String texte) {
        Map<String, String> prefs = new LinkedHashMap<>();
        prefs.put("texte", texte);
        String t = normaliser(texte);

        // {nom de la catégorie, mot-clé 1, mot-clé 2, ...}
        String[][] categories = {
                {"musique", "musique", "chanson", "concert", "guitare", "piano"},
                {"sport", "sport", "football", "foot", "tennis", "course",
                        "natation", "basket"},
                {"cinema", "cinema", "film", "serie"},
                {"lecture", "lecture", "livre", "lire", "roman"},
                {"voyage", "voyage", "voyager", "vacances", "plage"},
                {"cuisine", "cuisine", "cuisiner", "recette", "manger"},
                {"jeux", "jeu", "jeux", "jouer", "gaming"}
        };
        for (String[] cat : categories) {
            for (int i = 1; i < cat.length; i++) {
                if (t.contains(cat[i])) { prefs.put(cat[0], "oui"); break; }
            }
        }
        return prefs;
    }

    // Enlève les accents et met en minuscules : "Cinéma" -> "cinema".
    private static String normaliser(String s) {
        String n = Normalizer.normalize(s, Normalizer.Form.NFD);
        return n.replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .toLowerCase(Locale.ROOT);
    }

    private void diffuserResultats(Map<String, String> preferences) {
        Intent i = new Intent(ACTION_PREFERENCES);
        for (Map.Entry<String, String> e : preferences.entrySet()) {
            i.putExtra(e.getKey(), e.getValue());
        }
        // Broadcast ciblé : seule l'application destinataire le reçoit.
        i.setPackage(PACKAGE_DESTINATAIRE != null
                ? PACKAGE_DESTINATAIRE : getPackageName());
        sendBroadcast(i);
    }

    private void terminer() {
        if (recognizer != null) { recognizer.destroy(); recognizer = null; }
        stopSelf();
    }

    @Override
    public void onDestroy() {
        if (recognizer != null) { recognizer.destroy(); recognizer = null; }
        super.onDestroy();
    }
}