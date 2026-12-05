import { Router } from 'express';
import fs from 'node:fs';
import path from 'node:path';
import bcrypt from 'bcryptjs';
import jwt from 'jsonwebtoken';
import multer from 'multer';
import { db } from '../db.js';
import { config } from '../config.js';
import { requireAdmin } from '../middleware/auth.js';
import { clean, intOrNull, slugify } from '../util.js';
import { serializeProduct } from './public.js';

const r = Router();

r.post('/auth/login', (req, res) => {
  const { email, password } = req.body || {};
  const a = db.prepare('SELECT * FROM admins WHERE email = ?').get(String(email || '').toLowerCase());
  if (!a || !bcrypt.compareSync(String(password || ''), a.password_hash)) {
    return res.status(401).json({ error: 'invalid_credentials' });
  }
  const token = jwt.sign({ id: a.id, email: a.email }, config.jwtSecret, { expiresIn: '7d' });
  res.json({ token, email: a.email });
});

r.use('/admin', requireAdmin);

r.get('/admin/stats', (req, res) => {
  const q = (sql) => db.prepare(sql).get();
  res.json({
    products: q('SELECT COUNT(*) n FROM products').n,
    noPrice: q('SELECT COUNT(*) n FROM products WHERE price IS NULL').n,
    noImage: q('SELECT COUNT(*) n FROM products WHERE image IS NULL').n,
    ordersNew: q("SELECT COUNT(*) n FROM orders WHERE status = 'new'").n,
    ordersTotal: q('SELECT COUNT(*) n FROM orders').n,
    revenue: q("SELECT COALESCE(SUM(total),0) n FROM orders WHERE status = 'delivered'").n,
    messages: q('SELECT COUNT(*) n FROM messages').n,
  });
});

/* ---------- Products ---------- */
const PRODUCT_FIELDS = ['sku', 'name_ru', 'name_hy', 'name_en', 'short_ru', 'short_hy', 'short_en', 'desc_ru', 'desc_hy', 'desc_en', 'instagram_url', 'image'];

function productPayload(b) {
  const out = {};
  for (const f of PRODUCT_FIELDS) if (f in b) out[f] = clean(b[f], f.startsWith('desc') ? 8000 : 500);
  if ('price' in b) out.price = intOrNull(b.price);
  if ('old_price' in b) out.old_price = intOrNull(b.old_price);
  if ('category_id' in b) out.category_id = intOrNull(b.category_id);
  if ('brand_id' in b) out.brand_id = intOrNull(b.brand_id);
  if ('stock' in b) out.stock = ['in_stock', 'on_order', 'out'].includes(b.stock) ? b.stock : 'in_stock';
  for (const f of ['is_featured', 'is_new', 'is_active']) if (f in b) out[f] = b[f] ? 1 : 0;
  if ('specs' in b) out.specs = JSON.stringify(Array.isArray(b.specs) ? b.specs.slice(0, 30) : []);
  if ('slug' in b && b.slug) out.slug = slugify(b.slug);
  return out;
}

r.get('/admin/products', (req, res) => {
  const rows = db.prepare(`SELECT p.*, c.name_ru AS category_ru, b.name AS brand_name FROM products p
    LEFT JOIN categories c ON c.id = p.category_id LEFT JOIN brands b ON b.id = p.brand_id ORDER BY p.id DESC`).all();
  res.json(rows.map(serializeProduct));
});

r.get('/admin/products/:id', (req, res) => {
  const p = db.prepare('SELECT * FROM products WHERE id = ?').get(req.params.id);
  if (!p) return res.status(404).json({ error: 'not_found' });
  res.json(serializeProduct(p));
});

r.post('/admin/products', (req, res) => {
  const data = productPayload(req.body || {});
  if (!data.name_ru) return res.status(400).json({ error: 'name_ru_required' });
  data.slug = data.slug || slugify(data.name_en || data.name_ru);
  if (db.prepare('SELECT 1 FROM products WHERE slug = ?').get(data.slug)) data.slug += '-' + Date.now().toString(36);
  const keys = Object.keys(data);
  const info = db.prepare(`INSERT INTO products (${keys.join(',')}) VALUES (${keys.map(() => '?').join(',')})`).run(...keys.map((k) => data[k]));
  res.status(201).json(serializeProduct(db.prepare('SELECT * FROM products WHERE id = ?').get(info.lastInsertRowid)));
});

r.put('/admin/products/:id', (req, res) => {
  const data = productPayload(req.body || {});
  const keys = Object.keys(data);
  if (!keys.length) return res.status(400).json({ error: 'empty' });
  const info = db.prepare(`UPDATE products SET ${keys.map((k) => `${k} = ?`).join(', ')}, updated_at = datetime('now') WHERE id = ?`)
    .run(...keys.map((k) => data[k]), req.params.id);
  if (!info.changes) return res.status(404).json({ error: 'not_found' });
  res.json(serializeProduct(db.prepare('SELECT * FROM products WHERE id = ?').get(req.params.id)));
});

r.delete('/admin/products/:id', (req, res) => {
  db.prepare('DELETE FROM products WHERE id = ?').run(req.params.id);
  res.json({ ok: true });
});

/* ---------- Image upload ---------- */
fs.mkdirSync(config.uploadsDir, { recursive: true });
const upload = multer({
  storage: multer.diskStorage({
    destination: config.uploadsDir,
    filename: (req, file, cb) => cb(null, `${Date.now().toString(36)}-${slugify(path.parse(file.originalname).name)}${path.extname(file.originalname).toLowerCase()}`),
  }),
  limits: { fileSize: 8 * 1024 * 1024 },
  fileFilter: (req, file, cb) => cb(null, /^image\/(jpeg|png|webp|gif)$/.test(file.mimetype)),
});
r.post('/admin/upload', upload.single('file'), (req, res) => {
  if (!req.file) return res.status(400).json({ error: 'image_required' });
  res.status(201).json({ url: `/uploads/${req.file.filename}` });
});

/* ---------- Categories & brands ---------- */
function simpleCrud(table, fields) {
  r.get(`/admin/${table}`, (req, res) => res.json(db.prepare(`SELECT * FROM ${table} ORDER BY id`).all()));
  r.post(`/admin/${table}`, (req, res) => {
    const b = req.body || {};
    const data = Object.fromEntries(fields.map((f) => [f, f === 'sort' ? intOrNull(b[f]) ?? 0 : clean(b[f], 200)]));
    data.slug = slugify(b.slug || data.name_en || data.name || data.name_ru || 'item');
    const keys = Object.keys(data);
    try {
      const info = db.prepare(`INSERT INTO ${table} (${keys.join(',')}) VALUES (${keys.map(() => '?').join(',')})`).run(...keys.map((k) => data[k]));
      res.status(201).json(db.prepare(`SELECT * FROM ${table} WHERE id = ?`).get(info.lastInsertRowid));
    } catch (e) {
      res.status(400).json({ error: 'duplicate_or_invalid' });
    }
  });
  r.put(`/admin/${table}/:id`, (req, res) => {
    const b = req.body || {};
    const keys = fields.filter((f) => f in b);
    if (!keys.length) return res.status(400).json({ error: 'empty' });
    db.prepare(`UPDATE ${table} SET ${keys.map((k) => `${k} = ?`).join(', ')} WHERE id = ?`)
      .run(...keys.map((k) => (k === 'sort' ? intOrNull(b[k]) ?? 0 : clean(b[k], 200))), req.params.id);
    res.json(db.prepare(`SELECT * FROM ${table} WHERE id = ?`).get(req.params.id));
  });
  r.delete(`/admin/${table}/:id`, (req, res) => {
    db.prepare(`DELETE FROM ${table} WHERE id = ?`).run(req.params.id);
    res.json({ ok: true });
  });
}
simpleCrud('categories', ['name_ru', 'name_hy', 'name_en', 'icon', 'sort']);
simpleCrud('brands', ['name', 'country']);

/* ---------- Orders ---------- */
const ORDER_STATUSES = ['new', 'confirmed', 'shipped', 'delivered', 'cancelled'];
const PAYMENT_STATUSES = ['pending', 'paid', 'refunded', 'failed'];

r.get('/admin/orders', (req, res) => {
  const { status } = req.query;
  const rows = status
    ? db.prepare('SELECT * FROM orders WHERE status = ? ORDER BY id DESC').all(String(status))
    : db.prepare('SELECT * FROM orders ORDER BY id DESC').all();
  const items = db.prepare('SELECT * FROM order_items WHERE order_id = ?');
  res.json(rows.map((o) => ({ ...o, items: items.all(o.id) })));
});

r.patch('/admin/orders/:id', (req, res) => {
  const { status, payment_status } = req.body || {};
  if (status && !ORDER_STATUSES.includes(status)) return res.status(400).json({ error: 'bad_status' });
  if (payment_status && !PAYMENT_STATUSES.includes(payment_status)) return res.status(400).json({ error: 'bad_payment_status' });
  db.prepare(`UPDATE orders SET status = COALESCE(?, status), payment_status = COALESCE(?, payment_status), updated_at = datetime('now') WHERE id = ?`)
    .run(status || null, payment_status || null, req.params.id);
  res.json(db.prepare('SELECT * FROM orders WHERE id = ?').get(req.params.id));
});

r.get('/admin/messages', (req, res) => res.json(db.prepare('SELECT * FROM messages ORDER BY id DESC').all()));

export default r;
