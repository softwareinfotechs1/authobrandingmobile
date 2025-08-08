package com.autobranding.app.data.repository;

import android.os.AsyncTask;

import androidx.lifecycle.LiveData;

import com.autobranding.app.data.dao.SmsDao;
import com.autobranding.app.data.entity.SmsLog;

import java.util.List;

public class SmsRepository {
    
    private SmsDao smsDao;
    
    public SmsRepository(SmsDao smsDao) {
        this.smsDao = smsDao;
    }
    
    public void insert(SmsLog smsLog) {
        new InsertSmsAsyncTask(smsDao).execute(smsLog);
    }
    
    public void update(SmsLog smsLog) {
        new UpdateSmsAsyncTask(smsDao).execute(smsLog);
    }
    
    public LiveData<List<SmsLog>> getAllSmsLogs() {
        return smsDao.getAllSmsLogs();
    }
    
    public SmsLog getLastSmsForNumber(String phoneNumber) {
        return smsDao.getLastSmsForNumber(phoneNumber);
    }
    
    public LiveData<Integer> getSmsCountToday() {
        return smsDao.getSmsCountToday();
    }
    
    public int getSmsCountForNumberSince(String phoneNumber, long sinceTimestamp) {
        return smsDao.getSmsCountForNumberSince(phoneNumber, sinceTimestamp);
    }
    
    public SmsLog getLastSmsForNumberAndType(String phoneNumber, String callType) {
        return smsDao.getLastSmsForNumberAndType(phoneNumber, callType);
    }
    
    public void deleteOldLogs(long timestamp) {
        new DeleteOldLogsAsyncTask(smsDao).execute(timestamp);
    }
    
    // AsyncTask classes for database operations
    private static class InsertSmsAsyncTask extends AsyncTask<SmsLog, Void, Void> {
        private SmsDao smsDao;
        
        InsertSmsAsyncTask(SmsDao smsDao) {
            this.smsDao = smsDao;
        }
        
        @Override
        protected Void doInBackground(SmsLog... smsLogs) {
            smsDao.insert(smsLogs[0]);
            return null;
        }
    }
    
    private static class UpdateSmsAsyncTask extends AsyncTask<SmsLog, Void, Void> {
        private SmsDao smsDao;
        
        UpdateSmsAsyncTask(SmsDao smsDao) {
            this.smsDao = smsDao;
        }
        
        @Override
        protected Void doInBackground(SmsLog... smsLogs) {
            smsDao.update(smsLogs[0]);
            return null;
        }
    }
    
    private static class DeleteOldLogsAsyncTask extends AsyncTask<Long, Void, Void> {
        private SmsDao smsDao;
        
        DeleteOldLogsAsyncTask(SmsDao smsDao) {
            this.smsDao = smsDao;
        }
        
        @Override
        protected Void doInBackground(Long... timestamps) {
            smsDao.deleteOldLogs(timestamps[0]);
            return null;
        }
    }
} 