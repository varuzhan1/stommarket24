import bcrypt from 'bcryptjs';
import { db } from './db.js';
import { config } from './config.js';

export function ensureAdmin() {
  const n = db.prepare('SELECT COUNT(*) n FROM admins').get().n;
  if (!n) {
    db.prepare('INSERT INTO admins (email, password_hash) VALUES (?, ?)').run(
      config.adminEmail.toLowerCase(),
      bcrypt.hashSync(config.adminPassword, 10),
    );
    console.log(`Admin created: ${config.adminEmail} (password from .env / ADMIN_PASSWORD)`);
  }
}
