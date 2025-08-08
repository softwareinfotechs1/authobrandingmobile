# Auto Branding Android App

A comprehensive Android application that monitors phone calls and automatically sends SMS messages based on user-defined frequency and templates.

## Features

### 🔐 Authentication & Session Management
- User registration and login via API
- Persistent session management using SharedPreferences
- Secure token-based authentication
- Automatic session restoration on app restart

### 📊 Subscription Management
- Real-time subscription status checking
- Automatic service control based on subscription validity
- Clear subscription expiry warnings
- Graceful degradation when subscription expires

### 📞 Call Monitoring
- **Incoming Calls**: Detects and processes incoming calls
- **Outgoing Calls**: Monitors outgoing call attempts
- **Missed Calls**: Tracks missed call events
- Foreground service for reliable call monitoring
- Automatic service restart on device boot

### 💬 SMS Management
- **Frequency Control**: Configurable SMS sending intervals per contact
- **Template System**: API-based SMS template management
- **Default Template**: Automatic use of default template for SMS
- **Dual Sending**: API-first approach with local SMS fallback
- **Smart Filtering**: Prevents duplicate SMS within frequency window

### 🗄️ Data Persistence
- **SQLite Database**: Local storage for SMS logs and history
- **SharedPreferences**: User settings and authentication data
- **Room ORM**: Modern database abstraction layer
- **Repository Pattern**: Clean data access architecture

### 🎨 Modern UI/UX
- Material Design 3 components
- Responsive layouts
- Dark/Light theme support
- Intuitive navigation with bottom navigation
- Real-time status updates

## Technical Architecture

### Core Components

#### 1. **Application Layer**
- `AutoBrandingApplication`: Main application class with dependency injection
- Global access to database, API service, and repositories

#### 2. **Data Layer**
- **Room Database**: SQLite with Room ORM
- **Entities**: `SmsLog` for SMS history tracking
- **DAO**: Data Access Objects for database operations
- **Repository**: `SmsRepository` for data management

#### 3. **Network Layer**
- **Retrofit**: HTTP client for API communication
- **API Service**: Interface for all API endpoints
- **Models**: Request/Response data classes
- **Error Handling**: Comprehensive network error management

#### 4. **Service Layer**
- **CallMonitoringService**: Foreground service for call monitoring
- **CallReceiver**: Broadcast receiver for phone state changes
- **BootReceiver**: Automatic service restart on device boot

#### 5. **UI Layer**
- **Activities**: Login, Register, Main, Settings
- **Fragments**: Dashboard, SMS Templates, SMS History
- **ViewModels**: MVVM architecture for data management
- **ViewBinding**: Type-safe view access

### Key Features Implementation

#### Call Detection Logic
```java
// Monitors three call states:
// 1. RINGING - Incoming call detected
// 2. OFFHOOK - Call answered or outgoing call started
// 3. IDLE - Call ended or missed
```

#### SMS Frequency Control
```java
// Checks if enough time has passed since last SMS
// to the same contact before sending new SMS
private boolean shouldSendSms(String phoneNumber) {
    int frequencyHours = prefsManager.getSmsFrequency();
    long frequencyMillis = frequencyHours * 60 * 60 * 1000L;
    long currentTime = System.currentTimeMillis();
    long cutoffTime = currentTime - frequencyMillis;
    
    int smsCount = smsRepository.getSmsCountForNumberSince(phoneNumber, cutoffTime);
    return smsCount == 0;
}
```

#### Subscription Validation
```java
// Validates subscription before any SMS operation
if (!prefsManager.isSubscriptionActive()) {
    Log.w(TAG, "Subscription not active, skipping SMS");
    return;
}
```

## API Endpoints

### Authentication
- `POST /auth/login` - User login
- `POST /auth/register` - User registration
- `POST /auth/logout` - User logout

### User Management
- `GET /user/profile` - Get user profile
- `GET /user/subscription` - Get subscription status

### SMS Management
- `GET /sms/templates` - Get SMS templates
- `POST /sms/templates` - Create SMS template
- `PUT /sms/templates/{id}` - Update SMS template
- `DELETE /sms/templates/{id}` - Delete SMS template
- `PUT /sms/templates/{id}/default` - Set default template
- `POST /sms/send` - Send SMS via API

## Permissions Required

```xml
<!-- Network -->
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />

<!-- Phone -->
<uses-permission android:name="android.permission.READ_PHONE_STATE" />
<uses-permission android:name="android.permission.READ_CALL_LOG" />
<uses-permission android:name="android.permission.PROCESS_OUTGOING_CALLS" />

<!-- SMS -->
<uses-permission android:name="android.permission.SEND_SMS" />
<uses-permission android:name="android.permission.RECEIVE_SMS" />
<uses-permission android:name="android.permission.READ_SMS" />

<!-- Service -->
<uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
<uses-permission android:name="android.permission.WAKE_LOCK" />
<uses-permission android:name="android.permission.RECEIVE_BOOT_COMPLETED" />
```

## Database Schema

### SMS Logs Table
```sql
CREATE TABLE sms_logs (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    phoneNumber TEXT NOT NULL,
    callType TEXT NOT NULL, -- 'incoming', 'outgoing', 'missed'
    timestamp INTEGER NOT NULL,
    templateUsed TEXT,
    smsSent BOOLEAN NOT NULL,
    smsContent TEXT
);
```

## Setup Instructions

### 1. Prerequisites
- Android Studio Arctic Fox or later
- Android SDK API 24+ (Android 7.0)
- Java 8 or higher

### 2. Configuration
1. Clone the repository
2. Open project in Android Studio
3. Update API base URL in `strings.xml`:
   ```xml
   <string name="api_base_url">https://your-api-domain.com/</string>
   ```
4. Configure your API endpoints and authentication

### 3. Build & Run
1. Sync project with Gradle files
2. Build project (Build > Make Project)
3. Run on device or emulator

### 4. Testing
- Test with real device for call monitoring
- Verify API connectivity
- Test subscription scenarios
- Validate SMS sending functionality

## Security Considerations

### Data Protection
- Sensitive data stored in SharedPreferences with private mode
- API tokens managed securely
- Local database with proper access controls

### Permission Handling
- Runtime permission requests for Android 6.0+
- Graceful degradation when permissions denied
- Clear permission explanations to users

### Network Security
- HTTPS API communication
- Certificate pinning (recommended for production)
- Request/response validation

## Future Enhancements

### Planned Features
- [ ] Push notifications for important events
- [ ] Advanced SMS template variables
- [ ] Contact import/export functionality
- [ ] Analytics and reporting dashboard
- [ ] Multi-language support
- [ ] Backup and restore functionality

### Technical Improvements
- [ ] Unit and integration tests
- [ ] CI/CD pipeline setup
- [ ] Performance optimization
- [ ] Accessibility improvements
- [ ] Offline mode support

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests if applicable
5. Submit a pull request

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Support

For support and questions:
- Create an issue in the repository
- Contact the development team
- Check the documentation

---

**Note**: This app requires sensitive permissions for call monitoring and SMS sending. Ensure compliance with local regulations and user privacy requirements. 