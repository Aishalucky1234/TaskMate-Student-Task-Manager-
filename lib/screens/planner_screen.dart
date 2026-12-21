
import 'dart:convert';
import 'package:flutter/material.dart';
import 'package:shared_preferences/shared_preferences.dart';
import 'package:fluttertoast/fluttertoast.dart';
import '../services/notification_service.dart';
class PlannerScreen extends StatefulWidget {
   final String? initialDay;

  const PlannerScreen({
    super.key,
    this.initialDay,
  });
  @override
  State<PlannerScreen> createState() => _PlannerScreenState();
}

class _PlannerScreenState extends State<PlannerScreen> {
  static const Color lavender = Color(0xFF8179B8);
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

  final Map<String, List<Map<String, dynamic>>> tasksByDay = {
    'Monday': [],
    'Tuesday': [],
    'Wednesday': [],
    'Thursday': [],
    'Friday': [],
    'Saturday': [],
    'Sunday': [],
  };

  bool isLoading = true;

  @override
  void initState() {
    super.initState();
    loadTasks();
  }

  Future<void> loadTasks() async {
    final prefs = await SharedPreferences.getInstance();
    final savedTasks = prefs.getString('weeklyPlannerTasks');

    if (savedTasks != null) {
      final Map<String, dynamic> decoded = jsonDecode(savedTasks);

      for (final day in days) {
        final dayTasks = decoded[day];

        if (dayTasks != null) {
          tasksByDay[day] = List<Map<String, dynamic>>.from(
            (dayTasks as List).map((task) {
              final Map<String, dynamic> item =
                  Map<String, dynamic>.from(task);

              item['title'] ??= '';
              item['description'] ??= '';
              item['completed'] ??= false;
              item['deadline'] ??= '';

              return item;
            }),
          );
        }
      }
    }

    if (!mounted) return;

    setState(() {
      isLoading = false;
    });
  }

  Future<void> saveTasks() async {
    final prefs = await SharedPreferences.getInstance();

    await prefs.setString(
      'weeklyPlannerTasks',
      jsonEncode(tasksByDay),
    );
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

  Future<void> showTaskDialog(
    String day, {
    int? editIndex,
  }) async {
    final bool isEditing = editIndex != null;

    final oldTask = isEditing
        ? tasksByDay[day]![editIndex]
        : <String, dynamic>{};

    final titleController = TextEditingController(
      text: oldTask['title'] ?? '',
    );

    final descriptionController = TextEditingController(
      text: oldTask['description'] ?? '',
    );

    DateTime? selectedDeadline;

    final savedDeadline = oldTask['deadline'] ?? '';

    if (savedDeadline.toString().isNotEmpty) {
      selectedDeadline = DateTime.tryParse(savedDeadline.toString());
    }

    final result = await showDialog<Map<String, dynamic>>(
      context: context,
      builder: (dialogContext) {
        return StatefulBuilder(
          builder: (context, dialogSetState) {
            Future<void> chooseDate() async {
              final now = DateTime.now();

              final picked = await showDatePicker(
                context: context,
                initialDate: selectedDeadline ?? now,
                firstDate: DateTime(2020),
                lastDate: DateTime(2100),
              );

              if (picked != null) {
                dialogSetState(() {
                  selectedDeadline = DateTime(
                    picked.year,
                    picked.month,
                    picked.day,
                    selectedDeadline?.hour ?? 9,
                    selectedDeadline?.minute ?? 0,
                  );
                });
              }
            }

            Future<void> chooseTime() async {
              final picked = await showTimePicker(
                context: context,
                initialTime: selectedDeadline != null
                    ? TimeOfDay.fromDateTime(selectedDeadline!)
                    : TimeOfDay.now(),
              );

              if (picked != null) {
                final current = selectedDeadline ?? DateTime.now();

                dialogSetState(() {
                  selectedDeadline = DateTime(
                    current.year,
                    current.month,
                    current.day,
                    picked.hour,
                    picked.minute,
                  );
                });
              }
            }

            return AlertDialog(
              title: Text(
                isEditing ? 'Edit Task' : 'Add Task to $day',
                style: const TextStyle(color: darkPurple),
              ),
              content: SingleChildScrollView(
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  children: [
                    TextField(
                      controller: titleController,
                      autofocus: true,
                      decoration: const InputDecoration(
                        labelText: 'Task Title',
                        hintText: 'Enter task name',
                        border: OutlineInputBorder(),
                      ),
                    ),

                    const SizedBox(height: 15),

                    TextField(
                      controller: descriptionController,
                      maxLines: 3,
                      decoration: const InputDecoration(
                        labelText: 'Description',
                        hintText: 'Describe what you need to do',
                        border: OutlineInputBorder(),
                      ),
                    ),

                    const SizedBox(height: 15),

                    ListTile(
                      contentPadding: EdgeInsets.zero,
                      leading: const Icon(
                        Icons.calendar_today,
                        color: lavender,
                      ),
                      title: const Text('Deadline Date'),
                      subtitle: Text(
                        selectedDeadline == null
                            ? 'No date selected'
                            : '${selectedDeadline!.day}/'
                                '${selectedDeadline!.month}/'
                                '${selectedDeadline!.year}',
                      ),
                      onTap: chooseDate,
                    ),

                    ListTile(
                      contentPadding: EdgeInsets.zero,
                      leading: const Icon(
                        Icons.access_time,
                        color: lavender,
                      ),
                      title: const Text('Deadline Time'),
                      subtitle: Text(
                        selectedDeadline == null
                            ? 'No time selected'
                            : TimeOfDay.fromDateTime(
                                selectedDeadline!,
                              ).format(context),
                      ),
                      onTap: chooseTime,
                    ),

                    if (selectedDeadline != null)
                      TextButton.icon(
                        onPressed: () {
                          dialogSetState(() {
                            selectedDeadline = null;
                          });
                        },
                        icon: const Icon(Icons.clear),
                        label: const Text('Remove Deadline'),
                        style: TextButton.styleFrom(
                          foregroundColor: Colors.redAccent,
                        ),
                      ),
                  ],
                ),
              ),
              actions: [
                TextButton(
                  onPressed: () {
                    Navigator.pop(dialogContext);
                  },
                  child: const Text('Cancel'),
                ),

                ElevatedButton(
                  onPressed: () {
                    if (titleController.text.trim().isEmpty) {
                      return;
                    }

                    Navigator.pop(dialogContext, {
                      'title': titleController.text.trim(),
                      'description':
                          descriptionController.text.trim(),
                      'deadline':
                          selectedDeadline?.toIso8601String() ?? '',
                    });
                  },
                  style: ElevatedButton.styleFrom(
                    backgroundColor: lavender,
                    foregroundColor: Colors.white,
                  ),
                  child: Text(isEditing ? 'Save Changes' : 'Add Task'),
                ),
              ],
            );
          },
        );
      },
    );

    titleController.dispose();
    descriptionController.dispose();

    if (!mounted || result == null) return;

    setState(() {
      if (isEditing) {
        final oldTask = tasksByDay[day]![editIndex];
        final completed = oldTask['completed'] ?? false;

        tasksByDay[day]![editIndex] = {
          ...result,
          'completed': completed,
          'notificationId': oldTask['notificationId'] ??
              DateTime.now().microsecondsSinceEpoch.remainder(2000000000),
        };
      } else {
        final taskId =
            DateTime.now().microsecondsSinceEpoch.remainder(2000000000);

        tasksByDay[day]!.add({
          ...result,
          'completed': false,
          'notificationId': taskId,
        });
      }
    });

    await saveTasks();
    final savedTask = tasksByDay[day]![isEditing
    ? editIndex
    : tasksByDay[day]!.length - 1];

final notificationId = savedTask['notificationId'] as int;
final deadline = DateTime.tryParse(
  savedTask['deadline']?.toString() ?? '',
);

await NotificationService.cancelTaskDeadline(notificationId);

if (deadline != null) {
  await NotificationService.scheduleTaskDeadline(
    id: notificationId,
    taskTitle: savedTask['title'].toString(),
    deadline: deadline,
  );
}

    Fluttertoast.showToast(
      msg: isEditing
          ? 'Task updated successfully'
          : 'Task added successfully',
    );
  }

  Future<void> addTask(String day) async {
    await showTaskDialog(day);
  }

  Future<void> editTask(String day, int index) async {
    await showTaskDialog(day, editIndex: index);
  }

 Future<void> toggleTask(String day, int index) async {
  final task = tasksByDay[day]![index];
  final notificationId = task['notificationId'] as int?;
  final completed = !(task['completed'] ?? false);

  setState(() {
    task['completed'] = completed;
  });

  if (notificationId != null) {
    if (completed) {
      await NotificationService.cancelTaskDeadline(notificationId);
    } else {
      final deadline = DateTime.tryParse(
        task['deadline']?.toString() ?? '',
      );

      if (deadline != null) {
        await NotificationService.scheduleTaskDeadline(
          id: notificationId,
          taskTitle: task['title'].toString(),
          deadline: deadline,
        );
      }
    }
  }

  await saveTasks();
}

  Future<void> deleteTask(String day, int index) async {
  final task = tasksByDay[day]![index];
  final notificationId = task['notificationId'] as int?;

  if (notificationId != null) {
    await NotificationService.cancelTaskDeadline(notificationId);
  }

  setState(() {
    tasksByDay[day]!.removeAt(index);
  });

  await saveTasks();

  Fluttertoast.showToast(
    msg: 'Task deleted successfully',
  );
}
  int completedTasks(String day) {
    return tasksByDay[day]!
        .where((task) => task['completed'] == true)
        .length;
  }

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
      body: isLoading
          ? const Center(
              child: CircularProgressIndicator(
                color: lavender,
              ),
            )
          : ListView(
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
                  style: TextStyle(
                    fontSize: 16,
                    color: Colors.grey,
                  ),
                ),
                const SizedBox(height: 25),

                for (final day in days)
                  Card(
                    color: Colors.white,
                    margin: const EdgeInsets.only(bottom: 12),
                    shape: RoundedRectangleBorder(
                      borderRadius: BorderRadius.circular(16),
                    ),
                    child: ExpansionTile(
                      initiallyExpanded: day == widget.initialDay,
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
                      subtitle: Text(
                        '${completedTasks(day)} of '
                        '${tasksByDay[day]!.length} tasks completed',
                        style: const TextStyle(color: Colors.grey),
                      ),
                      childrenPadding: const EdgeInsets.fromLTRB(
                        15, 0, 15, 15,
                      ),
                      children: [
                        if (tasksByDay[day]!.isEmpty)
                          const Padding(
                            padding: EdgeInsets.all(12),
                            child: Text(
                              'No tasks added yet.',
                              style: TextStyle(color: Colors.grey),
                            ),
                          ),

                        for (int i = 0;
                            i < tasksByDay[day]!.length;
                            i++)
                          ListTile(
                            contentPadding: EdgeInsets.zero,
                            leading: Checkbox(
                              value: tasksByDay[day]![i]['completed']
                                  ?? false,
                              activeColor: lavender,
                              onChanged: (_) {
                                toggleTask(day, i);
                              },
                            ),
                            title: Text(
                              tasksByDay[day]![i]['title'] ?? '',
                              style: TextStyle(
                                color: darkPurple,
                                decoration:
                                    tasksByDay[day]![i]['completed']
                                        ? TextDecoration.lineThrough
                                        : TextDecoration.none,
                              ),
                            ),
                            subtitle: Column(
                              crossAxisAlignment:
                                  CrossAxisAlignment.start,
                              children: [
                                if ((tasksByDay[day]![i]['description']
                                            ?? '')
                                        .toString()
                                        .isNotEmpty)
                                  Padding(
                                    padding: const EdgeInsets.only(top: 4),
                                    child: Text(
                                      tasksByDay[day]![i]['description'],
                                      style: const TextStyle(
                                        color: Colors.grey,
                                      ),
                                    ),
                                  ),

                                if ((tasksByDay[day]![i]['deadline']
                                            ?? '')
                                        .toString()
                                        .isNotEmpty)
                                  Padding(
                                    padding: const EdgeInsets.only(top: 6),
                                    child: Row(
                                      children: [
                                        const Icon(
                                          Icons.access_time,
                                          size: 15,
                                          color: lavender,
                                        ),
                                        const SizedBox(width: 5),
                                        Text(
                                          formatDeadline(
                                            tasksByDay[day]![i]['deadline'],
                                          ),
                                          style: const TextStyle(
                                            color: lavender,
                                            fontSize: 12,
                                          ),
                                        ),
                                      ],
                                    ),
                                  ),
                              ],
                            ),
                            trailing: Row(
                              mainAxisSize: MainAxisSize.min,
                              children: [
                                IconButton(
                                  tooltip: 'Edit Task',
                                  icon: const Icon(
                                    Icons.edit_outlined,
                                    color: lavender,
                                  ),
                                  onPressed: () {
                                    editTask(day, i);
                                  },
                                ),
                                IconButton(
                                  tooltip: 'Delete Task',
                                  icon: const Icon(
                                    Icons.delete_outline,
                                    color: Colors.redAccent,
                                  ),
                                  onPressed: () {
                                    deleteTask(day, i);
                                  },
                                ),
                              ],
                            ),
                          ),

                        const SizedBox(height: 8),

                        SizedBox(
                          width: double.infinity,
                          child: OutlinedButton.icon(
                            onPressed: () => addTask(day),
                            icon: const Icon(Icons.add),
                            label: const Text('Add Task'),
                            style: OutlinedButton.styleFrom(
                              foregroundColor: lavender,
                            ),
                          ),
                        ),
                      ],
                    ),
                  ),
              ],
            ),
    );
  }
}
