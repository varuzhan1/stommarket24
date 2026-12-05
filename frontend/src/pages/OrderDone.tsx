import { Link, useLocation, useParams } from 'react-router-dom';
import { useI18n } from '../i18n';
import Icon from '../components/Icon';

export default function OrderDone() {
  const { number } = useParams();
  const { t } = useI18n();
  const phone = (useLocation().state as any)?.phone || '';
  return (
    <div className="container page done">
      <div className="done__icon"><Icon name="check" size={44} /></div>
      <h1>{t('done.title')}</h1>
      <p className="muted">{t('done.text')}</p>
      <div className="done__number">{number}</div>
      <p>{t('done.next')}</p>
      <div className="done__cta">
        <Link to="/" className="btn btn--dark">{t('done.home')}</Link>
        <Link to={`/track?number=${number}&phone=${encodeURIComponent(phone)}`} className="btn btn--ghost-dark">{t('done.track')}</Link>
      </div>
    </div>
  );
}
