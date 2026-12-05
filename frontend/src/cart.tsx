import { createContext, useContext, useEffect, useMemo, useState, ReactNode } from 'react';
import type { Product } from './api';

export interface CartLine { id: number; slug: string; name: string; price: number | null; image: string | null; qty: number }
interface CartCtx {
  lines: CartLine[]; count: number; total: number; hasPriceRequests: boolean;
  add(p: Product, name: string, qty?: number): void; setQty(id: number, qty: number): void; remove(id: number): void; clear(): void;
  flash: number;
}
const Ctx = createContext<CartCtx>(null!);
const KEY = 'sm24_cart';

export function CartProvider({ children }: { children: ReactNode }) {
  const [lines, setLines] = useState<CartLine[]>(() => {
    try { return JSON.parse(localStorage.getItem(KEY) || '[]'); } catch { return []; }
  });
  const [flash, setFlash] = useState(0);
  useEffect(() => localStorage.setItem(KEY, JSON.stringify(lines)), [lines]);

  const value = useMemo<CartCtx>(() => ({
    lines,
    flash,
    count: lines.reduce((s, l) => s + l.qty, 0),
    total: lines.reduce((s, l) => s + (l.price || 0) * l.qty, 0),
    hasPriceRequests: lines.some((l) => l.price == null),
    add(p, name, qty = 1) {
      setLines((ls) => {
        const ex = ls.find((l) => l.id === p.id);
        if (ex) return ls.map((l) => (l.id === p.id ? { ...l, qty: l.qty + qty } : l));
        return [...ls, { id: p.id, slug: p.slug, name, price: p.price, image: p.image, qty }];
      });
      setFlash((f) => f + 1);
    },
    setQty(id, qty) { setLines((ls) => ls.map((l) => (l.id === id ? { ...l, qty: Math.max(1, Math.min(999, qty)) } : l))); },
    remove(id) { setLines((ls) => ls.filter((l) => l.id !== id)); },
    clear() { setLines([]); },
  }), [lines, flash]);
  return <Ctx.Provider value={value}>{children}</Ctx.Provider>;
}
export const useCart = () => useContext(Ctx);
