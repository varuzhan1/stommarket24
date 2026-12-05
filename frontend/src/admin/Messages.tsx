import { useEffect, useState } from 'react';
import { api } from '../api';

export default function Messages() {
  const [rows, setRows] = useState<any[]>([]);
  useEffect(() => { api('/api/admin/messages', { auth: true }).then(setRows); }, []);
  return (
    <>
      <h1>Заявки на звонок</h1>
      <table className="table">
        <thead><tr><th>Дата</th><th>Имя</th><th>Телефон</th><th>Сообщение</th></tr></thead>
        <tbody>
          {rows.map((m) => <tr key={m.id}><td>{m.created_at}</td><td>{m.name}</td><td><a href={`tel:${m.phone}`}>{m.phone}</a></td><td>{m.text}</td></tr>)}
          {!rows.length && <tr><td colSpan={4} className="muted">Пока нет заявок</td></tr>}
        </tbody>
      </table>
    </>
  );
}
