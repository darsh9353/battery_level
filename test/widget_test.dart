import 'package:flutter_test/flutter_test.dart';

import 'package:battery_level/main.dart';

void main() {
  testWidgets('Home screen shows the log button', (WidgetTester tester) async {
    await tester.pumpWidget(const BatteryLoggerApp());
    expect(find.text('Log battery now'), findsOneWidget);
  });
}
