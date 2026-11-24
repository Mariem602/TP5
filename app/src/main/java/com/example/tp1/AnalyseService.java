package com.example.tp1;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;

public class AnalyseService extends Service {
    public AnalyseService() {
    }

    @Override
    public IBinder onBind(Intent intent) {
        // TODO: Return the communication channel to the service.
        throw new UnsupportedOperationException("Not yet implemented");
    }
}