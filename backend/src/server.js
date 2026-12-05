import { createApp } from './app.js';
import { config } from './config.js';
import { ensureAdmin } from './seed-admin.js';

ensureAdmin();
createApp().listen(config.port, () => {
  console.log(`Stommarket24 API: http://localhost:${config.port}`);
});
