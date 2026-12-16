
import 'package:material_ui/material_ui.dart';

class FocusScreen extends StatefulWidget {
  const FocusScreen({super.key});

  @override
  State<FocusScreen> createState() => _FocusScreenState();
}

class _FocusScreenState extends State<FocusScreen> {
  bool isFocus = true;

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: const Color(0xFFF8F7FC),
      appBar: AppBar(
        title: const Text('Focus Timer'),
        backgroundColor: const Color(0xFFF8F7FC),
        foregroundColor: const Color(0xFF494267),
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
                color: Color(0xFF494267),
              ),
            ),
            const SizedBox(height: 30),
            SegmentedButton<bool>(
              segments: const [
                ButtonSegment(value: true, label: Text('Focus')),
                ButtonSegment(value: false, label: Text('Break')),
              ],
              selected: {isFocus},
              onSelectionChanged: (value) {
                setState(() => isFocus = value.first);
              },
            ),
            const SizedBox(height: 35),
            Text(
              isFocus ? '25:00' : '10:00',
              style: const TextStyle(
                fontSize: 65,
                fontWeight: FontWeight.bold,
                color: Color(0xFF8179B8),
              ),
            ),
            const SizedBox(height: 25),
            const Text(
              'One task at a time. You can do it!',
              style: TextStyle(color: Colors.grey, fontSize: 16),
            ),
          ],
        ),
      ),
    );
  }
}
