import 'package:flutter/gestures.dart';
import 'package:material_ui/material_ui.dart';
import 'package:url_launcher/url_launcher.dart';

import 'package:provider/provider.dart';

import '../api.dart';
import '../state.dart';
import 'common.dart';
import 'product.dart';

/// The site's consultant chat (/api/v1/assistant). With an AI key on the server it is an AI chat,
/// otherwise ready answers about delivery and ordering plus catalog search ("basic" mode).
/// The conversation lives while the app runs, like the site keeps it for the browser tab.
class AssistantChat {
  static final List<Map<String, String>> messages = [];
  static String mode = 'ai';

  static void open(BuildContext context) =>
      Navigator.of(context, rootNavigator: true).push(MaterialPageRoute(builder: (_) => const AssistantScreen(), fullscreenDialog: true));
}

const _bot = 'assets/consultant-robot.webp';

/// Round robot button that opens the chat (home and catalog screens).
class AssistantFab extends StatelessWidget {
  const AssistantFab({super.key});
  @override
  Widget build(BuildContext context) {
    return Tooltip(
      message: context.t(AssistantChat.mode == 'basic' ? 'ai.basicTitle' : 'ai.title'),
      child: Material(
        color: Colors.white,
        shape: const CircleBorder(side: BorderSide(color: C.lime, width: 2)),
        elevation: 6,
        child: InkWell(
          customBorder: const CircleBorder(),
          onTap: () => AssistantChat.open(context),
          child: const Padding(padding: EdgeInsets.all(4), child: _Bot(size: 52)),
        ),
      ),
    );
  }
}

class _Bot extends StatelessWidget {
  const _Bot({required this.size, this.dot = true});
  final double size;
  final bool dot;
  @override
  Widget build(BuildContext context) => SizedBox(
        width: size,
        height: size,
        child: Stack(children: [
          ClipOval(child: Image.asset(_bot, width: size, height: size, fit: BoxFit.contain)),
          if (dot)
            Positioned(
              right: size * .02,
              bottom: size * .02,
              child: Container(
                width: size * .24,
                height: size * .24,
                decoration: BoxDecoration(color: const Color(0xFF22C55E), shape: BoxShape.circle, border: Border.all(color: Colors.white, width: 2)),
              ),
            ),
        ]),
      );
}

class AssistantScreen extends StatefulWidget {
  const AssistantScreen({super.key});
  @override
  State<AssistantScreen> createState() => _AssistantScreenState();
}

class _AssistantScreenState extends State<AssistantScreen> {
  final _input = TextEditingController();
  final _scroll = ScrollController();
  bool _busy = false;

  List<Map<String, String>> get _msgs => AssistantChat.messages;
  bool get _basic => AssistantChat.mode == 'basic';
  String _v(String k) => context.t(_basic ? 'ai.basic${k[0].toUpperCase()}${k.substring(1)}' : 'ai.$k');

  @override
  void initState() {
    super.initState();
    context.api.get('/assistant').then((r) {
      if (!mounted || r is! Map) return;
      setState(() => AssistantChat.mode = r['mode'] == 'basic' ? 'basic' : 'ai');
    }).catchError((_) {});
  }

  @override
  void dispose() {
    _input.dispose();
    _scroll.dispose();
    super.dispose();
  }

  void _toEnd() => WidgetsBinding.instance.addPostFrameCallback((_) {
        if (_scroll.hasClients) _scroll.animateTo(_scroll.position.maxScrollExtent, duration: const Duration(milliseconds: 250), curve: Curves.easeOut);
      });

  Future<void> _ask(String text) async {
    text = text.trim();
    if (text.isEmpty || _busy) return;
    final lang = context.read<AppState>().lang;
    setState(() {
      _msgs.removeWhere((m) => m['error'] == '1');
      _msgs.add({'role': 'user', 'text': text});
      _input.clear();
      _busy = true;
    });
    _toEnd();
    try {
      final r = await context.api.post('/assistant/chat', {
        'lang': lang,
        'messages': [for (final m in _msgs) {'role': m['role'], 'text': m['text']}],
      });
      _msgs.add({'role': 'assistant', 'text': '${(r as Map)['reply'] ?? ''}'});
      if (r['mode'] is String) AssistantChat.mode = r['mode'] == 'basic' ? 'basic' : 'ai';
    } on ApiError catch (e) {
      if (!mounted) return;
      _msgs.add({'role': 'assistant', 'text': context.tr(e.status == 429 ? 'ai.busy' : 'ai.err'), 'error': '1'});
    } finally {
      if (mounted) setState(() => _busy = false);
      _toEnd();
    }
  }

  /// Links in answers point at site pages: open products, the catalog and the cart inside the app.
  void _openLink(String url) {
    final u = Uri.parse(url.startsWith('/') ? 'https://stommarket24.shop$url' : url);
    final page = u.path.replaceAll('/', '');
    final slug = u.queryParameters['slug'];
    final nav = Navigator.of(context);
    if (page == 'product.html' && slug != null && slug.isNotEmpty) {
      nav.push(MaterialPageRoute(builder: (_) => ProductScreen(slug: slug)));
    } else if (page == 'catalog.html') {
      nav.pop();
      ShellNav.openCatalog?.call(category: u.queryParameters['category'] ?? '', q: u.queryParameters['q'] ?? '');
    } else if (page == 'cart.html') {
      nav.pop();
      ShellNav.openTab?.call(2);
    } else if (page == 'account.html') {
      nav.pop();
      ShellNav.openTab?.call(3);
    } else {
      final ext = url.startsWith('/') ? Uri.parse('${context.read<Api>().base}$url') : u;
      launchUrl(ext, mode: LaunchMode.externalApplication);
    }
  }

  @override
  Widget build(BuildContext context) {
    final chips = _v('chips').split('|');
    return Scaffold(
      backgroundColor: C.paper,
      appBar: AppBar(
        titleSpacing: 0,
        title: Row(children: [
          const _Bot(size: 40),
          const SizedBox(width: 10),
          Expanded(
            child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
              Text(_v('title'), style: const TextStyle(fontSize: 16, fontWeight: FontWeight.w800)),
              Text('${context.t('ai.online')} · ${context.t('ai.sub')}', maxLines: 1, overflow: TextOverflow.ellipsis, style: const TextStyle(fontSize: 12, color: C.muted)),
            ]),
          ),
        ]),
        actions: [
          IconButton(
            tooltip: context.t('ai.reset'),
            icon: const Icon(Icons.add_comment_outlined),
            onPressed: _busy ? null : () => setState(_msgs.clear),
          ),
        ],
      ),
      body: SafeArea(
        child: Column(children: [
          Expanded(
            child: ListView(controller: _scroll, padding: const EdgeInsets.fromLTRB(14, 16, 14, 8), children: [
              Center(
                child: Column(children: [
                  const _Bot(size: 84),
                  const SizedBox(height: 6),
                  Text(_v('title'), style: const TextStyle(fontWeight: FontWeight.w800, fontSize: 16)),
                  const SizedBox(height: 14),
                ]),
              ),
              _Bubble(role: 'assistant', text: _v('hello'), onLink: _openLink),
              for (final m in _msgs) _Bubble(role: m['role']!, text: m['text']!, error: m['error'] == '1', onLink: _openLink),
              if (_msgs.isEmpty)
                Padding(
                  padding: const EdgeInsets.only(top: 6, left: 38),
                  child: Wrap(spacing: 8, runSpacing: 8, children: [
                    for (final c in chips)
                      ActionChip(
                        label: Text(c, style: const TextStyle(fontSize: 13)),
                        backgroundColor: Colors.white,
                        side: const BorderSide(color: C.line),
                        onPressed: () => _ask(c),
                      ),
                  ]),
                ),
              if (_busy) const _Typing(),
            ]),
          ),
          Container(
            padding: const EdgeInsets.fromLTRB(12, 8, 8, 6),
            decoration: const BoxDecoration(color: Colors.white, border: Border(top: BorderSide(color: C.line))),
            child: Column(children: [
              Row(crossAxisAlignment: CrossAxisAlignment.end, children: [
                Expanded(
                  child: TextField(
                    controller: _input,
                    minLines: 1,
                    maxLines: 5,
                    maxLength: 2000,
                    textInputAction: TextInputAction.send,
                    onSubmitted: _ask,
                    decoration: InputDecoration(hintText: context.t('ai.placeholder'), counterText: '', isDense: true),
                  ),
                ),
                const SizedBox(width: 6),
                IconButton.filled(
                  tooltip: context.t('ai.send'),
                  style: IconButton.styleFrom(backgroundColor: C.ink, foregroundColor: Colors.white),
                  onPressed: _busy ? null : () => _ask(_input.text),
                  icon: const Icon(Icons.arrow_upward),
                ),
              ]),
              Padding(
                padding: const EdgeInsets.only(top: 6),
                child: Text(_v('note'), textAlign: TextAlign.center, style: const TextStyle(fontSize: 11, color: C.muted)),
              ),
            ]),
          ),
        ]),
      ),
    );
  }
}

class _Typing extends StatelessWidget {
  const _Typing();
  @override
  Widget build(BuildContext context) => const Padding(
        padding: EdgeInsets.only(top: 4, bottom: 8),
        child: Row(children: [
          _Bot(size: 30, dot: false),
          SizedBox(width: 8),
          SizedBox(width: 22, height: 22, child: CircularProgressIndicator(strokeWidth: 2.5, color: C.teal)),
        ]),
      );
}

class _Bubble extends StatefulWidget {
  const _Bubble({required this.role, required this.text, required this.onLink, this.error = false});
  final String role, text;
  final bool error;
  final void Function(String url) onLink;
  @override
  State<_Bubble> createState() => _BubbleState();
}

class _BubbleState extends State<_Bubble> {
  final _taps = <TapGestureRecognizer>[];

  @override
  void dispose() {
    for (final t in _taps) {
      t.dispose();
    }
    super.dispose();
  }

  static final _token = RegExp(r'\*\*(.+?)\*\*|\[([^\]]+)\]\(((?:/|https://)[^)\s]*)\)');

  /// Minimal Markdown, like the site: bold, links, bullet and numbered lists.
  List<InlineSpan> _spans(String src) {
    for (final t in _taps) {
      t.dispose();
    }
    _taps.clear();
    final out = <InlineSpan>[];
    final lines = src.split('\n');
    for (var i = 0; i < lines.length; i++) {
      var line = lines[i].trimRight().replaceFirst(RegExp(r'^#+\s*'), '');
      final bullet = RegExp(r'^\s*[-*•]\s+').firstMatch(line);
      if (bullet != null) line = '•  ${line.substring(bullet.end)}';
      var pos = 0;
      for (final m in _token.allMatches(line)) {
        if (m.start > pos) out.add(TextSpan(text: line.substring(pos, m.start)));
        if (m.group(1) != null) {
          out.add(TextSpan(text: m.group(1), style: const TextStyle(fontWeight: FontWeight.w700)));
        } else {
          final url = m.group(3)!;
          final tap = TapGestureRecognizer()..onTap = () => widget.onLink(url);
          _taps.add(tap);
          out.add(TextSpan(text: m.group(2), recognizer: tap, style: const TextStyle(color: C.teal, fontWeight: FontWeight.w600, decoration: TextDecoration.underline)));
        }
        pos = m.end;
      }
      if (pos < line.length) out.add(TextSpan(text: line.substring(pos)));
      if (i < lines.length - 1) out.add(const TextSpan(text: '\n'));
    }
    return out;
  }

  @override
  Widget build(BuildContext context) {
    final me = widget.role == 'user';
    final bubble = Container(
      constraints: BoxConstraints(maxWidth: MediaQuery.sizeOf(context).width * .78),
      padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 10),
      decoration: BoxDecoration(
        color: me ? C.ink : (widget.error ? const Color(0xFFFDECEA) : Colors.white),
        border: me ? null : Border.all(color: C.line),
        borderRadius: BorderRadius.only(
          topLeft: const Radius.circular(18),
          topRight: const Radius.circular(18),
          bottomLeft: Radius.circular(me ? 18 : 4),
          bottomRight: Radius.circular(me ? 4 : 18),
        ),
      ),
      child: me
          ? Text(widget.text, style: const TextStyle(color: Colors.white, fontSize: 15, height: 1.35))
          : Text.rich(TextSpan(children: _spans(widget.text)), style: const TextStyle(color: C.ink, fontSize: 15, height: 1.4)),
    );
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 4),
      child: Row(
        mainAxisAlignment: me ? MainAxisAlignment.end : MainAxisAlignment.start,
        crossAxisAlignment: CrossAxisAlignment.end,
        children: [
          if (!me) ...[const _Bot(size: 30, dot: false), const SizedBox(width: 8)],
          Flexible(child: bubble),
        ],
      ),
    );
  }
}
