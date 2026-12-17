import 'package:flutter/material.dart';
import 'screens/welcome_screen.dart';
void main() {
  runApp(const TaskMateApp());
}

class TaskMateApp extends StatelessWidget {
  const TaskMateApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
  debugShowCheckedModeBanner: false,
  title: 'TaskMate',
  theme: ThemeData(
    colorScheme: ColorScheme.fromSeed(
      seedColor: const Color(0xFF8179B8),
    ),
    useMaterial3: true,
  ),
  home: const WelcomeScreen(),
);
  }
}
