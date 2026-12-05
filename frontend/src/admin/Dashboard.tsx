import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api, formatPrice } from '../api';

export default function Dashboard() {
  const [s, setS] = useState<any>(null);
  useEffect(() => { api('/api/admin/stats', { auth: true }).then(setS); }, []);
  if (!s) return null;
  return (
    <>
      <h1>Обзор</h1>
      <div className="kpis">
        <Link to="/admin/orders?status=new" className="kpi kpi--lime"><b>{s.ordersNew}</b><span>новых заказов</span></Link>
        <Link to="/admin/orders" className="kpi"><b>{s.ordersTotal}</b><span>всего заказов</span></Link>
        <div className="kpi"><b>{formatPrice(s.revenue)}</b><span>выручка (доставленные)</span></div>
        <Link to="/admin/products" className="kpi"><b>{s.products}</b><span>товаров</span></Link>
        <Link to="/admin/messages" className="kpi"><b>{s.messages}</b><span>заявок на звонок</span></Link>
      </div>
      {(s.noPrice > 0 || s.noImage > 0) && (
        <div className="notice">
          <b>Что стоит заполнить:</b>
          {s.noPrice > 0 && <p>У {s.noPrice} товаров нет цены — на сайте показывается «Цена по запросу».</p>}
          {s.noImage > 0 && <p>У {s.noImage} товаров нет фото — загрузите в карточке товара или выполните <code>npm run photos</code>.</p>}
          <Link to="/admin/products" className="btn btn--dark btn--sm">К товарам</Link>
        </div>
      )}
    </>
  );
}
