import express from 'express';
import cors from 'cors';
import fs from 'node:fs';
import path from 'node:path';
import { config } from './config.js';
import publicRoutes from './routes/public.js';
import orderRoutes from './routes/orders.js';
import adminRoutes from './routes/admin.js';

export function createApp() {
  const app = express();
  app.disable('x-powered-by');
  app.use(cors());
  app.use(express.json({ limit: '1mb' }));

  app.get('/api/health', (req, res) => res.json({ ok: true }));
  app.use('/api', publicRoutes);
  app.use('/api/orders', orderRoutes);
  app.use('/api', adminRoutes);
  app.use('/api', (req, res) => res.status(404).json({ error: 'not_found' }));

  app.use('/uploads', express.static(config.uploadsDir, { maxAge: '7d' }));

  // Serve the built frontend (npm start). In dev, Vite serves it on :5173.
  if (fs.existsSync(config.frontendDist)) {
    app.use(express.static(config.frontendDist));
    app.get('*', (req, res) => res.sendFile(path.join(config.frontendDist, 'index.html')));
  }

  // eslint-disable-next-line no-unused-vars
  app.use((err, req, res, next) => {
    console.error(err);
    res.status(err.status || 500).json({ error: err.status ? err.message : 'server_error' });
  });
  return app;
}
