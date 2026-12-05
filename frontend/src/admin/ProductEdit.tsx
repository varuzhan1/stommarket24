import { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { api, Brand, Category, Spec } from '../api';
import ProductImage from '../components/ProductImage';

const EMPTY: any = {
  name_ru: '', name_hy: '', name_en: '', short_ru: '', short_hy: '', short_en: '', desc_ru: '', desc_hy: '', desc_en: '',
  sku: '', price: '', old_price: '', stock: 'in_stock', category_id: '', brand_id: '', image: '', instagram_url: '',
  is_featured: false, is_new: false, is_active: true, specs: [],
};

export default function ProductEdit() {
  const { id } = useParams();
  const isNew = id === 'new';
  const nav = useNavigate();
  const [p, setP] = useState<any>(EMPTY);
  const [cats, setCats] = useState<Category[]>([]);
  const [brands, setBrands] = useState<Brand[]>([]);
  const [tab, setTab] = useState<'ru' | 'hy' | 'en'>('ru');
  const [saved, setSaved] = useState('');

  useEffect(() => {
    api('/api/admin/categories', { auth: true }).then(setCats);
    api('/api/admin/brands', { auth: true }).then(setBrands);
    if (!isNew) api(`/api/admin/products/${id}`, { auth: true }).then((r) => setP({ ...EMPTY, ...r, price: r.price ?? '', old_price: r.old_price ?? '' }));
  }, [id]); // eslint-disable-line

  const set = (k: string) => (e: any) => setP({ ...p, [k]: e.target.type === 'checkbox' ? e.target.checked : e.target.value });

  async function upload(e: React.ChangeEvent<HTMLInputElement>) {
    const file = e.target.files?.[0];
    if (!file) return;
    const fd = new FormData();
    fd.append('file', file);
    const r = await api<{ url: string }>('/api/admin/upload', { method: 'POST', body: fd, auth: true });
    setP({ ...p, image: r.url });
  }
  async function save(e: React.FormEvent) {
    e.preventDefault();
    const body = { ...p, specs: (p.specs as Spec[]).filter((s) => s.value) };
    const r = isNew
      ? await api('/api/admin/products', { method: 'POST', json: body, auth: true })
      : await api(`/api/admin/products/${id}`, { method: 'PUT', json: body, auth: true });
    setSaved('Сохранено');
    setTimeout(() => setSaved(''), 2000);
    if (isNew) nav(`/admin/products/${r.id}`, { replace: true });
  }
  async function remove() {
    if (!confirm('Удалить товар?')) return;
    await api(`/api/admin/products/${id}`, { method: 'DELETE', auth: true });
    nav('/admin/products');
  }
  const specs: Spec[] = p.specs || [];
  const setSpec = (i: number, k: string, v: string) => setP({ ...p, specs: specs.map((s, j) => (j === i ? { ...s, [k]: v } : s)) });

  return (
    <form onSubmit={save} className="pedit">
      <div className="admin__head">
        <h1>{isNew ? 'Новый товар' : p.name_ru}</h1>
        {saved && <span className="lime-pill">{saved}</span>}
        {!isNew && <button type="button" className="btn btn--ghost-dark btn--sm" onClick={remove}>Удалить</button>}
        <button className="btn btn--lime">Сохранить</button>
      </div>
      <div className="pedit__grid">
        <div className="panel">
          <div className="tabs">
            {(['ru', 'hy', 'en'] as const).map((l) => <button type="button" key={l} className={tab === l ? 'is-active' : ''} onClick={() => setTab(l)}>{{ ru: 'Русский', hy: 'Հայերեն', en: 'English' }[l]}</button>)}
          </div>
          <label className="field"><span>Название {tab === 'ru' && '*'}</span><input value={p[`name_${tab}`] || ''} onChange={set(`name_${tab}`)} required={tab === 'ru'} /></label>
          <label className="field"><span>Кратко (в карточке)</span><input value={p[`short_${tab}`] || ''} onChange={set(`short_${tab}`)} /></label>
          <label className="field"><span>Описание</span><textarea rows={6} value={p[`desc_${tab}`] || ''} onChange={set(`desc_${tab}`)} /></label>
          <h3>Характеристики</h3>
          {specs.map((s, i) => (
            <div className="row3" key={i}>
              <input placeholder="Параметр (рус)" value={s.ru || ''} onChange={(e) => setSpec(i, 'ru', e.target.value)} />
              <input placeholder="Значение" value={s.value} onChange={(e) => setSpec(i, 'value', e.target.value)} />
              <button type="button" className="btn btn--ghost-dark btn--sm" onClick={() => setP({ ...p, specs: specs.filter((_, j) => j !== i) })}>×</button>
            </div>
          ))}
          <button type="button" className="btn btn--ghost-dark btn--sm" onClick={() => setP({ ...p, specs: [...specs, { ru: '', value: '' }] })}>+ Добавить</button>
        </div>
        <div className="panel">
          <div className="pedit__img">
            <ProductImage src={p.image || null} alt="" />
            <label className="btn btn--dark btn--sm">Загрузить фото<input type="file" accept="image/*" hidden onChange={upload} /></label>
          </div>
          <div className="row2">
            <label className="field"><span>Цена, ֏</span><input type="number" min={0} value={p.price} onChange={set('price')} placeholder="по запросу" /></label>
            <label className="field"><span>Старая цена</span><input type="number" min={0} value={p.old_price} onChange={set('old_price')} /></label>
          </div>
          <label className="field"><span>Категория</span>
            <select value={p.category_id ?? ''} onChange={set('category_id')}><option value="">—</option>{cats.map((c) => <option key={c.id} value={c.id}>{c.name_ru}</option>)}</select>
          </label>
          <label className="field"><span>Бренд</span>
            <select value={p.brand_id ?? ''} onChange={set('brand_id')}><option value="">—</option>{brands.map((b) => <option key={b.id} value={b.id}>{b.name}</option>)}</select>
          </label>
          <label className="field"><span>Наличие</span>
            <select value={p.stock} onChange={set('stock')}><option value="in_stock">В наличии</option><option value="on_order">Под заказ</option><option value="out">Нет в наличии</option></select>
          </label>
          <label className="field"><span>Артикул</span><input value={p.sku || ''} onChange={set('sku')} /></label>
          <label className="field"><span>Ссылка на пост в Instagram</span><input value={p.instagram_url || ''} onChange={set('instagram_url')} /></label>
          <label className="check"><input type="checkbox" checked={!!p.is_active} onChange={set('is_active')} /> Показывать на сайте</label>
          <label className="check"><input type="checkbox" checked={!!p.is_featured} onChange={set('is_featured')} /> Хит продаж (на главной)</label>
          <label className="check"><input type="checkbox" checked={!!p.is_new} onChange={set('is_new')} /> Новинка</label>
        </div>
      </div>
    </form>
  );
}
