import 'dart:math' as math;

import 'package:material_ui/material_ui.dart';
import 'package:provider/provider.dart';

import '../state.dart';

/// Opening animation, the same as on the website (static/js/intro.js + css/intro.css):
/// the logo tooth is drawn as a glowing line, scanned, product cards appear around it,
/// then the app fades in. Shown once per app launch (the app's "visit"), can be skipped,
/// and is left out when the phone asks for reduced motion.
class OpeningIntro extends StatefulWidget {
  const OpeningIntro({super.key, required this.child});
  final Widget child;

  /// Off in widget tests; the app turns it on in main().
  static bool enabled = false;
  static bool _shown = false;

  @override
  State<OpeningIntro> createState() => _OpeningIntroState();
}

/// Texts follow the app language, as on the site.
const _text = {
  'ru': (cards: [('КАТАЛОГ', 'Материалы'), ('ВЫБОР', 'Инструменты'), ('ДЛЯ КЛИНИК', 'Оборудование'), ('ДОСТАВКА', 'Бесплатно')],
    tagline: 'ВСЁ ДЛЯ СТОМАТОЛОГИИ', cities: 'ЕРЕВАН · ТБИЛИСИ', skip: 'Пропустить'),
  'en': (cards: [('CATALOG', 'Materials'), ('CHOICE', 'Instruments'), ('FOR CLINICS', 'Equipment'), ('DELIVERY', 'Free')],
    tagline: 'EVERYTHING FOR DENTISTRY', cities: 'YEREVAN · TBILISI', skip: 'Skip'),
  'hy': (cards: [('ԿԱՏԱԼՈԳ', 'Նյութեր'), ('ԸՆՏՐՈՒԹՅՈՒՆ', 'Գործիքներ'), ('ԿԼԻՆԻԿԱՆԵՐԻ', 'Սարքավորումներ'), ('ԱՌԱՔՈՒՄ', 'Անվճար')],
    tagline: 'ԱՄԵՆ ԻՆՉ ՍՏՈՄԱՏՈԼՈԳԻԱՅԻ ՀԱՄԱՐ', cities: 'ԵՐԵՎԱՆ · ԹԲԻԼԻՍԻ', skip: 'Բաց թողնել'),
  'ka': (cards: [('კატალოგი', 'მასალები'), ('არჩევანი', 'ინსტრუმენტები'), ('კლინიკებისთვის', 'აღჭურვილობა'), ('მიწოდება', 'უფასო')],
    tagline: 'ყველაფერი სტომატოლოგიისთვის', cities: 'ერევანი · თბილისი', skip: 'გამოტოვება'),
};

const _lime = Color(0xFF9FE3C9);
const _total = 5.0; // seconds: 4.4 s of animation + 0.6 s fade-out, as on the site

class _OpeningIntroState extends State<OpeningIntro> with TickerProviderStateMixin {
  late final AnimationController _c = AnimationController(vsync: this, duration: const Duration(milliseconds: 5000));
  late final AnimationController _spin = AnimationController(vsync: this, duration: const Duration(seconds: 8));
  late final AnimationController _leave = AnimationController(vsync: this, duration: const Duration(milliseconds: 400));
  bool _visible = false;

  @override
  void initState() {
    super.initState();
    if (OpeningIntro.enabled && !OpeningIntro._shown) {
      OpeningIntro._shown = true;
      _visible = true;
      _c.forward().whenComplete(_finish);
      _spin.repeat();
    }
  }

  @override
  void didChangeDependencies() {
    super.didChangeDependencies();
    if (_visible && MediaQuery.disableAnimationsOf(context)) _finish();
  }

  void _finish() {
    if (!mounted || !_visible) return;
    _c.stop();
    _spin.stop();
    setState(() => _visible = false);
  }

  void _skip() {
    if (_leave.isAnimating) return;
    _leave.forward().whenComplete(_finish);
  }

  @override
  void dispose() {
    _c.dispose();
    _spin.dispose();
    _leave.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    if (!_visible) return widget.child;
    final tx = _text[context.watch<AppState>().lang] ?? _text['ru']!;
    return Stack(
      children: [
        widget.child,
        Positioned.fill(
          child: AnimatedBuilder(
            animation: Listenable.merge([_c, _leave]),
            builder: (context, _) {
              final s = _c.value * _total;
              // Fade-out at the end (4.4–5.0 s) or after "Skip" (0.4 s): opacity to 0, scale up to 1.08.
              final out = math.max(_seg(s, 4.4, 0.6, Curves.ease), Curves.ease.transform(_leave.value));
              return Opacity(
                opacity: 1 - out,
                child: Transform.scale(scale: 1 + 0.08 * out, child: _scene(context, s, tx)),
              );
            },
          ),
        ),
      ],
    );
  }

  Widget _scene(BuildContext context, double s, ({List<(String, String)> cards, String tagline, String cities, String skip}) tx) {
    final size = MediaQuery.sizeOf(context);
    final scale = math.min(math.min(size.width / 360, size.height / 640), 1.6);
    final pad = MediaQuery.paddingOf(context);
    return Material(
      color: Colors.transparent,
      child: GestureDetector(
        behavior: HitTestBehavior.opaque, // the app underneath can't be tapped while the intro plays
        onTap: () {},
        child: Container(
          decoration: const BoxDecoration(
            gradient: RadialGradient(
              center: Alignment(0, -0.16),
              radius: 1.1,
              colors: [Color(0xFF164A3F), Color(0xFF0F2420), Color(0xFF08130F)],
              stops: [0, 0.55, 1],
            ),
          ),
          child: Stack(
            children: [
              Positioned.fill(child: Opacity(opacity: _seg(s, 0, 1), child: const CustomPaint(painter: _GridPainter()))),
              Center(
                child: Transform.scale(
                  scale: scale,
                  child: SizedBox(width: 360, height: 640, child: _stage(s, tx)),
                ),
              ),
              Positioned(
                right: 20,
                bottom: 20 + pad.bottom,
                child: Opacity(
                  opacity: _seg(s, 0.5, 0.4),
                  child: OutlinedButton(
                    onPressed: _skip,
                    style: OutlinedButton.styleFrom(
                      foregroundColor: _lime,
                      side: BorderSide(color: _lime.withValues(alpha: 0.4)),
                      shape: const StadiumBorder(),
                      minimumSize: const Size(0, 34),
                      padding: const EdgeInsets.symmetric(horizontal: 14),
                      textStyle: const TextStyle(fontWeight: FontWeight.w600, fontSize: 12),
                    ),
                    child: Text(tx.skip),
                  ),
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }

  /// The 360×640 stage, laid out exactly like the site's.
  Widget _stage(double s, ({List<(String, String)> cards, String tagline, String cities, String skip}) tx) {
    const small = TextStyle(fontSize: 9, letterSpacing: 2, color: _lime);
    final brandT = _seg(s, 3.0, 0.6, Curves.ease);
    return Stack(
      clipBehavior: Clip.none,
      children: [
        Positioned(
          top: 22,
          left: 20,
          right: 20,
          child: Opacity(
            opacity: _seg(s, 0.2, 0.6),
            child: Row(
              children: [
                const Expanded(child: Text('STOMMARKET24 · ONLINE', style: small, maxLines: 1, overflow: TextOverflow.ellipsis)),
                const SizedBox(width: 8),
                Container(
                  padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 3),
                  decoration: BoxDecoration(border: Border.all(color: _lime.withValues(alpha: 0.4)), borderRadius: BorderRadius.circular(10)),
                  child: Text(tx.cities, style: small),
                ),
              ],
            ),
          ),
        ),
        Positioned.fill(child: CustomPaint(painter: _StagePainter(s, _spin.value))),
        for (var i = 0; i < 4; i++) _card(s, i, tx.cards[i]),
        Positioned(
          left: 16,
          right: 16,
          bottom: 84,
          child: Opacity(
            opacity: brandT,
            child: Transform.translate(
              offset: Offset(0, 16 * (1 - brandT)),
              child: Column(
                children: [
                  const Text('stommarket24', style: TextStyle(fontSize: 24, fontWeight: FontWeight.w800, color: Colors.white, letterSpacing: 0.5)),
                  const SizedBox(height: 6),
                  Text(tx.tagline, textAlign: TextAlign.center, style: const TextStyle(fontSize: 11, color: _lime, letterSpacing: 3, height: 1.4)),
                ],
              ),
            ),
          ),
        ),
        Positioned(
          left: 60,
          right: 60,
          bottom: 52,
          height: 2,
          child: Container(
            color: _lime.withValues(alpha: 0.2),
            alignment: Alignment.centerLeft,
            child: FractionallySizedBox(widthFactor: _seg(s, 0, 4.2), heightFactor: 1, child: const ColoredBox(color: _lime)),
          ),
        ),
      ],
    );
  }

  static const _cardTop = [96.0, 96.0, 386.0, 386.0];
  static const _cardDelay = [1.6, 1.85, 2.1, 2.35];
  static const _bars = [0.86, 0.72, 0.64, 1.0];

  Widget _card(double s, int i, (String, String) text) {
    final left = i.isEven;
    final t = _seg(s, _cardDelay[i], 0.5, Curves.ease);
    final bar = _seg(s, _cardDelay[i], 0.8, Curves.ease);
    return Positioned(
      top: _cardTop[i],
      left: left ? 14 : null,
      right: left ? null : 14,
      width: 140,
      child: Opacity(
        opacity: t,
        child: Transform.translate(
          offset: Offset((left ? -20 : 20) * (1 - t), 0),
          child: Container(
            padding: const EdgeInsets.symmetric(horizontal: 9, vertical: 8),
            decoration: BoxDecoration(
              color: const Color(0xB30F2420),
              border: Border.all(color: _lime.withValues(alpha: 0.33)),
              borderRadius: BorderRadius.circular(10),
            ),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(text.$1, maxLines: 1, overflow: TextOverflow.ellipsis, style: const TextStyle(fontSize: 8.5, letterSpacing: 1, color: _lime)),
                const SizedBox(height: 4),
                Text(text.$2, maxLines: 1, overflow: TextOverflow.ellipsis,
                    style: const TextStyle(fontSize: 10.5, fontWeight: FontWeight.w700, color: Colors.white)),
                const SizedBox(height: 4),
                Container(
                  height: 3,
                  decoration: BoxDecoration(color: _lime.withValues(alpha: 0.2), borderRadius: BorderRadius.circular(2)),
                  alignment: Alignment.centerLeft,
                  child: FractionallySizedBox(
                    widthFactor: _bars[i] * bar,
                    heightFactor: 1,
                    child: DecoratedBox(decoration: BoxDecoration(color: _lime, borderRadius: BorderRadius.circular(2))),
                  ),
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }
}

/// Progress 0..1 of a step that starts at [start] seconds and lasts [dur] seconds.
double _seg(double s, double start, double dur, [Curve curve = Curves.linear]) =>
    curve.transform(((s - start) / dur).clamp(0.0, 1.0));

class _GridPainter extends CustomPainter {
  const _GridPainter();
  @override
  void paint(Canvas canvas, Size size) {
    final p = Paint()
      ..color = _lime.withValues(alpha: 0.1)
      ..strokeWidth = 1;
    for (double x = 0; x < size.width; x += 24) {
      canvas.drawLine(Offset(x, 0), Offset(x, size.height), p);
    }
    for (double y = 0; y < size.height; y += 24) {
      canvas.drawLine(Offset(0, y), Offset(size.width, y), p);
    }
  }

  @override
  bool shouldRepaint(_GridPainter old) => false;
}

/// Tooth outline + heart drawn as a line, dashed spinning ring, scan line, connector lines and dots.
class _StagePainter extends CustomPainter {
  _StagePainter(this.s, this.spin);
  final double s;
  final double spin;

  static final _tooth = parseSvgPath(
      'M64 33.5C62 29 57.5 27.2 52.5 28.8C49.6 29.7 47.6 30.6 45.6 30.2C42.4 29.6 39.7 27.6 35.8 28.2C29.8 29.2 26.6 35 27.4 42.4C28.2 49.4 31.8 53.6 32.9 60.6C34 67.8 35.2 75 37.9 77.4C40.6 79.8 41.6 71.6 42.6 66.4C43.4 62 45.3 58.2 48 58.2C50.7 58.2 52.4 61.6 53.3 66C54.4 71.2 55.6 79.4 58.6 77.2C61.6 75 62.6 67.4 63.6 60.4C64.3 55.6 65.6 52.4 66.4 49.2');
  static final _heart = parseSvgPath('M71.2 51.6C67.6 48.4 62.6 45.2 63 40.6C63.3 37.2 67.6 35.6 71.2 39.4C74.8 35.6 79.1 37.2 79.4 40.6C79.8 45.2 74.8 48.4 71.2 51.6Z');
  // Connector lines: (x1, y1, x2, y2, line delay, dot delay), stage coordinates.
  static const _lines = [
    (140.0, 140.0, 150.0, 200.0, 1.8, 2.2),
    (220.0, 140.0, 212.0, 205.0, 2.05, 2.45),
    (140.0, 386.0, 160.0, 300.0, 2.3, 2.7),
    (220.0, 386.0, 200.0, 300.0, 2.55, 2.95),
  ];

  @override
  void paint(Canvas canvas, Size size) {
    final line = Paint()
      ..color = _lime
      ..style = PaintingStyle.stroke
      ..strokeWidth = 1;
    for (final (x1, y1, x2, y2, d, dd) in _lines) {
      final t = _seg(s, d, 0.5, Curves.ease);
      if (t > 0) canvas.drawLine(Offset(x1, y1), Offset(x1 + (x2 - x1) * t, y1 + (y2 - y1) * t), line);
      final dot = _seg(s, dd, 0.2);
      if (dot > 0) canvas.drawCircle(Offset(x2, y2), 2.5, Paint()..color = _lime.withValues(alpha: dot));
    }

    // Tooth: viewBox 100×100 at (105, 170), 150 wide.
    canvas.save();
    canvas.translate(105, 170);
    canvas.scale(1.5);
    final ring = _seg(s, 1.2, 0.5, Curves.ease);
    if (ring > 0) {
      canvas.save();
      canvas.translate(50, 50);
      canvas.rotate(spin * 2 * math.pi);
      final p = Paint()
        ..color = _lime.withValues(alpha: 0.33 * ring)
        ..style = PaintingStyle.stroke
        ..strokeWidth = 1;
      const n = 37; // ~4-unit dashes with 4-unit gaps around r = 47
      for (var i = 0; i < n; i++) {
        final a = i * 2 * math.pi / n;
        canvas.drawArc(const Rect.fromLTWH(-47, -47, 94, 94), a, math.pi / n, false, p);
      }
      canvas.restore();
    }
    _draw(canvas, _tooth, _seg(s, 0.3, 1.3, Curves.ease));
    _draw(canvas, _heart, _seg(s, 1.0, 0.6, Curves.ease));
    canvas.restore();

    // Scan line sweeps down over the tooth (1.1–2.3 s).
    final st = (s - 1.1) / 1.2;
    if (st > 0 && st < 1) {
      final y = 175 + (320 - 175) * Curves.easeInOut.transform(st);
      final a = st < 0.15 ? st / 0.15 : (st > 0.85 ? (1 - st) / 0.15 : 1.0);
      final rect = Rect.fromLTWH(90, y, 180, 2);
      final shader = LinearGradient(colors: [_lime.withValues(alpha: 0), _lime.withValues(alpha: a), _lime.withValues(alpha: 0)]).createShader(rect);
      canvas.drawRect(rect.inflate(4), Paint()
        ..shader = shader
        ..maskFilter = const MaskFilter.blur(BlurStyle.normal, 6));
      canvas.drawRect(rect, Paint()..shader = shader);
    }
  }

  /// Draws the first [t] of the path, with a soft glow like the site's drop-shadow.
  void _draw(Canvas canvas, Path path, double t) {
    if (t <= 0) return;
    final part = Path();
    for (final m in path.computeMetrics()) {
      part.addPath(m.extractPath(0, m.length * t), Offset.zero);
    }
    final p = Paint()
      ..color = _lime
      ..style = PaintingStyle.stroke
      ..strokeWidth = 1.6
      ..strokeCap = StrokeCap.round
      ..strokeJoin = StrokeJoin.round;
    canvas.drawPath(part, Paint()
      ..color = _lime.withValues(alpha: 0.6)
      ..style = PaintingStyle.stroke
      ..strokeWidth = 2.4
      ..maskFilter = const MaskFilter.blur(BlurStyle.normal, 3));
    canvas.drawPath(part, p);
  }

  @override
  bool shouldRepaint(_StagePainter old) => old.s != s || old.spin != spin;
}

/// Minimal SVG path parser for the absolute M / L / C / Z commands the logo uses.
Path parseSvgPath(String d) {
  final path = Path();
  final tokens = RegExp(r'[MLCZmlcz]|-?\d*\.?\d+').allMatches(d).map((m) => m.group(0)!).toList();
  var i = 0;
  var cmd = 'M';
  double n() => double.parse(tokens[i++]);
  while (i < tokens.length) {
    if (RegExp(r'^[A-Za-z]$').hasMatch(tokens[i])) cmd = tokens[i++].toUpperCase();
    switch (cmd) {
      case 'M':
        path.moveTo(n(), n());
        cmd = 'L'; // extra pairs after M are line-tos
      case 'L':
        path.lineTo(n(), n());
      case 'C':
        path.cubicTo(n(), n(), n(), n(), n(), n());
      case 'Z':
        path.close();
    }
  }
  return path;
}
