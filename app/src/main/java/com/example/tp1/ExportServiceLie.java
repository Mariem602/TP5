package com.example.tp1;

import android.app.Service;
import android.content.Intent;
import android.os.Binder;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.util.Log;

import com.example.tp1.Task;
import com.example.tp1.TaskStore;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

// Service LIE avancé (Atelier 5, version corrigée) : exporte les tâches en CSV
// sur un thread secondaire et notifie l'Activity par un listener.
// Hybride : démarré (startService) ET lié (bindService) => l'export survit à la rotation.
public class ExportServiceLie extends Service {

    private static final String TAG = "ExportServiceLie";

    /** Callbacks vers l'Activity. Toujours appelés sur le thread principal. */
    public interface Ecouteur {
        void onProgression(int etape, int total);
        void onTermine(String resultat);
        void onErreur(String message);
        void onAnnule();
    }

    private enum Etat { INACTIF, EN_COURS, TERMINE, ANNULE, ERREUR }

    public class LocalBinder extends Binder {
        public ExportServiceLie getService() {
            return ExportServiceLie.this;
        }
    }

    private final IBinder binder = new LocalBinder();
    private final Handler uiHandler = new Handler(Looper.getMainLooper());

    // Tous ces champs sont utilisés sur le thread principal uniquement.
    private Ecouteur ecouteur;
    private Thread workerThread;
    private Etat etat = Etat.INACTIF;
    private int etapeCourante = 0;
    private int totalEtapes = 0;
    private String detail = null; // résultat ou message d'erreur
    private int idTache = 0;      // identifie la tâche valide

    // ---------- Cycle de vie ----------

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "onCreate");
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d(TAG, "onStartCommand");
        demarrerTache();
        return START_NOT_STICKY; // tâche ponctuelle : pas de redémarrage après un kill
    }

    @Override
    public IBinder onBind(Intent intent) {
        Log.d(TAG, "onBind");
        return binder;
    }

    @Override
    public boolean onUnbind(Intent intent) {
        Log.d(TAG, "onUnbind");
        ecouteur = null;
        return true; // demande un onRebind() à la prochaine liaison
    }

    @Override
    public void onRebind(Intent intent) {
        Log.d(TAG, "onRebind");
        super.onRebind(intent);
    }

    @Override
    public void onDestroy() {
        Log.d(TAG, "onDestroy");
        ecouteur = null;
        idTache++; // invalide les messages restants
        if (workerThread != null) workerThread.interrupt();
        uiHandler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    // ---------- Méthodes publiques (appelées par l'Activity via le binder) ----------

    /** Enregistre le listener et lui renvoie immédiatement l'état courant. */
    public void attacherEcouteur(Ecouteur e) {
        ecouteur = e;
        notifier();
    }

    public void detacherEcouteur() {
        ecouteur = null;
    }

    public boolean estEnCours() {
        return etat == Etat.EN_COURS;
    }

    /** Annule l'export en cours (bouton "Annuler"). */
    public void annuler() {
        if (!estEnCours()) return;
        workerThread.interrupt();
        finir(idTache, Etat.ANNULE, null);
    }

    // ---------- Travail ----------

    private void demarrerTache() {
        if (estEnCours()) return; // idempotent : onStartCommand peut être appelée plusieurs fois

        // Copie faite sur le thread principal : la liste appartient à l'UI,
        // le worker travaille sur sa propre copie.
        final List<String> lignes = new ArrayList<>();
        for (Task t : TaskStore.tasks) {
            lignes.add("\"" + t.getName().replace("\"", "\"\"") + "\","
                    + (t.isDone() ? "oui" : "non"));
        }

        etapeCourante = 0;
        detail = null;
        final int id = ++idTache;

        if (lignes.isEmpty()) {
            etat = Etat.ERREUR;
            detail = "Aucune tache a exporter";
            notifier();
            stopSelf();
            return;
        }

        etat = Etat.EN_COURS;
        final int total = lignes.size();
        totalEtapes = total;
        final File fichier = new File(getExternalFilesDir(null), "tasks_export.csv");

        workerThread = new Thread(() -> {
            try (FileWriter w = new FileWriter(fichier, false)) {
                w.write("nom,termine\n");
                for (int i = 1; i <= total; i++) {
                    Thread.sleep(400); // simule un travail long
                    w.write(lignes.get(i - 1) + "\n");
                    final int etape = i;
                    uiHandler.post(() -> publierProgression(id, etape));
                }
                final String chemin = fichier.getAbsolutePath();
                uiHandler.post(() -> finir(id, Etat.TERMINE, chemin));
            } catch (InterruptedException ex) {
                // Annulation demandée : le thread se termine
            } catch (IOException ex) {
                final String msg = String.valueOf(ex.getMessage());
                uiHandler.post(() -> finir(id, Etat.ERREUR, msg));
            }
        }, "export-worker");
        workerThread.start();
        notifier();
    }

    private void publierProgression(int id, int etape) {
        if (id != idTache || !estEnCours()) return; // message obsolète
        etapeCourante = etape;
        notifier();
    }

    private void finir(int id, Etat nouvelEtat, String info) {
        if (id != idTache || !estEnCours()) return; // message obsolète
        etat = nouvelEtat;
        detail = info;
        workerThread = null;
        notifier();
        stopSelf(); // détruit dès qu'aucun client n'est plus lié
    }

    private void notifier() {
        if (ecouteur == null) return;
        switch (etat) {
            case EN_COURS: ecouteur.onProgression(etapeCourante, totalEtapes); break;
            case TERMINE:  ecouteur.onTermine(detail); break;
            case ERREUR:   ecouteur.onErreur(detail); break;
            case ANNULE:   ecouteur.onAnnule(); break;
            default: break;
        }
    }
}