import { Router } from 'express';
import { db, tx } from '../db.js';
import { getProvider } from '../payments/index.js';
import { clean } from '../util.js';
import { config } from '../config.js';

const r = Router();
const COUNTRIES = ['AM', 'GE'];

function newOrderNumber() {
  const d = new Date();
  const ymd = `${d.getFullYear() % 100}${String(d.getMonth() + 1).padStart(2, '0')}${String(d.getDate()).padStart(2, '0')}`;
  return `SM${ymd}-${Math.random().toString(36).slice(2, 6).toUpperCase()}`;
}

r.post('/', async (req, res, next) => {
  try {
    const b = req.body || {};
    const errors = {};
    const customer_name = clean(b.name, 120);
    const phone = clean(b.phone, 40);
    const country = COUNTRIES.includes(b.country) ? b.country : null;
    const city = clean(b.city, 80);
    const address = clean(b.address, 300);
    if (!customer_name) errors.name = 'required';
    if (!phone || !/^[+\d][\d\s()-]{5,}$/.test(phone)) errors.phone = 'invalid';
    if (!country) errors.country = 'required';
    if (!city) errors.city = 'required';
    if (!address) errors.address = 'required';
    const provider = getProvider(b.paymentMethod || 'cash');
    if (!provider) errors.paymentMethod = 'unsupported';
    const items = Array.isArray(b.items) ? b.items.slice(0, 100) : [];
    if (!items.length) errors.items = 'empty';
    if (Object.keys(errors).length) return res.status(400).json({ error: 'validation', fields: errors });

    // Prices always come from the database, never from the client.
    const getP = db.prepare('SELECT id, name_ru, price, stock, is_active FROM products WHERE id = ?');
    const lines = [];
    for (const it of items) {
      const p = getP.get(Number(it.id));
      const qty = Math.max(1, Math.min(999, Math.round(Number(it.qty) || 1)));
      if (!p || !p.is_active || p.stock === 'out') {
        return res.status(400).json({ error: 'unavailable', productId: it.id });
      }
      lines.push({ product_id: p.id, name: p.name_ru, price: p.price, qty });
    }
    const total = lines.reduce((s, l) => s + (l.price || 0) * l.qty, 0);
    const hasPriceRequests = lines.some((l) => l.price == null) ? 1 : 0;

    const order = tx(() => {
      const number = newOrderNumber();
      const info = db.prepare(`INSERT INTO orders
        (number, customer_name, phone, email, clinic, country, city, address, comment, payment_method, total, has_price_requests, currency, lang)
        VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)`).run(
        number, customer_name, phone, clean(b.email, 120), clean(b.clinic, 120), country, city, address,
        clean(b.comment, 1000), provider.id, total, hasPriceRequests, config.currency, ['ru', 'hy', 'en'].includes(b.lang) ? b.lang : 'ru',
      );
      const ins = db.prepare('INSERT INTO order_items (order_id, product_id, name, price, qty) VALUES (?,?,?,?,?)');
      for (const l of lines) ins.run(info.lastInsertRowid, l.product_id, l.name, l.price, l.qty);
      return { id: Number(info.lastInsertRowid), number, total };
    });

    const payment = await provider.createPayment(order);
    if (payment.ref || payment.status !== 'pending') {
      db.prepare('UPDATE orders SET payment_status = ?, payment_ref = ? WHERE id = ?').run(payment.status, payment.ref || null, order.id);
    }
    res.status(201).json({ number: order.number, total, currency: config.currency, hasPriceRequests: !!hasPriceRequests, payment });
  } catch (e) {
    next(e);
  }
});

// Customer order status lookup (number + phone as a simple check)
r.get('/:number', (req, res) => {
  const o = db.prepare('SELECT * FROM orders WHERE number = ?').get(req.params.number);
  const phone = String(req.query.phone || '').replace(/\D/g, '');
  if (!o || !phone || o.phone.replace(/\D/g, '') !== phone) return res.status(404).json({ error: 'not_found' });
  const items = db.prepare('SELECT name, price, qty FROM order_items WHERE order_id = ?').all(o.id);
  res.json({
    number: o.number, status: o.status, payment_method: o.payment_method, payment_status: o.payment_status,
    total: o.total, currency: o.currency, created_at: o.created_at, items,
  });
});

export default r;
