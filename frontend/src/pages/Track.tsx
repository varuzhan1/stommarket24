import { useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { api, formatPrice } from '../api';
import { useI18n } from '../i18n';

const FLOW = ['new', 'confirmed', 'shipped', 'delivered'];

export default function Track() {
  const { t } = useI18n();
  const [sp] = useSearchParams();
  const [number, setNumber] = useState(sp.get('number') || '');
  const [phone, setPhone] = useState(sp.get('phone') || '');
  const [res, setRes] = useState<any>(null);
  const [err, setErr] = useState(false);

  async function check(e?: React.FormEvent) {
    e?.preventDefault();
    setErr(false); setRes(null);
    try { setRes(await api(`/api/orders/${encodeURIComponent(number.trim())}?phone=${encodeURIComponent(phone)}`)); }
    catch { setErr(true); }
  }
  useEffect(() => { if (number && phone) check(); }, []); // eslint-disable-line

  const step = res ? FLOW.indexOf(res.status) : -1;
  return (
    <div className="container page narrow">
      <h1>{t('track.title')}</h1>
      <form className="trackform" onSubmit={check}>
        <label className="field"><span>{t('track.number')}</span><input value={number} onChange={(e) => setNumber(e.target.value)} placeholder="SM..." required /></label>
        <label className="field"><span>{t('track.phone')}</span><input type="tel" value={phone} onChange={(e) => setPhone(e.target.value)} required /></label>
        <button className="btn btn--lime">{t('track.check')}</button>
      </form>
      {err && <p className="error">{t('track.notFound')}</p>}
      {res && (
        <div className="trackres">
          <h3>{res.number}</h3>
          {res.status === 'cancelled' ? <p className="error">{t('status.cancelled')}</p> : (
            <ol className="progress">
              {FLOW.map((s, i) => <li key={s} className={i <= step ? 'is-done' : ''}>{t(`status.${s}` as any)}</li>)}
            </ol>
          )}
          <ul className="mini">
            {res.items.map((i: any, k: number) => <li key={k}><span>{i.name} × {i.qty}</span><b>{i.price != null ? formatPrice(i.price * i.qty) : t('p.priceRequest')}</b></li>)}
          </ul>
        </div>
      )}
    </div>
  );
}
