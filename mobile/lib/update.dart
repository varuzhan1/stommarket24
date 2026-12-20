import 'dart:convert';

import 'package:flutter/foundation.dart';
import 'package:http/http.dart' as http;
import 'package:material_ui/material_ui.dart';
import 'package:package_info_plus/package_info_plus.dart';
import 'package:url_launcher/url_launcher.dart';

import 'state.dart';

const appStoreId = '6845613755';
const appStoreUrl = 'https://apps.apple.com/app/stommarket24/id$appStoreId';

/// iPhone/iPad: asks the App Store which version is live and, if it is newer than the installed one,
/// shows a window with an "Update" button that opens the App Store page. Shown once per app start;
/// works for every future release with no server setup.
class UpdateCheck {
  static bool _done = false;

  static Future<void> run(BuildContext context, AppState app) async {
    if (_done || kIsWeb || defaultTargetPlatform != TargetPlatform.iOS) return;
    _done = true;
    try {
      final installed = (await PackageInfo.fromPlatform()).version;
      final live = await _storeVersion();
      if (live == null || !isNewer(live, installed) || !context.mounted) return;
      await showDialog<void>(
        context: context,
        builder: (ctx) => AlertDialog(
          title: Text(app.t('upd.title')),
          content: Text(app.t('upd.text', {'v': live})),
          actions: [
            TextButton(onPressed: () => Navigator.pop(ctx), child: Text(app.t('upd.later'))),
            FilledButton(
              onPressed: () {
                Navigator.pop(ctx);
                launchUrl(Uri.parse(appStoreUrl), mode: LaunchMode.externalApplication);
              },
              child: Text(app.t('upd.update')),
            ),
          ],
        ),
      );
    } catch (_) {
      // No network or the App Store did not answer: try again on the next start.
    }
  }

  /// The app is sold in Armenia and Georgia, so look there first; the default storefront last.
  static Future<String?> _storeVersion() async {
    for (final country in ['am', 'ge', '']) {
      final q = country.isEmpty ? '' : '&country=$country';
      final res = await http
          .get(Uri.parse('https://itunes.apple.com/lookup?id=$appStoreId$q&t=${DateTime.now().millisecondsSinceEpoch}'))
          .timeout(const Duration(seconds: 8));
      if (res.statusCode != 200) continue;
      final results = jsonDecode(res.body)['results'];
      if (results is List && results.isNotEmpty) {
        final v = results.first['version']?.toString();
        if (v != null && v.isNotEmpty) return v;
      }
    }
    return null;
  }

  /// True when version [a] (e.g. "1.0.10") is newer than [b] ("1.0.9").
  static bool isNewer(String a, String b) {
    List<int> parts(String s) => s.split('.').map((p) => int.tryParse(p.replaceAll(RegExp(r'[^0-9]'), '')) ?? 0).toList();
    final x = parts(a), y = parts(b);
    for (var i = 0; i < 3; i++) {
      final xi = i < x.length ? x[i] : 0, yi = i < y.length ? y[i] : 0;
      if (xi != yi) return xi > yi;
    }
    return false;
  }
}
