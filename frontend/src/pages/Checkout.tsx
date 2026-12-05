import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { api, ApiError, Meta, formatPrice } from '../api';
import { useCart } from '../cart';
import { useI18n } from '../i18n';
import Icon from '../components/Icon';
import { Summary } from './Cart';

export default function Checkout({ meta }: { meta: Meta | null }) {
  const { t, lang } = useI18n();
  const cart = useCart();
  const nav = useNavigate();
  const [f, setF] = useState({ name: '', phone: '', email: '', clinic: '', country: 'AM', city: '', address: '', comment: '', paymentMethod: 'cash' });
  const [errors, setErrors] = useState<Record<string, string>>({});
  const [busy, setBusy] = useState(false);
  const [fail, setFail] = useState(false);

  if (!cart.lines.length) {
    return <div className="container page empty"><h1>{t('cart.empty')}</h1><Link to="/catalog" className="btn btn--lime">{t('nav.catalog')}</Link></div>;
  }
  const upd = (k: keyof typeof f) => (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement>) => setF({ ...f, [k]: e.target.value });

  async function submit(e: React.FormEvent) {
    e.preventDefault();
    const errs: Record<string, string> = {};
    for (const k of ['name', 'phone', 'city', 'address'] as const) if (!f[k].trim()) errs[k] = t('co.required');
    if (f.phone && !/^[+\d][\d\s()-]{5,}$/.test(f.phone.trim())) errs.phone = t('co.invalidPhone');
    setErrors(errs);
    if (Object.keys(errs).length) return;
    setBusy(true); setFail(false);
    try {
      const res = await api<{ number: string }>('/api/orders', {
        method: 'POST',
        json: { ...f, lang, items: cart.lines.map((l) => ({ id: l.id, qty: l.qty })) },
      });
      cart.clear();
      nav(`/order/${res.number}`, { state: { phone: f.phone } });
    } catch (err) {
      if (err instanceof ApiError && err.data?.fields) {
        setErrors(Object.fromEntries(Object.keys(err.data.fields).map((k) => [k, k === 'phone' ? t('co.invalidPhone') : t('co.required')])));
      } else setFail(true);
    } finally { setBusy(false); }
  }

  const field = (k: keyof typeof f, label: string, props: any = {}) => (
    <label className={`field ${errors[k] ? 'has-error' : ''}`}>
      <span>{label}</span>
      {props.textarea ? <textarea value={f[k]} onChange={upd(k)} rows={3} /> : <input value={f[k]} onChange={upd(k)} {...props} />}
      {errors[k] && <em>{errors[k]}</em>}
    </label>
  );
  const methods = meta?.paymentMethods || [{ id: 'cash', online: false }];

  return (
    <div className="container page">
      <h1>{t('co.title')}</h1>
      <form className="checkout" onSubmit={submit} noValidate>
        <div className="checkout__main">
          <fieldset>
            <legend><span>1</span>{t('co.contact')}</legend>
            <div className="row2">
              {field('name', t('co.name'), { autoComplete: 'name' })}
              {field('phone', t('co.phone'), { type: 'tel', autoComplete: 'tel', placeholder: '+374 XX XXX XXX' })}
            </div>
            <div className="row2">
              {field('email', t('co.email'), { type: 'email', autoComplete: 'email' })}
              {field('clinic', t('co.clinic'))}
            </div>
          </fieldset>
          <fieldset>
            <legend><span>2</span>{t('co.deliveryT')}</legend>
            <div className="seg">
              {(meta?.countries || [{ code: 'AM' }, { code: 'GE' }]).map((c) => (
                <label key={c.code} className={f.country === c.code ? 'is-active' : ''}>
                  <input type="radio" name="country" value={c.code} checked={f.country === c.code} onChange={upd('country')} />
                  {c.code === 'AM' ? '🇦🇲' : '🇬🇪'} {t(`co.${c.code}` as any)} · <small>{t('cart.free')}</small>
                </label>
              ))}
            </div>
            <div className="row2">
              {field('city', t('co.city'), { autoComplete: 'address-level2', placeholder: f.country === 'AM' ? 'Ереван' : 'Тбилиси' })}
              {field('address', t('co.address'), { autoComplete: 'street-address' })}
            </div>
            {field('comment', t('co.comment'), { textarea: true })}
          </fieldset>
          <fieldset>
            <legend><span>3</span>{t('co.paymentT')}</legend>
            {methods.map((m) => (
              <label key={m.id} className={`pay ${f.paymentMethod === m.id ? 'is-active' : ''}`}>
                <input type="radio" name="pm" value={m.id} checked={f.paymentMethod === m.id} onChange={upd('paymentMethod')} />
                <Icon name="cash" size={26} />
                <div><b>{t('co.cash')}</b><small>{t('co.cashText')}</small></div>
              </label>
            ))}
            {!methods.some((m) => m.online) && (
              <div className="pay pay--disabled"><Icon name="shield" size={26} /><div><b>{t('co.onlineSoon')}</b><small>Visa · Mastercard · ArCa · Idram</small></div></div>
            )}
          </fieldset>
        </div>
        <div className="checkout__side">
          <div className="summary">
            <h3>{t('co.summary')}</h3>
            <ul className="mini">
              {cart.lines.map((l) => (
                <li key={l.id}><span>{l.name} × {l.qty}</span><b>{l.price != null ? formatPrice(l.price * l.qty) : t('p.priceRequest')}</b></li>
              ))}
            </ul>
          </div>
          <Summary action={false} />
          {fail && <p className="error">{t('co.error')}</p>}
          <button className="btn btn--lime btn--block btn--lg" disabled={busy}>{busy ? t('co.sending') : t('co.submit')}</button>
        </div>
      </form>
    </div>
  );
}
