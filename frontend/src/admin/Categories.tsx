import { useEffect, useState } from 'react';
import { api } from '../api';

function Editor({ table, fields }: { table: 'categories' | 'brands'; fields: [string, string][] }) {
  const [rows, setRows] = useState<any[]>([]);
  const [draft, setDraft] = useState<any>({});
  const load = () => api(`/api/admin/${table}`, { auth: true }).then(setRows);
  useEffect(() => { load(); }, []); // eslint-disable-line
  async function update(id: number, k: string, v: string) {
    await api(`/api/admin/${table}/${id}`, { method: 'PUT', json: { [k]: v }, auth: true });
  }
  async function add(e: React.FormEvent) {
    e.preventDefault();
    await api(`/api/admin/${table}`, { method: 'POST', json: draft, auth: true });
    setDraft({}); load();
  }
  async function del(id: number) {
    if (!confirm('Удалить? Товары останутся, но без этой привязки.')) return;
    await api(`/api/admin/${table}/${id}`, { method: 'DELETE', auth: true });
    load();
  }
  return (
    <table className="table">
      <thead><tr>{fields.map(([, l]) => <th key={l}>{l}</th>)}<th /></tr></thead>
      <tbody>
        {rows.map((r) => (
          <tr key={r.id}>
            {fields.map(([k]) => <td key={k}><input className="inline" defaultValue={r[k] ?? ''} onBlur={(e) => e.target.value !== (r[k] ?? '') && update(r.id, k, e.target.value)} /></td>)}
            <td><button className="btn btn--ghost-dark btn--sm" onClick={() => del(r.id)}>×</button></td>
          </tr>
        ))}
        <tr>
          {fields.map(([k, l]) => <td key={k}><input className="inline" placeholder={l} value={draft[k] || ''} onChange={(e) => setDraft({ ...draft, [k]: e.target.value })} form={`add-${table}`} /></td>)}
          <td><form id={`add-${table}`} onSubmit={add}><button className="btn btn--lime btn--sm">+</button></form></td>
        </tr>
      </tbody>
    </table>
  );
}

export default function Categories() {
  return (
    <>
      <h1>Категории</h1>
      <Editor table="categories" fields={[['name_ru', 'Русский'], ['name_hy', 'Հայերեն'], ['name_en', 'English'], ['sort', 'Порядок']]} />
      <h1>Бренды</h1>
      <Editor table="brands" fields={[['name', 'Название'], ['country', 'Страна']]} />
    </>
  );
}
