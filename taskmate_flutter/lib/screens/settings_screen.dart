
import 'package:flutter/material.dart';
import 'package:shared_preferences/shared_preferences.dart';
import '../services/notification_service.dart';

class SettingsScreen extends StatefulWidget {
  const SettingsScreen({super.key});

  @override
  State<SettingsScreen> createState() => _SettingsScreenState();
}

class _SettingsScreenState extends State<SettingsScreen> {
  bool notifications = true;
  bool deadlineReminders = true;
  bool dailyReminder = false;

  TimeOfDay reminderTime = const TimeOfDay(hour: 9, minute: 0);

  @override
  void initState() {
    super.initState();
    loadSettings();
  }

  Future<void> loadSettings() async {
    final prefs = await SharedPreferences.getInstance();

    if (!mounted) return;

    setState(() {
      notifications = prefs.getBool('notifications') ?? true;
      deadlineReminders =
          prefs.getBool('deadlineReminders') ?? true;
      dailyReminder = prefs.getBool('dailyReminder') ?? false;

      reminderTime = TimeOfDay(
        hour: prefs.getInt('reminderHour') ?? 9,
        minute: prefs.getInt('reminderMinute') ?? 0,
      );
    });
  }

  Future<void> saveSettings() async {
    final prefs = await SharedPreferences.getInstance();

    await prefs.setBool('notifications', notifications);
    await prefs.setBool('deadlineReminders', deadlineReminders);
    await prefs.setBool('dailyReminder', dailyReminder);

    await prefs.setInt('reminderHour', reminderTime.hour);
    await prefs.setInt('reminderMinute', reminderTime.minute);
  }

  Future<void> updateNotifications(bool value) async {
    setState(() {
      notifications = value;

      if (!value) {
        dailyReminder = false;
      }
    });

    await saveSettings();

    if (!value) {
      await NotificationService.cancelDailyReminder();
    }
  }

  Future<void> updateDailyReminder(bool value) async {
    if (value) {
      try {
        await NotificationService.scheduleDailyReminder(
          hour: reminderTime.hour,
          minute: reminderTime.minute,
        );

        if (!mounted) return;

        setState(() {
          dailyReminder = true;
        });

        await saveSettings();

        if (!mounted) return;

        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(
            content: Text(
              'Daily reminder scheduled for ${reminderTime.format(context)}!',
            ),
          ),
        );
      } catch (e) {
        if (!mounted) return;

        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(
            content: Text('Could not schedule reminder: $e'),
          ),
        );
      }
    } else {
      await NotificationService.cancelDailyReminder();

      if (!mounted) return;

      setState(() {
        dailyReminder = false;
      });

      await saveSettings();
    }
  }

  Future<void> selectReminderTime() async {
    final TimeOfDay? selectedTime = await showTimePicker(
      context: context,
      initialTime: reminderTime,
      helpText: 'Choose your daily reminder time',
    );

    if (selectedTime == null) return;

    try {
      if (dailyReminder) {
        await NotificationService.scheduleDailyReminder(
          hour: selectedTime.hour,
          minute: selectedTime.minute,
        );
      }

      if (!mounted) return;

      setState(() {
        reminderTime = selectedTime;
      });

      await saveSettings();

      if (!mounted) return;

      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text(
            'Reminder time saved: ${selectedTime.format(context)}',
          ),
        ),
      );
    } catch (e) {
      if (!mounted) return;

      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text('Could not update reminder time: $e'),
        ),
      );
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: const Color(0xFFF8F7FC),
      appBar: AppBar(
        title: const Text('Settings'),
        backgroundColor: const Color(0xFFF8F7FC),
        foregroundColor: const Color(0xFF494267),
        elevation: 0,
      ),
      body: ListView(
        padding: const EdgeInsets.all(20),
        children: [
          const Text(
            'Preferences ⚙️',
            style: TextStyle(
              fontSize: 25,
              fontWeight: FontWeight.bold,
              color: Color(0xFF494267),
            ),
          ),

          const SizedBox(height: 20),

          SwitchListTile(
            title: const Text('Enable Notifications'),
            value: notifications,
            activeThumbColor: const Color(0xFF8179B8),
            onChanged: updateNotifications,
          ),

          SwitchListTile(
            title: const Text('Deadline Reminders'),
            value: deadlineReminders,
            activeThumbColor: const Color(0xFF8179B8),
            onChanged: notifications
                ? (value) {
                    setState(() {
                      deadlineReminders = value;
                    });
                    saveSettings();
                  }
                : null,
          ),

          SwitchListTile(
            title: const Text('Daily Reminder'),
            value: dailyReminder,
            activeThumbColor: const Color(0xFF8179B8),
            onChanged: notifications
                ? updateDailyReminder
                : null,
          ),

          ListTile(
            enabled: notifications,
            leading: const Icon(
              Icons.access_time,
              color: Color(0xFF8179B8),
            ),
            title: const Text('Reminder Time'),
            subtitle: Text(
              reminderTime.format(context),
            ),
            trailing: const Icon(
              Icons.edit,
              color: Color(0xFF8179B8),
            ),
            onTap: notifications ? selectReminderTime : null,
          ),

          const Divider(),

          const ListTile(
            leading: Icon(
              Icons.info_outline,
              color: Color(0xFF8179B8),
            ),
            title: Text('About TaskMate'),
            subtitle: Text('Your personal productivity assistant'),
          ),
        ],
      ),
    );
  }
}
