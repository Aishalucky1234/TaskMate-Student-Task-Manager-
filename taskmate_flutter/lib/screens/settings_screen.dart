
import 'package:material_ui/material_ui.dart';

class SettingsScreen extends StatefulWidget {
  const SettingsScreen({super.key});

  @override
  State<SettingsScreen> createState() => _SettingsScreenState();
}

class _SettingsScreenState extends State<SettingsScreen> {
  bool notifications = true;
  bool deadlineReminders = true;
  bool dailyReminder = false;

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
            onChanged: (value) {
              setState(() => notifications = value);
            },
          ),
          SwitchListTile(
            title: const Text('Deadline Reminders'),
            value: deadlineReminders,
            activeThumbColor: const Color(0xFF8179B8),
            onChanged: notifications
                ? (value) => setState(() => deadlineReminders = value)
                : null,
          ),
          SwitchListTile(
            title: const Text('Daily Reminder'),
            value: dailyReminder,
            activeThumbColor: const Color(0xFF8179B8),
            onChanged: notifications
                ? (value) => setState(() => dailyReminder = value)
                : null,
          ),
          const Divider(),
          const ListTile(
            leading: Icon(Icons.info_outline, color: Color(0xFF8179B8)),
            title: Text('About TaskMate'),
            subtitle: Text('Your personal productivity assistant'),
          ),
        ],
      ),
    );
  }
}
