import { Fragment, useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { api, formatPrice, Order } from '../api';

export const STATUS: Record<string, string> = { new: 'Новый', confirmed: 'Подтверждён', shipped: 'В пути', delivered: 'Доставлен', cancelled: 'Отменён' };
const PAY: Record<string, string> = { pending: 'Не оплачен', paid: 'Оплачен', refunded: 'Возврат', failed: 'Ошибка' };

export default function Orders() {
  const [sp, setSp] = useSearchParams();
  const status = sp.get('status') || '';
  const [rows, setRows] = useState<Order[]>([]);
  const [open, setOpen] = useState<number | null>(null);
  const load = () => api<Order[]>(`/api/admin/orders${status ? `?status=${status}` : ''}`, { auth: true }).then(setRows);
  useEffect(() => { load(); }, [status]); // eslint-disable-line

  async function patch(id: number, body: any) {
    await api(`/api/admin/orders/${id}`, { method: 'PATCH', json: body, auth: true });
    load();
  }
  return (
    <>
      <h1>Заказы</h1>
      <div className="tabs">
        <button className={!status ? 'is-active' : ''} onClick={() => setSp({})}>Все</button>
        {Object.entries(STATUS).map(([k, v]) => <button key={k} className={status === k ? 'is-active' : ''} onClick={() => setSp({ status: k })}>{v}</button>)}
      </div>
      <table className="table">
        <thead><tr><th>№</th><th>Дата</th><th>Клиент</th><th>Город</th><th>Сумма</th><th>Оплата</th><th>Статус</th></tr></thead>
        <tbody>
          {rows.map((o) => (
            <Fragment key={o.id}>
              <tr className="clickable" onClick={() => setOpen(open === o.id ? null : o.id)}>
                <td><b>{o.number}</b></td>
                <td>{o.created_at}</td>
                <td>{o.customer_name}<br /><a href={`tel:${o.phone}`} onClick={(e) => e.stopPropagation()}>{o.phone}</a></td>
                <td>{o.country} · {o.city}</td>
                <td>{formatPrice(o.total)}{o.has_price_requests ? ' + по запросу' : ''}</td>
                <td onClick={(e) => e.stopPropagation()}>
                  <small>{o.payment_method === 'cash' ? 'Наличные' : o.payment_method}</small><br />
                  <select value={o.payment_status} onChange={(e) => patch(o.id, { payment_status: e.target.value })}>
                    {Object.entries(PAY).map(([k, v]) => <option key={k} value={k}>{v}</option>)}
                  </select>
                </td>
                <td onClick={(e) => e.stopPropagation()}>
                  <select className={`st st--${o.status}`} value={o.status} onChange={(e) => patch(o.id, { status: e.target.value })}>
                    {Object.entries(STATUS).map(([k, v]) => <option key={k} value={k}>{v}</option>)}
                  </select>
                </td>
              </tr>
              {open === o.id && (
                <tr className="details">
                  <td colSpan={7}>
                    <div className="order-detail">
                      <div>
                        <p><b>Адрес:</b> {o.address}</p>
                        {o.clinic && <p><b>Клиника:</b> {o.clinic}</p>}
                        {o.email && <p><b>Email:</b> {o.email}</p>}
                        {o.comment && <p><b>Комментарий:</b> {o.comment}</p>}
                      </div>
                      <ul className="mini">
                        {o.items.map((i) => <li key={i.id}><span>{i.name} × {i.qty}</span><b>{i.price != null ? formatPrice(i.price * i.qty) : 'по запросу'}</b></li>)}
                      </ul>
                    </div>
                  </td>
                </tr>
              )}
            </Fragment>
          ))}
          {!rows.length && <tr><td colSpan={7} className="muted">Заказов нет</td></tr>}
        </tbody>
      </table>
    </>
  );
}
