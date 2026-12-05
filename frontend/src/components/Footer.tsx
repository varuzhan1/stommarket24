import { Link } from 'react-router-dom';
import { useI18n } from '../i18n';
import Icon from './Icon';
import { INSTAGRAM } from './Header';

export default function Footer() {
  const { t } = useI18n();
  return (
    <footer className="footer">
      <div className="container">
        <div className="footer__big">stommarket<b>24</b></div>
        <div className="footer__grid">
          <div>
            <p className="muted">{t('footer.about')}</p>
          </div>
          <div>
            <h4>{t('footer.shop')}</h4>
            <Link to="/catalog">{t('nav.catalog')}</Link>
            <Link to="/catalog?sort=new">{t('sort.new')}</Link>
            <Link to="/cart">{t('nav.cart')}</Link>
          </div>
          <div>
            <h4>{t('footer.help')}</h4>
            <Link to="/delivery">{t('delivery.title')}</Link>
            <Link to="/track">{t('nav.track')}</Link>
          </div>
          <div>
            <h4>{t('footer.follow')}</h4>
            <a href={INSTAGRAM} target="_blank" rel="noreferrer"><Icon name="instagram" size={18} /> @stommarket24_</a>
            <a href={INSTAGRAM} target="_blank" rel="noreferrer"><Icon name="chat" size={18} /> Direct</a>
          </div>
        </div>
        <div className="footer__bottom">
          <span>© {new Date().getFullYear()} Stommarket24. {t('footer.rights')}</span>
          <span>🇦🇲 🇬🇪</span>
        </div>
      </div>
    </footer>
  );
}
