
import 'dart:convert';
import 'package:flutter/material.dart';
import 'package:shared_preferences/shared_preferences.dart';

import 'planner_screen.dart';
import 'focus_screen.dart';
import 'settings_screen.dart';
import 'welcome_screen.dart';
class HomeScreen extends StatefulWidget {
  const HomeScreen({super.key});

  @override
  State<HomeScreen> createState() => _HomeScreenState();
}

class _HomeScreenState extends State<HomeScreen> {
  static const Color lavender = Color(0xFF8179B8);
  static const Color lightLavender = Color(0xFFEAE7F5);
  static const Color darkPurple = Color(0xFF494267);

  final List<String> days = [
    'Monday',
    'Tuesday',
    'Wednesday',
    'Thursday',
    'Friday',
    'Saturday',
    'Sunday',
  ];

  List<Map<String, dynamic>> tasks = [];
  bool isLoading = true;

  String get today => days[DateTime.now().weekday - 1];

  @override
  void initState() {
    super.initState();
    loadTasks();
  }

  Future<void> loadTasks() async {
    final prefs = await SharedPreferences.getInstance();
    final savedTasks = prefs.getString('weeklyPlannerTasks');

    List<Map<String, dynamic>> todayTasks = [];

    if (savedTasks != null) {
      final Map<String, dynamic> decoded = jsonDecode(savedTasks);
      final dayTasks = decoded[today] as List? ?? [];

      todayTasks = dayTasks
          .map((task) => Map<String, dynamic>.from(task))
          .toList();
    }

    if (!mounted) return;

    setState(() {
      tasks = todayTasks;
      isLoading = false;
    });
  }

  Future<void> saveTasks() async {
    final prefs = await SharedPreferences.getInstance();
    final savedTasks = prefs.getString('weeklyPlannerTasks');

    Map<String, dynamic> allTasks = {};

    if (savedTasks != null) {
      allTasks = Map<String, dynamic>.from(
        jsonDecode(savedTasks),
      );
    }

    for (final day in days) {
      allTasks.putIfAbsent(day, () => []);
    }

    allTasks[today] = tasks;

    await prefs.setString(
      'weeklyPlannerTasks',
      jsonEncode(allTasks),
    );
  }

  Future<void> addTask() async {
    final controller = TextEditingController();

    final taskName = await showDialog<String>(
      context: context,
      builder: (dialogContext) => AlertDialog(
        title: const Text('Add New Task'),
        content: TextField(
          controller: controller,
          autofocus: true,
          decoration: const InputDecoration(
            hintText: 'Enter task name',
            border: OutlineInputBorder(),
          ),
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(dialogContext),
            child: const Text('Cancel'),
          ),
          ElevatedButton(
            onPressed: () {
              if (controller.text.trim().isNotEmpty) {
                Navigator.pop(
                  dialogContext,
                  controller.text.trim(),
                );
              }
            },
            style: ElevatedButton.styleFrom(
              backgroundColor: lavender,
              foregroundColor: Colors.white,
            ),
            child: const Text('Add'),
          ),
        ],
      ),
    );

    controller.dispose();

    if (!mounted || taskName == null || taskName.isEmpty) return;

    setState(() {
      tasks.add({
        'title': taskName,
        'description': '',
        'deadline': '',
        'completed': false,
      });
    });

    await saveTasks();
  }

  String formatDeadline(String deadline) {
    if (deadline.isEmpty) return '';

    final date = DateTime.tryParse(deadline);

    if (date == null) return '';

    final formattedDate =
        '${date.day}/${date.month}/${date.year}';

    final hour = date.hour % 12 == 0 ? 12 : date.hour % 12;
    final minute = date.minute.toString().padLeft(2, '0');
    final period = date.hour >= 12 ? 'PM' : 'AM';

    return '$formattedDate at $hour:$minute $period';
  }

  Future<void> toggleTask(int index) async {
    setState(() {
      tasks[index]['completed'] =
          !(tasks[index]['completed'] == true);
    });

    await saveTasks();
  }

  Future<void> openScreen(Widget screen) async {
    await Navigator.push(
      context,
      MaterialPageRoute(builder: (_) => screen),
    );

    await loadTasks();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: const Color(0xFFF8F7FC),
      body: SafeArea(
        child: isLoading
            ? const Center(
                child: CircularProgressIndicator(
                  color: lavender,
                ),
              )
            : Column(
                children: [
                  Expanded(
                    child: SingleChildScrollView(
                      padding: const EdgeInsets.all(22),
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                         Align(
  alignment: Alignment.centerLeft,
  child: IconButton(
    onPressed: () {
      Navigator.pushReplacement(
        context,
        MaterialPageRoute(
          builder: (context) => const WelcomeScreen(),
        ),
      );
    },
    icon: const Icon(
      Icons.arrow_back,
      color: darkPurple,
      size: 28,
    ),
    tooltip: 'Back to Welcome',
  ),
),

const SizedBox(height: 10),

                          const Text(
                            'Hello, Achiever! 👋',
                            style: TextStyle(
                              fontSize: 29,
                              fontWeight: FontWeight.bold,
                              color: darkPurple,
                            ),
                          ),

                          const SizedBox(height: 8),

                          const Text(
                            'Plan smarter. Achieve more.',
                            style: TextStyle(
                              fontSize: 17,
                              color: Colors.grey,
                            ),
                          ),

                          const SizedBox(height: 35),

                          Text(
                            "Today's Tasks - $today",
                            style: const TextStyle(
                              fontSize: 23,
                              fontWeight: FontWeight.bold,
                              color: darkPurple,
                            ),
                          ),

                          const SizedBox(height: 18),

                          if (tasks.isEmpty)
                            const Center(
                              child: Padding(
                                padding: EdgeInsets.all(20),
                                child: Text(
                                  'No tasks planned for today yet.',
                                  style: TextStyle(
                                    color: Colors.grey,
                                    fontSize: 16,
                                  ),
                                ),
                              ),
                            ),

                          ...List.generate(
                            tasks.length,
                            (index) => taskCard(index),
                          ),

                          const SizedBox(height: 15),

                          SizedBox(
                            width: double.infinity,
                            height: 55,
                            child: ElevatedButton.icon(
                              onPressed: addTask,
                              icon: const Icon(Icons.add),
                              label: const Text(
                                'Add Task',
                                style: TextStyle(
                                  fontSize: 17,
                                  fontWeight: FontWeight.bold,
                                ),
                              ),
                              style: ElevatedButton.styleFrom(
                                backgroundColor: lavender,
                                foregroundColor: Colors.white,
                                shape: RoundedRectangleBorder(
                                  borderRadius:
                                      BorderRadius.circular(18),
                                ),
                              ),
                            ),
                          ),

                          const SizedBox(height: 20),
                        ],
                      ),
                    ),
                  ),
                ],
              ),
      ),

      bottomNavigationBar: NavigationBar(
        selectedIndex: 0,
        backgroundColor: const Color(0xFFF1EDF5),
        indicatorColor: lightLavender,
        onDestinationSelected: (index) {
          if (index == 1) {
            openScreen(PlannerScreen(initialDay: today));
          } else if (index == 2) {
            openScreen(const FocusScreen());
          } else if (index == 3) {
            openScreen(const SettingsScreen());
          }
        },
        destinations: const [
          NavigationDestination(
            icon: Icon(Icons.home_outlined),
            selectedIcon: Icon(Icons.home),
            label: 'Home',
          ),
          NavigationDestination(
            icon: Icon(Icons.calendar_month_outlined),
            label: 'Planner',
          ),
          NavigationDestination(
            icon: Icon(Icons.timer_outlined),
            label: 'Focus',
          ),
          NavigationDestination(
            icon: Icon(Icons.settings_outlined),
            label: 'Settings',
          ),
        ],
      ),
    );
  }

  Widget taskCard(int index) {
    final task = tasks[index];
    final bool completed = task['completed'] == true;

    final String title = (task['title'] ?? '').toString();
    final String description =
        (task['description'] ?? '').toString();
    final String deadline =
        (task['deadline'] ?? '').toString();

    return GestureDetector(
      onTap: () => toggleTask(index),
      child: Container(
        margin: const EdgeInsets.only(bottom: 14),
        padding: const EdgeInsets.all(18),
        decoration: BoxDecoration(
          color: Colors.white,
          borderRadius: BorderRadius.circular(20),
        ),
        child: Row(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Icon(
              completed
                  ? Icons.check_circle
                  : Icons.circle_outlined,
              color: lavender,
              size: 27,
            ),

            const SizedBox(width: 15),

            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    title,
                    style: TextStyle(
                      fontSize: 17,
                      fontWeight: FontWeight.bold,
                      color: darkPurple,
                      decoration: completed
                          ? TextDecoration.lineThrough
                          : TextDecoration.none,
                    ),
                  ),

                  if (description.isNotEmpty) ...[
                    const SizedBox(height: 7),
                    Text(
                      description,
                      style: const TextStyle(
                        fontSize: 14,
                        color: Colors.grey,
                      ),
                    ),
                  ],

                  if (deadline.isNotEmpty) ...[
                    const SizedBox(height: 9),
                    Row(
                      children: [
                        const Icon(
                          Icons.access_time,
                          color: lavender,
                          size: 16,
                        ),
                        const SizedBox(width: 6),
                        Expanded(
                          child: Text(
                            formatDeadline(deadline),
                            style: const TextStyle(
                              fontSize: 12,
                              color: lavender,
                            ),
                          ),
                        ),
                      ],
                    ),
                  ],
                ],
              ),
            ),
          ],
        ),
      ),
    );
  }
}
