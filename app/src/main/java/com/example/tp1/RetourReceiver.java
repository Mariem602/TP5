package com.example.tp1;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import com.example.tp1.Task;
import com.example.tp1.TaskStore;

// Reçoit le broadcast d'AnalyseService (même action que dans le manifeste).
// Intégration au projet = DICTÉE VOCALE : la phrase prononcée devient une tâche,
// suivie des centres d'intérêt détectés sous forme de tags (#sport, #musique...).
public class RetourReceiver extends BroadcastReceiver {

    private static final String TAG = "RetourReceiver";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null
                || !AnalyseService.ACTION_PREFERENCES.equals(intent.getAction())) {
            return;
        }
        Bundle extras = intent.getExtras();
        if (extras == null || extras.isEmpty()) {
            Log.d(TAG, "Broadcast recu sans donnees");
            return;
        }

        String texte = extras.getString("texte");
        StringBuilder tags = new StringBuilder();
        StringBuilder sb = new StringBuilder();
        for (String key : extras.keySet()) {
            String value = extras.getString(key);
            sb.append(key).append(" = ").append(value).append("\n");
            // "texte" = phrase brute ; les autres clés = catégories détectées.
            if (!"texte".equals(key) && "oui".equals(value)) {
                tags.append(" #").append(key);
            }
        }
        Log.d(TAG, "Preferences recues :\n" + sb);

        if (texte != null && !texte.trim().isEmpty()) {
            String nom = capitaliser(texte.trim()) + tags;
            TaskStore.tasks.add(new Task(nom));
            Toast.makeText(context, "Tache ajoutee : " + nom, Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(context, "Preferences analysees :\n" + sb.toString().trim(),
                    Toast.LENGTH_LONG).show();
        }
        // ListActivity.onResume() rafraîchit la liste au retour.
    }

    private static String capitaliser(String s) {
        return s.substring(0, 1).toUpperCase() + s.substring(1);
    }
}