package com.autobranding.app.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.autobranding.app.data.entity.SmsLog;

import java.util.List;

@Dao
public interface SmsDao {
    
    @Insert
    void insert(SmsLog smsLog);
    
    @Update
    void update(SmsLog smsLog);
    
    @Query("SELECT * FROM sms_logs ORDER BY timestamp DESC")
    LiveData<List<SmsLog>> getAllSmsLogs();
    
    @Query("SELECT * FROM sms_logs WHERE phoneNumber = :phoneNumber ORDER BY timestamp DESC LIMIT 1")
    SmsLog getLastSmsForNumber(String phoneNumber);
    
    @Query("SELECT COUNT(*) FROM sms_logs WHERE DATE(timestamp/1000, 'unixepoch') = DATE('now')")
    LiveData<Integer> getSmsCountToday();
    
    @Query("SELECT COUNT(*) FROM sms_logs WHERE phoneNumber = :phoneNumber AND timestamp > :sinceTimestamp")
    int getSmsCountForNumberSince(String phoneNumber, long sinceTimestamp);
    
    @Query("SELECT * FROM sms_logs WHERE phoneNumber = :phoneNumber AND callType = :callType ORDER BY timestamp DESC LIMIT 1")
    SmsLog getLastSmsForNumberAndType(String phoneNumber, String callType);
    
    @Query("DELETE FROM sms_logs WHERE timestamp < :timestamp")
    void deleteOldLogs(long timestamp);
} 