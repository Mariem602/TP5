package com.example.tp1;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.tp1.AnalyseService;
import com.example.tp1.EnregistrementService;
import com.example.tp1.SimulationService;

import java.util.ArrayList;
import java.util.List;

// Écran qui orchestre les 3 services non liés (boutons) et gère les permissions.
public class ServicesActivity extends AppCompatActivity {

    private TextView tvStatus;

    // Action à exécuter une fois les permissions accordées.
    private Runnable actionEnAttente;

    // ---------- Permissions ----------

    private static String permissionAudio() {
        return Build.VERSION.SDK_INT >= 33
                ? Manifest.permission.READ_MEDIA_AUDIO
                : Manifest.permission.READ_EXTERNAL_STORAGE;
    }

    private static String[] permissionsDemandees() {
        List<String> liste = new ArrayList<>();
        liste.add(Manifest.permission.RECORD_AUDIO);
        liste.add(permissionAudio());
        if (Build.VERSION.SDK_INT >= 33) {
            liste.add(Manifest.permission.POST_NOTIFICATIONS);
        }
        return liste.toArray(new String[0]);
    }

    private final ActivityResultLauncher<String[]> permissionLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestMultiplePermissions(),
                    result -> {
                        boolean microOk = Boolean.TRUE.equals(
                                result.get(Manifest.permission.RECORD_AUDIO));
                        boolean analyseOk = Boolean.TRUE.equals(
                                result.get(permissionAudio()));
                        boolean notifOk = Build.VERSION.SDK_INT < 33
                                || Boolean.TRUE.equals(
                                result.get(Manifest.permission.POST_NOTIFICATIONS));

                        if (microOk && analyseOk) {
                            // Cas OK (la notification refusée n'est pas bloquante)
                            if (!notifOk) {
                                Toast.makeText(this,
                                        "Notification refusee : enregistrement non visible",
                                        Toast.LENGTH_LONG).show();
                            }
                            if (actionEnAttente != null) actionEnAttente.run();
                        } else if (refusDefinitif()) {
                            // Cas refus définitif ("ne plus demander")
                            Toast.makeText(this,
                                    "Permission refusee definitivement : ouvrez les parametres",
                                    Toast.LENGTH_LONG).show();
                            ouvrirParametresApplication();
                        } else {
                            // Cas refus simple / partiel
                            Toast.makeText(this, "Permissions manquantes",
                                    Toast.LENGTH_SHORT).show();
                        }
                        actionEnAttente = null;
                    });

    private boolean refusDefinitif() {
        return ContextCompat.checkSelfPermission(this,
                Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED
                && !shouldShowRequestPermissionRationale(
                Manifest.permission.RECORD_AUDIO);
    }

    private void ouvrirParametresApplication() {
        Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        i.setData(Uri.fromParts("package", getPackageName(), null));
        startActivity(i);
    }

    private boolean permissionsObligatoiresOk() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                == PackageManager.PERMISSION_GRANTED
                && ContextCompat.checkSelfPermission(this, permissionAudio())
                == PackageManager.PERMISSION_GRANTED;
    }

    // Exécute l'action si les permissions sont déjà là, sinon les demande d'abord.
    private void avecPermissions(Runnable action) {
        if (permissionsObligatoiresOk()) {
            action.run();
        } else {
            actionEnAttente = action;
            permissionLauncher.launch(permissionsDemandees());
        }
    }

    // ---------- Cycle de vie ----------

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_services);

        tvStatus = findViewById(R.id.tvServicesStatus);
        Button btnSimulation = findViewById(R.id.btnSimulation);
        Button btnEnregistrement = findViewById(R.id.btnEnregistrement);
        Button btnAnalyse = findViewById(R.id.btnAnalyse);
        Button btnBackServices = findViewById(R.id.btnBackServices);

        // 1. Simulation / synchronisation : aucune permission, simple startService.
        btnSimulation.setOnClickListener(v -> {
            startService(new Intent(this, SimulationService.class));
            tvStatus.setText("Sauvegarde des taches lancee (10 s)...");
        });

        // 2. Note vocale : permissions puis foreground service (micro).
        btnEnregistrement.setOnClickListener(v -> avecPermissions(() -> {
            ContextCompat.startForegroundService(this,
                    new Intent(this, EnregistrementService.class));
            tvStatus.setText("Enregistrement en cours (15 s)...");
        }));

        // 3. Analyse vocale : permissions puis startService.
        // Conseil : la lancer APRES la fin de l'enregistrement (micro partagé).
        btnAnalyse.setOnClickListener(v -> avecPermissions(() -> {
            startService(new Intent(this, AnalyseService.class));
            tvStatus.setText("Dictee : dites votre tache (ex. \"acheter du pain avant le foot\")");
        }));

        btnBackServices.setOnClickListener(v -> finish());
    }
}