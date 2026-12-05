import { Link } from 'react-router-dom';
import { useEffect, useState } from 'react';
import { api, Meta, Product, pick } from '../api';
import { useI18n } from '../i18n';
import ProductCard from '../components/ProductCard';
import Icon from '../components/Icon';
import { INSTAGRAM } from '../components/Header';
import Callback from '../components/Callback';

export default function Home({ meta }: { meta: Meta | null }) {
  const { t, lang } = useI18n();
  const [featured, setFeatured] = useState<Product[]>([]);
  const [all, setAll] = useState<Product[]>([]);
  useEffect(() => {
    api<Product[]>('/api/products?featured=1').then(setFeatured).catch(() => {});
    api<Product[]>('/api/products?sort=new').then(setAll).catch(() => {});
  }, []);
  const collage = all.filter((p) => p.image).slice(0, 4);
  const cats = (meta?.categories || []).filter((c) => (c.count || 0) > 0);
  const soon = (meta?.categories || []).filter((c) => !c.count);

  return (
    <>
      <section className="hero">
        <div className="container hero__in">
          <div className="hero__copy">
            <span className="kicker"><Icon name="star" size={14} /> {t('hero.kicker')}</span>
            <h1>
              <span>{t('hero.title1')}</span>
              <span className="hl">{t('hero.title2')}</span>
              <span className="outline">{t('hero.title3')}</span>
            </h1>
            <p className="hero__text">{t('hero.text')}</p>
            <div className="hero__cta">
              <Link to="/catalog" className="btn btn--lime btn--lg">{t('hero.cta')} <Icon name="arrow" size={18} /></Link>
              <a href={INSTAGRAM} target="_blank" rel="noreferrer" className="btn btn--ghost btn--lg"><Icon name="instagram" size={18} /> {t('hero.cta2')}</a>
            </div>
          </div>
          <div className="hero__art">
            <div className="hero__ring" />
            <div className="hero__collage">
              {collage.length > 0
                ? collage.map((p, i) => (
                  <Link key={p.id} to={`/product/${p.slug}`} className={`tile tile--${i}`}>
                    <img src={p.image!} alt={pick(p, 'name', lang)} />
                  </Link>
                ))
                : [0, 1, 2, 3].map((i) => <div key={i} className={`tile tile--${i} tile--empty`}><Icon name={['tooth', 'sparkle', 'drop', 'root'][i]} size={48} /></div>)}
            </div>
            <div className="hero__sticker"><b>100%</b><span>original</span></div>
          </div>
        </div>
        <div className="container stats">
          <div><b>2000+</b><span>{t('stats.clients')}</span></div>
          <div><b>100%</b><span>{t('stats.original')}</span></div>
          <div><b>0 ֏</b><span>{t('stats.delivery')}</span></div>
          <div><b>{meta?.brands.length || 5}+</b><span>{t('home.brands')}</span></div>
        </div>
      </section>

      <div className="marquee" aria-hidden="true">
        <div className="marquee__track">
          {[...Array(2)].flatMap((_, k) =>
            ['Dentsply Sirona', 'Kerr', 'Philips Zoom', 'Tokuyama', 'Coltene', 'AH Plus', 'OptiBond FL', 'Harmonize'].map((b) => (
              <span key={k + b}>{b} <Icon name="star" size={14} /></span>
            )))}
        </div>
      </div>

      <section className="section">
        <div className="container">
          <div className="section__head">
            <h2>{t('home.categories')}</h2>
            <Link to="/catalog" className="link-arrow">{t('home.all')} <Icon name="arrow" size={18} /></Link>
          </div>
          <div className="cats">
            {cats.map((c) => (
              <Link key={c.id} to={`/catalog?category=${c.slug}`} className="cat">
                <span className="cat__icon"><Icon name={c.icon || 'tooth'} size={28} /></span>
                <span className="cat__name">{pick(c, 'name', lang)}</span>
                <span className="cat__count">{c.count}</span>
              </Link>
            ))}
            {soon.map((c) => (
              <div key={c.id} className="cat cat--soon">
                <span className="cat__icon"><Icon name={c.icon || 'tooth'} size={28} /></span>
                <span className="cat__name">{pick(c, 'name', lang)}</span>
                <span className="cat__count">{t('catalog.soon')}</span>
              </div>
            ))}
          </div>
        </div>
      </section>

      <section className="section section--dark">
        <div className="container">
          <div className="section__head">
            <div>
              <h2>{t('home.featured')}</h2>
              <p className="muted">{t('home.featuredText')}</p>
            </div>
            <Link to="/catalog" className="link-arrow">{t('home.all')} <Icon name="arrow" size={18} /></Link>
          </div>
          <div className="grid">{featured.slice(0, 8).map((p) => <ProductCard key={p.id} p={p} />)}</div>
        </div>
      </section>

      <section className="section">
        <div className="container">
          <h2 className="center">{t('home.why')}</h2>
          <div className="why">
            {(['shield', 'clock', 'truck', 'chat'] as const).map((ic, i) => (
              <div key={ic} className="why__item">
                <span className="why__n">0{i + 1}</span>
                <Icon name={ic} size={32} />
                <h3>{t(`why.${i + 1}.t` as any)}</h3>
                <p>{t(`why.${i + 1}.d` as any)}</p>
              </div>
            ))}
          </div>
        </div>
      </section>

      <section className="section section--lime">
        <div className="container">
          <h2>{t('how.title')}</h2>
          <ol className="steps">
            {[1, 2, 3, 4].map((n) => (
              <li key={n}><span>{n}</span>{t(`how.${n}` as any)}</li>
            ))}
          </ol>
        </div>
      </section>

      <section className="section">
        <div className="container">
          <div className="section__head"><h2>{t('home.brands')}</h2></div>
          <div className="brands">
            {meta?.brands.map((b) => (
              <Link key={b.id} to={`/catalog?brand=${b.slug}`} className="brand">
                <b>{b.name}</b><span>{b.country}</span>
              </Link>
            ))}
          </div>
        </div>
      </section>

      <section className="section">
        <div className="container insta">
          <div>
            <h2>{t('insta.title')}</h2>
            <p className="muted">{t('insta.text')}</p>
            <a href={INSTAGRAM} target="_blank" rel="noreferrer" className="btn btn--dark"><Icon name="instagram" size={18} /> {t('insta.cta')}</a>
          </div>
          <div className="insta__grid">
            {all.filter((p) => p.image).slice(0, 6).map((p) => (
              <a key={p.id} href={p.instagram_url || INSTAGRAM} target="_blank" rel="noreferrer">
                <img src={p.image!} alt={pick(p, 'name', lang)} loading="lazy" />
                <span><Icon name="instagram" size={22} /></span>
              </a>
            ))}
          </div>
        </div>
      </section>

      <Callback />
    </>
  );
}
