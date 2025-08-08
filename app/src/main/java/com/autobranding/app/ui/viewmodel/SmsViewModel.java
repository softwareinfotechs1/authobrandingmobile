package com.autobranding.app.ui.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.autobranding.app.data.AppDatabase;
import com.autobranding.app.data.dao.SmsDao;
import com.autobranding.app.data.entity.SmsLog;

import java.util.List;

public class SmsViewModel extends AndroidViewModel {

    private SmsDao smsDao;
    private LiveData<List<SmsLog>> allSmsLogs;

    public SmsViewModel(@NonNull Application application) {
        super(application);
        AppDatabase db = AppDatabase.getInstance(application);
        smsDao = db.smsDao();
        allSmsLogs = smsDao.getAllSmsLogs();
    }

    public LiveData<List<SmsLog>> getAllSmsLogs() {
        return allSmsLogs;
    }
}
