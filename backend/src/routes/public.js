import { Router } from 'express';
import { db } from '../db.js';
import { enabledMethods } from '../payments/index.js';

const r = Router();

const PRODUCT_SELECT = `
  SELECT p.*, c.slug AS category_slug, c.name_ru AS category_ru, c.name_hy AS category_hy, c.name_en AS category_en,
         b.slug AS brand_slug, b.name AS brand_name
  FROM products p
  LEFT JOIN categories c ON c.id = p.category_id
  LEFT JOIN brands b ON b.id = p.brand_id`;

export function serializeProduct(p) {
  if (!p) return null;
  return {
    ...p,
    specs: safeJson(p.specs, []),
    is_featured: !!p.is_featured,
    is_new: !!p.is_new,
    is_active: !!p.is_active,
  };
}
function safeJson(s, d) {
  try { return JSON.parse(s); } catch { return d; }
}

r.get('/meta', (req, res) => {
  const categories = db.prepare(`
    SELECT c.*, COUNT(p.id) AS count FROM categories c
    LEFT JOIN products p ON p.category_id = c.id AND p.is_active = 1
    GROUP BY c.id ORDER BY c.sort, c.name_ru`).all();
  const brands = db.prepare(`
    SELECT b.*, COUNT(p.id) AS count FROM brands b
    LEFT JOIN products p ON p.brand_id = b.id AND p.is_active = 1
    GROUP BY b.id HAVING count > 0 ORDER BY b.name`).all();
  res.json({
    categories,
    brands,
    paymentMethods: enabledMethods(),
    countries: [
      { code: 'AM', freeDelivery: true },
      { code: 'GE', freeDelivery: true },
    ],
    contacts: { instagram: 'https://www.instagram.com/stommarket24_/' },
  });
});

r.get('/products', (req, res) => {
  const { q, category, brand, sort = 'popular', featured, ids } = req.query;
  const where = ['p.is_active = 1'];
  const args = [];
  if (q) {
    where.push(`(p.name_ru LIKE ? OR p.name_en LIKE ? OR p.name_hy LIKE ? OR b.name LIKE ? OR p.short_ru LIKE ? OR p.sku LIKE ?)`);
    const like = `%${String(q).slice(0, 100)}%`;
    args.push(like, like, like, like, like, like);
  }
  if (category) { where.push('c.slug = ?'); args.push(String(category)); }
  if (brand) {
    const list = String(brand).split(',').slice(0, 20);
    where.push(`b.slug IN (${list.map(() => '?').join(',')})`);
    args.push(...list);
  }
  if (featured) where.push('p.is_featured = 1');
  if (ids) {
    const list = String(ids).split(',').map(Number).filter(Number.isInteger).slice(0, 100);
    where.push(`p.id IN (${list.map(() => '?').join(',') || 'NULL'})`);
    args.push(...list);
  }
  const order = {
    popular: 'p.is_featured DESC, p.id DESC',
    new: 'p.created_at DESC, p.id DESC',
    price_asc: 'p.price IS NULL, p.price ASC',
    price_desc: 'p.price IS NULL, p.price DESC',
    name: 'p.name_ru COLLATE NOCASE',
  }[sort] || 'p.id DESC';
  const rows = db.prepare(`${PRODUCT_SELECT} WHERE ${where.join(' AND ')} ORDER BY ${order}`).all(...args);
  res.json(rows.map(serializeProduct));
});

r.get('/products/:slug', (req, res) => {
  const p = db.prepare(`${PRODUCT_SELECT} WHERE p.slug = ? AND p.is_active = 1`).get(req.params.slug);
  if (!p) return res.status(404).json({ error: 'not_found' });
  const related = db
    .prepare(`${PRODUCT_SELECT} WHERE p.is_active = 1 AND p.id != ? AND (p.category_id = ? OR p.brand_id = ?) ORDER BY p.is_featured DESC LIMIT 4`)
    .all(p.id, p.category_id, p.brand_id);
  res.json({ product: serializeProduct(p), related: related.map(serializeProduct) });
});

r.post('/messages', (req, res) => {
  const { name, phone, text } = req.body || {};
  if (!name || !phone) return res.status(400).json({ error: 'name_phone_required' });
  db.prepare('INSERT INTO messages (name, phone, text) VALUES (?,?,?)').run(
    String(name).slice(0, 120), String(phone).slice(0, 40), text ? String(text).slice(0, 2000) : null,
  );
  res.status(201).json({ ok: true });
});

export default r;
