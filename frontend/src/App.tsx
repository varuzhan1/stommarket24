import { useEffect, useState } from 'react';
import { Outlet, Route, Routes, useLocation } from 'react-router-dom';
import { api, Meta } from './api';
import Header from './components/Header';
import Footer from './components/Footer';
import Home from './pages/Home';
import Catalog from './pages/Catalog';
import ProductPage from './pages/ProductPage';
import Cart from './pages/Cart';
import Checkout from './pages/Checkout';
import OrderDone from './pages/OrderDone';
import Track from './pages/Track';
import Delivery from './pages/Delivery';
import NotFound from './pages/NotFound';
import AdminLayout from './admin/AdminLayout';
import Login from './admin/Login';
import Dashboard from './admin/Dashboard';
import Orders from './admin/Orders';
import Products from './admin/Products';
import ProductEdit from './admin/ProductEdit';
import Categories from './admin/Categories';
import Messages from './admin/Messages';

function Shop() {
  const { pathname } = useLocation();
  useEffect(() => window.scrollTo(0, 0), [pathname]);
  return (<><Header /><main><Outlet /></main><Footer /></>);
}

export default function App() {
  const [meta, setMeta] = useState<Meta | null>(null);
  useEffect(() => { api<Meta>('/api/meta').then(setMeta).catch(() => {}); }, []);
  return (
    <Routes>
      <Route element={<Shop />}>
        <Route index element={<Home meta={meta} />} />
        <Route path="catalog" element={<Catalog meta={meta} />} />
        <Route path="product/:slug" element={<ProductPage />} />
        <Route path="cart" element={<Cart />} />
        <Route path="checkout" element={<Checkout meta={meta} />} />
        <Route path="order/:number" element={<OrderDone />} />
        <Route path="track" element={<Track />} />
        <Route path="delivery" element={<Delivery />} />
        <Route path="*" element={<NotFound />} />
      </Route>
      <Route path="admin/login" element={<Login />} />
      <Route path="admin" element={<AdminLayout />}>
        <Route index element={<Dashboard />} />
        <Route path="orders" element={<Orders />} />
        <Route path="products" element={<Products />} />
        <Route path="products/:id" element={<ProductEdit />} />
        <Route path="categories" element={<Categories />} />
        <Route path="messages" element={<Messages />} />
      </Route>
    </Routes>
  );
}
