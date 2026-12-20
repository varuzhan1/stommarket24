import 'package:flutter_test/flutter_test.dart';
import 'package:material_ui/material_ui.dart';
import 'package:provider/provider.dart';
import 'package:shared_preferences/shared_preferences.dart';
import 'package:stommarket24/api.dart';
import 'package:stommarket24/state.dart';
import 'package:stommarket24/ui/intro.dart';

void main() {
  testWidgets('"Skip" closes the intro right away', (tester) async {
    SharedPreferences.setMockInitialValues({'sm24_lang': 'en'});
    final state = AppState(Api(), await SharedPreferences.getInstance());
    await tester.runAsync(state.init);
    OpeningIntro.enabled = true;
    await tester.pumpWidget(ChangeNotifierProvider.value(
      value: state,
      child: MaterialApp(home: const Scaffold(body: Text('HOME')), builder: (context, child) => OpeningIntro(child: child!)),
    ));
    await tester.pump(const Duration(milliseconds: 1000));
    await tester.tap(find.text('Skip'), warnIfMissed: true);
    await tester.pump();
    await tester.pump(const Duration(milliseconds: 500));
    await tester.pump();
    expect(find.text('Skip'), findsNothing);
    expect(find.text('HOME'), findsOneWidget);
  });
}
