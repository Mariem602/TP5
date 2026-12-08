package com.example.tp1;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.util.Log;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

// Écran qui se LIE aux deux services liés (Atelier 5) :
//  - StatsServiceLie  : appel direct de méthodes (statistiques des tâches)
//  - ExportServiceLie : export CSV avec progression, annulation et listener
public class ServicesLiesActivity extends AppCompatActivity
        implements ExportServiceLie.Ecouteur {

    private static final String TAG = "ServicesLiesActivity";

    // --- Service 1 : stats ---
    private StatsServiceLie stats;       // null tant que non connecté
    private boolean statsLiee = false;   // positionné à la DEMANDE de liaison

    // --- Service 2 : export ---
    private ExportServiceLie export;     // null tant que non connecté
    private boolean exportLiee = false;

    private TextView tvStats, tvEtatExport;
    private ProgressBar barre;
    private Button btnStats, btnDemarrer, btnAnnuler;

    private final ServiceConnection statsConnexion = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder binder) {
            Log.d(TAG, "Stats : onServiceConnected");
            stats = ((StatsServiceLie.LocalBinder) binder).getService();
            btnStats.setEnabled(true);
            afficherStats();
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            Log.d(TAG, "Stats : onServiceDisconnected");
            stats = null;
            btnStats.setEnabled(false);
        }
    };

    private final ServiceConnection exportConnexion = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder binder) {
            Log.d(TAG, "Export : onServiceConnected");
            export = ((ExportServiceLie.LocalBinder) binder).getService();
            majBoutons(export.estEnCours());
            export.attacherEcouteur(ServicesLiesActivity.this); // resynchronise
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            Log.d(TAG, "Export : onServiceDisconnected");
            export = null;
            desactiverBoutonsExport();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_services_lies);

        tvStats = findViewById(R.id.tvStats);
        btnStats = findViewById(R.id.btnStats);
        tvEtatExport = findViewById(R.id.tvEtatExport);
        barre = findViewById(R.id.barreExport);
        btnDemarrer = findViewById(R.id.btnDemarrerExport);
        btnAnnuler = findViewById(R.id.btnAnnulerExport);
        Button btnRetour = findViewById(R.id.btnRetourLies);

        // Boutons inactifs tant que les services ne sont pas connectés (évite un NPE).
        btnStats.setEnabled(false);
        desactiverBoutonsExport();

        // Appel DIRECT d'une méthode du service lié
        btnStats.setOnClickListener(v -> afficherStats());

        btnDemarrer.setOnClickListener(v -> {
            btnDemarrer.setEnabled(false); // évite le double clic
            // startService : l'export survivra à la rotation / à la fermeture de l'écran
            startService(new Intent(this, ExportServiceLie.class));
        });

        btnAnnuler.setOnClickListener(v -> {
            if (export != null) export.annuler();
        });

        btnRetour.setOnClickListener(v -> finish());
    }

    @Override
    protected void onStart() {
        super.onStart();
        bindService(new Intent(this, StatsServiceLie.class),
                statsConnexion, Context.BIND_AUTO_CREATE);
        statsLiee = true; // à libérer, quel que soit le retour

        bindService(new Intent(this, ExportServiceLie.class),
                exportConnexion, Context.BIND_AUTO_CREATE);
        exportLiee = true;
    }

    @Override
    protected void onStop() {
        // Détacher AVANT de délier : plus aucun callback vers cet écran
        if (export != null) {
            export.detacherEcouteur();
            export = null;
        }
        if (exportLiee) {
            unbindService(exportConnexion);
            exportLiee = false;
        }
        stats = null;
        if (statsLiee) {
            unbindService(statsConnexion);
            statsLiee = false;
        }
        desactiverBoutonsExport();
        btnStats.setEnabled(false);
        super.onStop();
    }

    // ---------- Service 1 ----------

    private void afficherStats() {
        if (stats != null) tvStats.setText(stats.getResume());
    }

    // ---------- Service 2 : boutons ----------

    private void majBoutons(boolean enCours) {
        btnDemarrer.setEnabled(!enCours);
        btnAnnuler.setEnabled(enCours);
    }

    private void desactiverBoutonsExport() {
        btnDemarrer.setEnabled(false);
        btnAnnuler.setEnabled(false);
    }

    // ---------- Service 2 : callbacks du listener (thread principal) ----------

    @Override
    public void onProgression(int etape, int total) {
        barre.setMax(total);
        barre.setProgress(etape);
        tvEtatExport.setText("Etape " + etape + " / " + total);
        majBoutons(true);
    }

    @Override
    public void onTermine(String resultat) {
        barre.setProgress(barre.getMax());
        tvEtatExport.setText("Termine : " + resultat);
        majBoutons(false);
    }

    @Override
    public void onErreur(String message) {
        tvEtatExport.setText("Erreur : " + message);
        majBoutons(false);
    }

    @Override
    public void onAnnule() {
        barre.setProgress(0);
        tvEtatExport.setText("Annule");
        majBoutons(false);
    }
}