import 'dart:convert';

import 'package:flutter/foundation.dart';
import 'package:flutter_secure_storage/flutter_secure_storage.dart';
import 'package:http/http.dart' as http;
import 'package:http_parser/http_parser.dart';

/// Environment the app was built for: local, test or prod. Chosen at build time with a file from `mobile/env/`:
/// `flutter run --dart-define-from-file=env/local.json` (no file = prod, so store builds always use the live shop).
const String appEnv = String.fromEnvironment('APP_ENV', defaultValue: 'prod');

/// Server address of that environment (see `mobile/env/*.json`); `--dart-define=API_BASE=...` overrides it.
/// An empty value (web preview only) means "the same address the page was opened from".
const String _apiBase = String.fromEnvironment('API_BASE', defaultValue: 'https://stommarket24.shop');

class ApiError implements Exception {
  ApiError(this.status, this.data);
  final int status;
  final dynamic data;

  /// Server error code, e.g. `phone_taken`, `invalid_credentials`, `phone_verification_required`.
  String get code => data is Map ? (data['error']?.toString() ?? '') : '';
  Map<String, dynamic> get fields => data is Map && data['fields'] is Map ? Map<String, dynamic>.from(data['fields']) : {};
  bool get isNetwork => status == 0;

  @override
  String toString() => 'ApiError($status, $data)';
}

/// JSON client for the Spring API (/api/v1). Sign-in uses the same session cookie as the website:
/// on phones the cookie is kept in the secure storage (Keychain / Keystore) and sent with every request;
/// in a browser the browser keeps it.
class Api {
  Api({http.Client? client, FlutterSecureStorage? storage})
      : _client = client ?? http.Client(),
        _storage = storage ?? const FlutterSecureStorage();

  final http.Client _client;
  final FlutterSecureStorage _storage;
  String? _cookie;
  VoidCallback? onUnauthorized;

  static const _cookieKey = 'sm24_session';

  String get base => _apiBase.isEmpty ? Uri.base.origin : _apiBase;

  Future<void> init() async {
    if (kIsWeb) return;
    try {
      _cookie = await _storage.read(key: _cookieKey);
    } catch (_) {
      _cookie = null;
    }
  }

  bool get hasSession => kIsWeb || _cookie != null;

  Future<void> clearSession() async {
    _cookie = null;
    if (!kIsWeb) {
      try {
        await _storage.delete(key: _cookieKey);
      } catch (_) {}
    }
  }

  /// Absolute URL for a product image (`/media/x.jpg` or an external link).
  String? image(String? path) {
    if (path == null || path.isEmpty) return null;
    if (path.startsWith('http')) return path;
    return '$base${path.startsWith('/') ? '' : '/'}$path';
  }

  Future<dynamic> get(String path, {Map<String, String>? query}) => _send('GET', path, query: query);
  Future<dynamic> post(String path, [Object? json]) => _send('POST', path, json: json ?? const {});
  Future<dynamic> patch(String path, Object json) => _send('PATCH', path, json: json);
  Future<dynamic> delete(String path) => _send('DELETE', path);
  Future<dynamic> put(String path, Object json) => _send('PUT', path, json: json);

  /// Multipart upload of one file in the field "file" (admin photo drafts).
  /// The server accepts only images, so the part carries an image content type (taken from the file name).
  Future<dynamic> upload(String path, List<int> bytes, String filename, {String? mimeType}) {
    final uri = Uri.parse('$base/api/v1$path');
    final ext = filename.toLowerCase().split('.').last;
    final type = mimeType != null && mimeType.startsWith('image/')
        ? mimeType
        : switch (ext) { 'png' => 'image/png', 'webp' => 'image/webp', _ => 'image/jpeg' };
    final req = http.MultipartRequest('POST', uri)
      ..files.add(http.MultipartFile.fromBytes('file', bytes, filename: filename, contentType: MediaType.parse(type)));
    return _sendRequest(req, path, timeout: const Duration(seconds: 90));
  }

  Future<dynamic> _send(String method, String path, {Map<String, String>? query, Object? json}) async {
    final q = query == null ? null : (Map.of(query)..removeWhere((_, v) => v.isEmpty));
    final uri = Uri.parse('$base/api/v1$path').replace(queryParameters: q == null || q.isEmpty ? null : q);
    final req = http.Request(method, uri);
    req.headers['Accept'] = 'application/json';
    if (json != null) {
      req.headers['Content-Type'] = 'application/json; charset=utf-8';
      req.body = jsonEncode(json);
    }
    return _sendRequest(req, path);
  }

  Future<dynamic> _sendRequest(http.BaseRequest req, String path, {Duration timeout = const Duration(seconds: 25)}) async {
    req.headers['Accept'] = 'application/json';
    if (!kIsWeb && _cookie != null) req.headers['Cookie'] = _cookie!;

    http.Response res;
    try {
      res = await http.Response.fromStream(await _client.send(req).timeout(timeout));
    } catch (_) {
      throw ApiError(0, {'error': 'network'});
    }
    await _rememberCookie(res);
    dynamic data;
    if (res.bodyBytes.isNotEmpty) {
      try {
        data = jsonDecode(utf8.decode(res.bodyBytes));
      } catch (_) {
        data = null;
      }
    }
    if (res.statusCode >= 200 && res.statusCode < 300) return data;
    if (res.statusCode == 401 && !path.startsWith('/auth/login')) onUnauthorized?.call();
    throw ApiError(res.statusCode, data);
  }

  Future<void> _rememberCookie(http.Response res) async {
    if (kIsWeb) return;
    final raw = res.headers['set-cookie'];
    if (raw == null) return;
    final m = RegExp(r'JSESSIONID=([^;,\s]*)').firstMatch(raw);
    if (m == null) return;
    final value = m.group(1)!;
    if (value.isEmpty) {
      await clearSession();
      return;
    }
    _cookie = 'JSESSIONID=$value';
    try {
      await _storage.write(key: _cookieKey, value: _cookie);
    } catch (_) {}
  }
}
