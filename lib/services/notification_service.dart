
import 'package:flutter_local_notifications/flutter_local_notifications.dart';
import 'package:timezone/data/latest.dart' as tz;
import 'package:timezone/timezone.dart' as tz;
import 'package:flutter_timezone/flutter_timezone.dart';

class NotificationService {
  static final FlutterLocalNotificationsPlugin notifications =
      FlutterLocalNotificationsPlugin();

  static bool _initialized = false;
  static Future<void>? _initialization;

  static Future<void> initialize() {
    return _initialization ??= _initialize();
  }

  static Future<void> _initialize() async {
    // Initialize timezone database.
    tz.initializeTimeZones();

    // Set the phone's local timezone.
    try {
      final timeZone = await FlutterTimezone.getLocalTimezone();
      tz.setLocalLocation(tz.getLocation(timeZone.identifier));
    } catch (e) {
      // Use UTC if the phone timezone cannot be detected.
      tz.setLocalLocation(tz.UTC);
    }

    const androidSettings =
        AndroidInitializationSettings('@mipmap/ic_launcher');

    const settings = InitializationSettings(
      android: androidSettings,
    );

    await notifications.initialize(settings: settings);

    await notifications
        .resolvePlatformSpecificImplementation<
            AndroidFlutterLocalNotificationsPlugin>()
        ?.requestNotificationsPermission();

    _initialized = true;
  }

  static Future<void> _ensureInitialized() async {
    if (!_initialized) {
      await initialize();
    }
  }

  static Future<void> showNotification({
    required int id,
    required String title,
    required String body,
  }) async {
    await _ensureInitialized();

    const details = NotificationDetails(
      android: AndroidNotificationDetails(
        'taskmate_channel',
        'TaskMate Notifications',
        channelDescription: 'Task reminders and daily notifications',
        importance: Importance.max,
        priority: Priority.high,
      ),
    );

    await notifications.show(
      id: id,
      title: title,
      body: body,
      notificationDetails: details,
    );
  }

  static Future<void> scheduleDailyReminder({
    required int hour,
    required int minute,
  }) async {
    await _ensureInitialized();

    await notifications.zonedSchedule(
      id: 1,
      title: 'TaskMate Daily Reminder',
      body: 'Check your tasks and plan your day!',
      scheduledDate: _nextInstanceOfTime(hour, minute),
      notificationDetails: const NotificationDetails(
        android: AndroidNotificationDetails(
          'taskmate_daily',
          'Daily Reminders',
          channelDescription: 'Daily TaskMate reminders',
          importance: Importance.max,
          priority: Priority.high,
        ),
      ),
      androidScheduleMode:
          AndroidScheduleMode.inexactAllowWhileIdle,
      matchDateTimeComponents: DateTimeComponents.time,
    );
  }

  static tz.TZDateTime _nextInstanceOfTime(
    int hour,
    int minute,
  ) {
    final now = tz.TZDateTime.now(tz.local);

    var scheduled = tz.TZDateTime(
      tz.local,
      now.year,
      now.month,
      now.day,
      hour,
      minute,
    );

    if (scheduled.isBefore(now)) {
      scheduled = scheduled.add(const Duration(days: 1));
    }

    return scheduled;
  }

  static Future<void> cancelDailyReminder() async {
    await _ensureInitialized();
    await notifications.cancel(id: 1);
  }
  static Future<void> scheduleTaskDeadline({
  required int id,
  required String taskTitle,
  required DateTime deadline,
}) async {
  await _ensureInitialized();

  final scheduledDate = tz.TZDateTime.from(deadline, tz.local);

  // Don't schedule notifications for past deadlines.
  if (!scheduledDate.isAfter(tz.TZDateTime.now(tz.local))) {
    return;
  }

  await notifications.zonedSchedule(
    id: id + 100,
    title: 'Task Deadline Reminder',
    body: 'Your task "$taskTitle" is due now!',
    scheduledDate: scheduledDate,
    notificationDetails: const NotificationDetails(
      android: AndroidNotificationDetails(
        'task_deadlines',
        'Task Deadline Reminders',
        channelDescription: 'Reminders when task deadlines are due',
        importance: Importance.max,
        priority: Priority.high,
      ),
    ),
    androidScheduleMode: AndroidScheduleMode.inexactAllowWhileIdle,
  );
}

static Future<void> cancelTaskDeadline(int id) async {
  await _ensureInitialized();
  await notifications.cancel(id: id + 100);
}
}
