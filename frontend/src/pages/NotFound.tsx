import { Link } from 'react-router-dom';
import { useI18n } from '../i18n';

export default function NotFound() {
  const { t } = useI18n();
  return <div className="container page empty"><h1>404</h1><p>{t('notFound')}</p><Link to="/" className="btn btn--dark">{t('done.home')}</Link></div>;
}
