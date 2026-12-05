export type Lang = 'ru' | 'hy' | 'en';

export interface Category {
  id: number; slug: string; name_ru: string; name_hy: string | null; name_en: string | null;
  icon: string | null; sort: number; count?: number;
}
export interface Brand { id: number; slug: string; name: string; country: string | null; count?: number }
export interface Spec { ru?: string; hy?: string; en?: string; value: string }
export interface Product {
  id: number; slug: string; sku: string | null;
  category_id: number | null; brand_id: number | null;
  category_slug?: string; category_ru?: string; category_hy?: string; category_en?: string;
  brand_slug?: string; brand_name?: string;
  name_ru: string; name_hy: string | null; name_en: string | null;
  short_ru: string | null; short_hy: string | null; short_en: string | null;
  desc_ru: string | null; desc_hy: string | null; desc_en: string | null;
  specs: Spec[]; price: number | null; old_price: number | null;
  stock: 'in_stock' | 'on_order' | 'out'; image: string | null; instagram_url: string | null;
  is_featured: boolean; is_new: boolean; is_active: boolean;
}
export interface Meta {
  categories: Category[]; brands: Brand[];
  paymentMethods: { id: string; online: boolean }[];
  countries: { code: string; freeDelivery: boolean }[];
  contacts: { instagram: string };
}
export interface OrderItem { id?: number; product_id?: number | null; name: string; price: number | null; qty: number }
export interface Order {
  id: number; number: string; customer_name: string; phone: string; email: string | null; clinic: string | null;
  country: string; city: string; address: string; comment: string | null;
  payment_method: string; payment_status: string; status: string; total: number;
  has_price_requests: number; currency: string; created_at: string; items: OrderItem[];
}

export class ApiError extends Error {
  constructor(public status: number, public data: any) { super(data?.error || `HTTP ${status}`); }
}

export async function api<T = any>(url: string, opts: RequestInit & { json?: unknown; auth?: boolean } = {}): Promise<T> {
  const headers: Record<string, string> = { ...(opts.headers as Record<string, string>) };
  let body = opts.body;
  if (opts.json !== undefined) { headers['Content-Type'] = 'application/json'; body = JSON.stringify(opts.json); }
  if (opts.auth) {
    const t = localStorage.getItem('sm24_admin_token');
    if (t) headers.Authorization = `Bearer ${t}`;
  }
  const res = await fetch(url, { ...opts, headers, body });
  const data = await res.json().catch(() => null);
  if (res.status === 401 && opts.auth) {
    localStorage.removeItem('sm24_admin_token');
    if (!location.pathname.endsWith('/login')) location.href = '/admin/login';
  }
  if (!res.ok) throw new ApiError(res.status, data);
  return data as T;
}

export function pick<T extends Record<string, any>>(obj: T, field: string, lang: Lang): string {
  return (obj[`${field}_${lang}`] || obj[`${field}_ru`] || obj[`${field}_en`] || '') as string;
}

export function formatPrice(n: number) {
  return new Intl.NumberFormat('ru-RU').format(n) + ' ֏';
}
