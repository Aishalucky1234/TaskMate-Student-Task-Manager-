
import 'package:material_ui/material_ui.dart';

class PlannerScreen extends StatelessWidget {
  const PlannerScreen({super.key});

  static const Color lavender = Color(0xFF8179B8);
  static const Color darkPurple = Color(0xFF494267);

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: const Color(0xFFF8F7FC),
      appBar: AppBar(
        title: const Text('Weekly Planner'),
        backgroundColor: const Color(0xFFF8F7FC),
        foregroundColor: darkPurple,
        elevation: 0,
      ),
      body: ListView(
        padding: const EdgeInsets.all(20),
        children: [
          const Text(
            'Plan Your Week 📅',
            style: TextStyle(
              fontSize: 25,
              fontWeight: FontWeight.bold,
              color: darkPurple,
            ),
          ),
          const SizedBox(height: 8),
          const Text(
            'Organize your tasks day by day.',
            style: TextStyle(fontSize: 16, color: Colors.grey),
          ),
          const SizedBox(height: 25),
          for (final day in [
            'Monday',
            'Tuesday',
            'Wednesday',
            'Thursday',
            'Friday',
            'Saturday',
            'Sunday',
          ])
            Card(
              color: Colors.white,
              margin: const EdgeInsets.only(bottom: 12),
              child: ListTile(
                leading: const Icon(
                  Icons.calendar_today,
                  color: lavender,
                ),
                title: Text(
                  day,
                  style: const TextStyle(
                    fontWeight: FontWeight.bold,
                    color: darkPurple,
                  ),
                ),
                subtitle: const Text('No tasks added yet'),
                trailing: const Icon(
                  Icons.arrow_forward_ios,
                  size: 16,
                  color: lavender,
                ),
              ),
            ),
        ],
      ),
    );
  }
}
