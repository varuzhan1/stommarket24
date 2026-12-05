// Fills the database with the starter catalog. Safe to run again: existing rows are kept.
import fs from 'node:fs';
import path from 'node:path';
import { db, tx } from './db.js';
import { config, ROOT } from './config.js';
import { ensureAdmin } from './seed-admin.js';
import { categories, brands, products } from '../seed/catalog.js';

const IMG_DIR = path.join(ROOT, 'seed', 'images');
fs.mkdirSync(config.uploadsDir, { recursive: true });

function seedImage(slug) {
  if (!fs.existsSync(IMG_DIR)) return null;
  const f = fs.readdirSync(IMG_DIR).find((n) => path.parse(n).name === slug);
  if (!f) return null;
  fs.copyFileSync(path.join(IMG_DIR, f), path.join(config.uploadsDir, f));
  return `/uploads/${f}`;
}

tx(() => {
  const insC = db.prepare('INSERT OR IGNORE INTO categories (slug, name_ru, name_hy, name_en, icon, sort) VALUES (?,?,?,?,?,?)');
  for (const c of categories) insC.run(c.slug, c.name_ru, c.name_hy, c.name_en, c.icon, c.sort);
  const insB = db.prepare('INSERT OR IGNORE INTO brands (slug, name, country) VALUES (?,?,?)');
  for (const b of brands) insB.run(b.slug, b.name, b.country);

  const catId = (s) => db.prepare('SELECT id FROM categories WHERE slug = ?').get(s)?.id ?? null;
  const brandId = (s) => db.prepare('SELECT id FROM brands WHERE slug = ?').get(s)?.id ?? null;
  const exists = db.prepare('SELECT id, image FROM products WHERE slug = ?');
  const setImg = db.prepare('UPDATE products SET image = ? WHERE id = ?');
  const insP = db.prepare(`INSERT INTO products
    (slug, category_id, brand_id, name_ru, name_hy, name_en, short_ru, short_hy, short_en, desc_ru, desc_hy, desc_en, specs, image, instagram_url, is_featured, is_new)
    VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)`);
  let added = 0;
  for (const p of products) {
    const img = seedImage(p.slug);
    const row = exists.get(p.slug);
    if (row) {
      if (!row.image && img) setImg.run(img, row.id);
      continue;
    }
    insP.run(
      p.slug, catId(p.category), brandId(p.brand), p.name_ru, p.name_hy ?? null, p.name_en ?? null,
      p.short_ru ?? null, p.short_hy ?? null, p.short_en ?? null, p.desc_ru ?? null, p.desc_hy ?? null, p.desc_en ?? null,
      JSON.stringify(p.specs || []), img, p.instagram ?? null, p.featured ? 1 : 0, p.new ? 1 : 0,
    );
    added++;
  }
  console.log(`Seed: ${categories.length} categories, ${brands.length} brands, ${added} new products.`);
});
ensureAdmin();
