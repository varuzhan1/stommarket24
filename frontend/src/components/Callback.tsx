import { useState } from 'react';
import { api } from '../api';
import { useI18n } from '../i18n';
import Icon from './Icon';

export default function Callback() {
  const { t } = useI18n();
  const [name, setName] = useState('');
  const [phone, setPhone] = useState('');
  const [done, setDone] = useState(false);
  const [busy, setBusy] = useState(false);
  async function send(e: React.FormEvent) {
    e.preventDefault();
    setBusy(true);
    try {
      await api('/api/messages', { method: 'POST', json: { name, phone } });
      setDone(true);
    } finally { setBusy(false); }
  }
  return (
    <section className="section">
      <div className="container callback">
        <div>
          <h2>{t('callback.title')}</h2>
          <p>{t('callback.text')}</p>
        </div>
        {done ? (
          <p className="callback__ok"><Icon name="check" /> {t('callback.ok')}</p>
        ) : (
          <form onSubmit={send} className="callback__form">
            <input required value={name} onChange={(e) => setName(e.target.value)} placeholder={t('callback.name')} />
            <input required type="tel" value={phone} onChange={(e) => setPhone(e.target.value)} placeholder="+374 ..." aria-label={t('callback.phone')} />
            <button className="btn btn--lime" disabled={busy}>{t('callback.send')}</button>
          </form>
        )}
      </div>
    </section>
  );
}
