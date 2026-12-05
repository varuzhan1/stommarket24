import { useI18n } from '../i18n';
import Icon from '../components/Icon';

export default function Delivery() {
  const { t } = useI18n();
  return (
    <div className="container page narrow">
      <h1>{t('delivery.title')}</h1>
      <p className="lead">{t('delivery.text')}</p>
      <div className="why why--2">
        <div className="why__item"><Icon name="truck" size={32} /><h3>🇦🇲 {t('co.AM')}</h3><p>{t('cart.free')}</p></div>
        <div className="why__item"><Icon name="truck" size={32} /><h3>🇬🇪 {t('co.GE')}</h3><p>{t('cart.free')}</p></div>
        <div className="why__item"><Icon name="cash" size={32} /><h3>{t('co.cash')}</h3><p>{t('co.cashText')}</p></div>
        <div className="why__item"><Icon name="shield" size={32} /><h3>{t('co.onlineSoon')}</h3><p>Visa · Mastercard · ArCa · Idram</p></div>
      </div>
      <h2>{t('how.title')}</h2>
      <ol className="steps steps--light">
        {[1, 2, 3, 4].map((n) => <li key={n}><span>{n}</span>{t(`how.${n}` as any)}</li>)}
      </ol>
    </div>
  );
}
