import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api, formatPrice, Product } from '../api';
import ProductImage from '../components/ProductImage';

export default function Products() {
  const [rows, setRows] = useState<(Product & { category_ru?: string })[]>([]);
  const [q, setQ] = useState('');
  const load = () => api<Product[]>('/api/admin/products', { auth: true }).then(setRows);
  useEffect(() => { load(); }, []);

  async function quick(id: number, body: any) {
    await api(`/api/admin/products/${id}`, { method: 'PUT', json: body, auth: true });
    load();
  }
  const list = rows.filter((p) => !q || `${p.name_ru} ${p.brand_name} ${p.sku}`.toLowerCase().includes(q.toLowerCase()));
  return (
    <>
      <div className="admin__head">
        <h1>Товары</h1>
        <input className="admin__search" placeholder="Поиск…" value={q} onChange={(e) => setQ(e.target.value)} />
        <Link to="/admin/products/new" className="btn btn--lime">+ Добавить товар</Link>
      </div>
      <table className="table">
        <thead><tr><th></th><th>Название</th><th>Категория</th><th>Цена, ֏</th><th>Наличие</th><th>На сайте</th></tr></thead>
        <tbody>
          {list.map((p) => (
            <tr key={p.id}>
              <td className="thumb"><ProductImage src={p.image} alt="" /></td>
              <td><Link to={`/admin/products/${p.id}`}><b>{p.name_ru}</b></Link><br /><small className="muted">{p.brand_name}</small></td>
              <td>{p.category_ru}</td>
              <td>
                <input className="inline-num" type="number" defaultValue={p.price ?? ''} placeholder="по запросу"
                  onBlur={(e) => e.target.value !== String(p.price ?? '') && quick(p.id, { price: e.target.value })} />
                {p.price != null && <small className="muted"> {formatPrice(p.price)}</small>}
              </td>
              <td>
                <select value={p.stock} onChange={(e) => quick(p.id, { stock: e.target.value })}>
                  <option value="in_stock">В наличии</option><option value="on_order">Под заказ</option><option value="out">Нет</option>
                </select>
              </td>
              <td><input type="checkbox" checked={p.is_active} onChange={(e) => quick(p.id, { is_active: e.target.checked })} /></td>
            </tr>
          ))}
        </tbody>
      </table>
    </>
  );
}
