import 'package:flutter_test/flutter_test.dart';
import 'package:material_ui/material_ui.dart';
import 'package:provider/provider.dart';
import 'package:shared_preferences/shared_preferences.dart';
import 'package:stommarket24/api.dart';
import 'package:stommarket24/state.dart';
import 'package:stommarket24/ui/intro.dart';

void main() {
  Future<Widget> app() async {
    SharedPreferences.setMockInitialValues({'sm24_lang': 'ru'});
    final state = AppState(Api(), await SharedPreferences.getInstance());
    return ChangeNotifierProvider.value(
      value: state,
      child: MaterialApp(
        home: const Scaffold(body: Text('HOME')),
        builder: (context, child) => OpeningIntro(child: child!),
      ),
    );
  }

  test('logo path parser reads the tooth outline', () {
    final b = parseSvgPath('M64 33.5C62 29 57.5 27.2 52.5 28.8L40 40Z').getBounds();
    expect(b.left, closeTo(40, 0.01));
    expect(b.right, closeTo(64, 0.01));
  });

  testWidgets('intro plays once over the app, then the app is shown', (tester) async {
    OpeningIntro.enabled = true;
    await tester.pumpWidget(await app());
    await tester.pump(const Duration(milliseconds: 1000));
    expect(find.text('Пропустить'), findsOneWidget);
    expect(find.text('КАТАЛОГ'), findsOneWidget);
    await tester.pump(const Duration(milliseconds: 4200));
    await tester.pump();
    expect(find.text('Пропустить'), findsNothing);
    expect(find.text('HOME'), findsOneWidget);

    // Not again in the same launch.
    await tester.pumpWidget(const SizedBox());
    await tester.pumpWidget(await app());
    await tester.pump(const Duration(milliseconds: 100));
    expect(find.text('Пропустить'), findsNothing);
  });
}
