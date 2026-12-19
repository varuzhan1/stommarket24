import 'package:flutter/foundation.dart';

import 'api.dart';

/// Push notifications: one design for iOS and Android. Both platforms get an FCM token (Firebase Cloud Messaging,
/// which also delivers to iPhones through APNs) and register it with the shop: POST /account/push-token
/// {token, platform, lang}; sign-out calls DELETE /account/push-token. The server sends admin "new order" and
/// "send to all" pushes to those tokens.
///
/// Switched off until the apps are published in both stores: [tokenSource] stays null, so nothing is asked or sent.
/// Turning it on = add firebase_messaging + its config files, set [tokenSource] in main(), build with PUSH=true.
class Push {
  static const enabled = bool.fromEnvironment('PUSH', defaultValue: false);

  /// Returns the device's FCM token (null if the user said no).
  static Future<String?> Function()? tokenSource;
  static String? _token;

  static String get platform => switch (defaultTargetPlatform) {
        TargetPlatform.iOS => 'ios',
        TargetPlatform.android => 'android',
        _ => 'web',
      };

  /// After sign-in.
  static Future<void> register(Api api, String lang) async {
    if (!enabled || tokenSource == null || kIsWeb) return;
    try {
      _token = await tokenSource!();
      if (_token != null) await api.post('/account/push-token', {'token': _token, 'platform': platform, 'lang': lang});
    } catch (_) {}
  }

  /// Before sign-out.
  static Future<void> unregister(Api api) async {
    final t = _token;
    if (t == null) return;
    _token = null;
    try {
      await api.delete('/account/push-token?token=${Uri.encodeQueryComponent(t)}');
    } catch (_) {}
  }
}
