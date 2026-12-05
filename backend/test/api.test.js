import { test } from 'node:test';
import assert from 'node:assert/strict';
import os from 'node:os';
import path from 'node:path';

process.env.DB_FILE = path.join(os.tmpdir(), `sm24-test-${Date.now()}.db`);
const { createApp } = await import('../src/app.js');
const { db } = await import('../src/db.js');

db.prepare("INSERT INTO products (slug, name_ru, price) VALUES ('a', 'Товар A', 1000), ('b', 'Товар B', NULL)").run();
const server = createApp().listen(0);
const base = `http://localhost:${server.address().port}/api`;
const post = (url, body) => fetch(base + url, { method: 'POST', headers: { 'content-type': 'application/json' }, body: JSON.stringify(body) });

test('lists products', async () => {
  const r = await (await fetch(`${base}/products`)).json();
  assert.equal(r.length, 2);
});

test('creates a cash order with server-side prices', async () => {
  const res = await post('/orders', { name: 'Тест', phone: '+374 99 000000', country: 'AM', city: 'Ереван', address: 'ул. 1', items: [{ id: 1, qty: 3, price: 1 }, { id: 2, qty: 1 }] });
  assert.equal(res.status, 201);
  const o = await res.json();
  assert.equal(o.total, 3000);
  assert.equal(o.hasPriceRequests, true);
  const look = await fetch(`${base}/orders/${o.number}?phone=37499000000`);
  assert.equal(look.status, 200);
});

test('rejects invalid order and unknown payment method', async () => {
  assert.equal((await post('/orders', { items: [] })).status, 400);
  const r = await post('/orders', { name: 'x', phone: '+37499000000', country: 'AM', city: 'c', address: 'a', paymentMethod: 'card', items: [{ id: 1, qty: 1 }] });
  assert.equal((await r.json()).fields.paymentMethod, 'unsupported');
});

test('admin routes require a token', async () => {
  assert.equal((await fetch(`${base}/admin/orders`)).status, 401);
});

test.after(() => server.close());
