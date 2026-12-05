/**
 * Payment provider registry.
 *
 * Each provider implements:
 *   id: string                       — stored in orders.payment_method
 *   online: boolean                  — true if the customer is redirected to pay
 *   createPayment(order) -> Promise<{ status, redirectUrl?, ref? }>
 *   handleWebhook?(req) -> Promise<{ orderNumber, status, ref }>
 *
 * Today only cash on delivery is enabled. To add online payments later
 * (e.g. Idram, Ameriabank vPOS, ArCa, TBC/BoG for Georgia, Stripe), create
 * a file next to cash.js, register it below and add its id to PAYMENT_METHODS.
 */
import { config } from '../config.js';
import cash from './cash.js';

const providers = new Map([[cash.id, cash]]);

export function registerProvider(p) {
  providers.set(p.id, p);
}

export function enabledMethods() {
  return config.paymentMethods.filter((id) => providers.has(id)).map((id) => ({ id, online: providers.get(id).online }));
}

export function getProvider(id) {
  if (!config.paymentMethods.includes(id) || !providers.has(id)) return null;
  return providers.get(id);
}
