
import 'dart:async';
import 'package:flutter/material.dart';

class FocusScreen extends StatefulWidget {
  const FocusScreen({super.key});

  @override
  State<FocusScreen> createState() => _FocusScreenState();
}

class _FocusScreenState extends State<FocusScreen> {
  static const Color lavender = Color(0xFF8179B8);
  static const Color darkPurple = Color(0xFF494267);

  bool isFocus = true;
  bool isRunning = false;

  int focusMinutes = 25;
  int breakMinutes = 10;
  int remainingSeconds = 25 * 60;

  Timer? countdownTimer;

  void selectMode(bool focusMode) {
    countdownTimer?.cancel();

    setState(() {
      isFocus = focusMode;
      isRunning = false;
      remainingSeconds =
          (focusMode ? focusMinutes : breakMinutes) * 60;
    });
  }

  void startTimer() {
    if (remainingSeconds == 0) {
      resetTimer();
    }

    countdownTimer?.cancel();

    setState(() {
      isRunning = true;
    });

    countdownTimer = Timer.periodic(
      const Duration(seconds: 1),
      (timer) {
        if (!mounted) {
          timer.cancel();
          return;
        }

        if (remainingSeconds > 1) {
          setState(() {
            remainingSeconds--;
          });
        } else {
          timer.cancel();

          setState(() {
            remainingSeconds = 0;
            isRunning = false;
          });

          ScaffoldMessenger.of(context).showSnackBar(
            SnackBar(
              content: Text(
                isFocus
                    ? 'Focus session completed! Great work! 🎉'
                    : 'Break completed! Ready to focus again? 💜',
              ),
              backgroundColor: lavender,
            ),
          );
        }
      },
    );
  }

  void pauseTimer() {
    countdownTimer?.cancel();

    setState(() {
      isRunning = false;
    });
  }

  void resetTimer() {
    countdownTimer?.cancel();

    setState(() {
      isRunning = false;
      remainingSeconds =
          (isFocus ? focusMinutes : breakMinutes) * 60;
    });
  }

  void setCustomTime() {
    final controller = TextEditingController(
      text: (isFocus ? focusMinutes : breakMinutes).toString(),
    );

    showDialog(
      context: context,
      builder: (dialogContext) {
        return AlertDialog(
          title: Text(
            'Set ${isFocus ? 'Focus' : 'Break'} Duration',
            style: const TextStyle(color: darkPurple),
          ),
          content: TextField(
            controller: controller,
            keyboardType: TextInputType.number,
            decoration: const InputDecoration(
              labelText: 'Minutes',
              hintText: 'Enter minutes (1–180)',
              border: OutlineInputBorder(),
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
              style: ElevatedButton.styleFrom(
                backgroundColor: lavender,
                foregroundColor: Colors.white,
              ),
              onPressed: () {
                final minutes = int.tryParse(controller.text.trim());

                if (minutes == null || minutes < 1 || minutes > 180) {
                  ScaffoldMessenger.of(context).showSnackBar(
                    const SnackBar(
                      content: Text('Enter a number between 1 and 180.'),
                    ),
                  );
                  return;
                }

                countdownTimer?.cancel();

                setState(() {
                  isRunning = false;

                  if (isFocus) {
                    focusMinutes = minutes;
                  } else {
                    breakMinutes = minutes;
                  }

                  remainingSeconds = minutes * 60;
                });

                Navigator.pop(dialogContext);
              },
              child: const Text('Save'),
            ),
          ],
        );
      },
    ).then((_) {
      controller.dispose();
    });
  }

  String get formattedTime {
    final minutes = remainingSeconds ~/ 60;
    final seconds = remainingSeconds % 60;

    return '${minutes.toString().padLeft(2, '0')}:'
        '${seconds.toString().padLeft(2, '0')}';
  }

  @override
  void dispose() {
    countdownTimer?.cancel();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: const Color(0xFFF8F7FC),
      appBar: AppBar(
        title: const Text('Focus Timer'),
        backgroundColor: const Color(0xFFF8F7FC),
        foregroundColor: darkPurple,
        elevation: 0,
      ),
      body: Center(
        child: Column(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            const Text(
              'Stay Focused! 🎯',
              style: TextStyle(
                fontSize: 26,
                fontWeight: FontWeight.bold,
                color: darkPurple,
              ),
            ),

            const SizedBox(height: 30),

            SegmentedButton<bool>(
              segments: const [
                ButtonSegment(
                  value: true,
                  label: Text('Focus'),
                ),
                ButtonSegment(
                  value: false,
                  label: Text('Break'),
                ),
              ],
              selected: {isFocus},
              onSelectionChanged: (value) {
                selectMode(value.first);
              },
            ),

            const SizedBox(height: 25),

            Text(
              formattedTime,
              style: const TextStyle(
                fontSize: 65,
                fontWeight: FontWeight.bold,
                color: lavender,
              ),
            ),

            const SizedBox(height: 10),

            Text(
              isFocus ? 'Focus Session' : 'Break Time',
              style: const TextStyle(
                fontSize: 18,
                color: darkPurple,
                fontWeight: FontWeight.w600,
              ),
            ),

            const SizedBox(height: 15),

            TextButton.icon(
              onPressed: setCustomTime,
              icon: const Icon(Icons.edit, size: 18),
              label: const Text('Customize Duration'),
              style: TextButton.styleFrom(
                foregroundColor: lavender,
              ),
            ),

            const SizedBox(height: 20),

            Row(
              mainAxisAlignment: MainAxisAlignment.center,
              children: [
                ElevatedButton.icon(
                  onPressed: isRunning ? pauseTimer : startTimer,
                  icon: Icon(
                    isRunning ? Icons.pause : Icons.play_arrow,
                  ),
                  label: Text(isRunning ? 'Pause' : 'Start'),
                  style: ElevatedButton.styleFrom(
                    backgroundColor: lavender,
                    foregroundColor: Colors.white,
                    padding: const EdgeInsets.symmetric(
                      horizontal: 28,
                      vertical: 15,
                    ),
                  ),
                ),

                const SizedBox(width: 15),

                OutlinedButton.icon(
                  onPressed: resetTimer,
                  icon: const Icon(Icons.refresh),
                  label: const Text('Reset'),
                  style: OutlinedButton.styleFrom(
                    foregroundColor: darkPurple,
                    padding: const EdgeInsets.symmetric(
                      horizontal: 22,
                      vertical: 15,
                    ),
                  ),
                ),
              ],
            ),

            const SizedBox(height: 30),

            const Text(
              'One task at a time. You can do it!',
              style: TextStyle(
                color: Colors.grey,
                fontSize: 16,
              ),
            ),
          ],
        ),
      ),
    );
  }
}
