package com.app.miguel.prestamodesuelo;

import android.app.job.JobParameters;
import android.app.job.JobService;
import android.util.Log;

public class SyncService extends JobService {

    private SyncTask mSyncTask;

    @Override
    public void onCreate() {
        super.onCreate();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.i("EXIT", "ondestroy!");
    }

    @Override
    public boolean onStartJob(JobParameters params) {
        mSyncTask = new SyncTask(getApplicationContext(), null);
        mSyncTask.execute();
        return true;
    }

    @Override
    public boolean onStopJob(JobParameters params) {
        return true;
    }

}
