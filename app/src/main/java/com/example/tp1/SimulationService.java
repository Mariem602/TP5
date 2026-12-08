package com.example.tp1;

import android.app.Service;
import android.content.Intent;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import com.example.tp1.Task;
import com.example.tp1.TaskStore;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

// Service non lié : SAUVEGARDE des tâches dans un fichier texte (tasks_backup.txt).
// Le travail (simulé en 10 étapes de 1 s) se fait dans un thread séparé,
// puis le service s'arrête tout seul avec stopSelf().
public class SimulationService extends Service {

    private static final String TAG = "SimulationService";
    private Thread workerThread;

    @Override
    public IBinder onBind(Intent intent) {
        return null; // Service non lié
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d(TAG, "Service demarre");

        // Evite de lancer un 2e thread si le bouton est pressé plusieurs fois.
        if (workerThread != null && workerThread.isAlive()) {
            return START_STICKY;
        }

        // Copie des tâches faite sur le thread principal (la liste est modifiée par l'UI),
        // le thread secondaire travaille ensuite sur sa propre copie.
        final List<String> lignes = new ArrayList<>();
        for (Task t : TaskStore.tasks) {
        lignes.add((t.isDone() ? "[x] " : "[ ] ") + t.getName());
    }
        final File fichier = new File(getExternalFilesDir(null), "tasks_backup.txt");

        workerThread = new Thread(() -> {
        boolean termine = true;
        for (int i = 0; i < 10; i++) {
        Log.d(TAG, "Sauvegarde en cours : " + i);
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            termine = false;
            break;
        }
    }

        String message;
        if (termine) {
            try (FileWriter w = new FileWriter(fichier, false)) {
                for (String l : lignes) w.write(l + "\n");
                message = "Sauvegarde terminee : " + lignes.size() + " tache(s)";
            } catch (IOException e) {
                Log.e(TAG, "Erreur ecriture", e);
                message = "Echec de la sauvegarde";
            }
                final String m = message;
                // Un Toast doit être affiché depuis le thread principal.
                new Handler(Looper.getMainLooper()).post(() ->
                Toast.makeText(getApplicationContext(), m, Toast.LENGTH_LONG).show());
            }
            stopSelf();
        });
        workerThread.start();
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        if (workerThread != null) workerThread.interrupt();
        super.onDestroy();
    }
}