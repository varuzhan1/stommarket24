import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

export const ROOT = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');

// Minimal .env loader (no extra dependency)
const envFile = path.join(ROOT, '.env');
if (fs.existsSync(envFile)) {
  for (const line of fs.readFileSync(envFile, 'utf8').split(/\r?\n/)) {
    const m = line.match(/^\s*([A-Z0-9_]+)\s*=\s*(.*)\s*$/);
    if (m && process.env[m[1]] === undefined) process.env[m[1]] = m[2];
  }
}

export const config = {
  port: Number(process.env.PORT || 4000),
  jwtSecret: process.env.JWT_SECRET || 'dev-secret-change-me',
  adminEmail: process.env.ADMIN_EMAIL || 'admin@stommarket24.local',
  adminPassword: process.env.ADMIN_PASSWORD || 'admin12345',
  dbFile: process.env.DB_FILE || path.join(ROOT, 'data', 'stommarket24.db'),
  uploadsDir: path.join(ROOT, 'uploads'),
  frontendDist: path.resolve(ROOT, '..', 'frontend', 'dist'),
  currency: 'AMD',
  // Payment methods enabled on checkout. Add 'card' etc. once an online provider is plugged in.
  paymentMethods: (process.env.PAYMENT_METHODS || 'cash').split(',').map((s) => s.trim()),
};
