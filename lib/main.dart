import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

void main() {
  runApp(const BatteryLoggerApp());
}

class BatteryLoggerApp extends StatelessWidget {
  const BatteryLoggerApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Battery Logger',
      theme: ThemeData(colorSchemeSeed: Colors.green, useMaterial3: true),
      home: const HomePage(),
    );
  }
}

class HomePage extends StatefulWidget {
  const HomePage({super.key});

  @override
  State<HomePage> createState() => _HomePageState();
}

class _HomePageState extends State<HomePage> {
  static const _channel = MethodChannel('battery_logger');

  bool _logging = false;

  @override
  void initState() {
    super.initState();
    // Quietly subscribe to the "battery_log" topic so pushes can target it.
    _channel.invokeMethod<String>('subscribe').catchError((_) => null);
  }

  Future<void> _logNow() async {
    setState(() => _logging = true);
    String msg;
    try {
      msg = await _channel.invokeMethod<String>('logNow') ?? 'Logged';
    } on PlatformException catch (e) {
      msg = e.message ?? 'Failed';
    }
    if (!mounted) return;
    setState(() => _logging = false);
    ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(msg)));
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Battery Logger')),
      body: Center(
        child: FilledButton.icon(
          icon: _logging
              ? const SizedBox(
                  width: 18,
                  height: 18,
                  child: CircularProgressIndicator(strokeWidth: 2))
              : const Icon(Icons.battery_std),
          label: const Text('Log battery now'),
          onPressed: _logging ? null : _logNow,
        ),
      ),
    );
  }
}
