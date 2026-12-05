// Downloads product photos from the public @stommarket24_ Instagram posts
// into backend/seed/images/<slug>.jpg, then re-runs the seed so products pick them up.
// Usage: npm run photos
import fs from 'node:fs';
import path from 'node:path';
import { execSync } from 'node:child_process';
import { fileURLToPath } from 'node:url';

const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const { products } = await import(new URL('../backend/seed/catalog.js', import.meta.url));
const outDir = path.join(root, 'backend', 'seed', 'images');
fs.mkdirSync(outDir, { recursive: true });

const UA = 'facebookexternalhit/1.1 (+http://www.facebook.com/externalhit_uatext.php)';
const decode = (s) => s.replace(/&amp;/g, '&');

let ok = 0;
for (const p of products.filter((x) => x.igCode)) {
  const target = path.join(outDir, `${p.slug}.jpg`);
  if (fs.existsSync(target)) { ok++; continue; }
  try {
    const html = await (await fetch(`https://www.instagram.com/p/${p.igCode}/`, { headers: { 'User-Agent': UA } })).text();
    const m = html.match(/<meta[^>]+property="og:image"[^>]+content="([^"]+)"/) || html.match(/content="([^"]+)"[^>]+property="og:image"/);
    if (!m) throw new Error('og:image not found');
    const img = await fetch(decode(m[1]));
    if (!img.ok) throw new Error(`HTTP ${img.status}`);
    fs.writeFileSync(target, Buffer.from(await img.arrayBuffer()));
    console.log(`✓ ${p.slug}`);
    ok++;
  } catch (e) {
    console.log(`✗ ${p.slug}: ${e.message}`);
  }
}
console.log(`Photos: ${ok}/${products.length}`);
execSync('npm run seed', { cwd: root, stdio: 'inherit' });
