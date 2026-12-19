import 'package:flutter_test/flutter_test.dart';
import 'package:stommarket24/update.dart';

void main() {
  test('isNewer compares versions part by part', () {
    expect(UpdateCheck.isNewer('1.0.5', '1.0.4'), isTrue);
    expect(UpdateCheck.isNewer('1.0.10', '1.0.9'), isTrue);
    expect(UpdateCheck.isNewer('1.1', '1.0.9'), isTrue);
    expect(UpdateCheck.isNewer('1.0.4', '1.0.4'), isFalse);
    expect(UpdateCheck.isNewer('1.0.3', '1.0.4'), isFalse);
  });
}
