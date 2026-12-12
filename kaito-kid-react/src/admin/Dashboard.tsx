import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { adminApi } from '../services/api';
import type { DashboardStats, OrderStats } from '../services/api/adminApi';
import { formatCurrency } from '../utils/format';

export default function Dashboard() {
  const [stats, setStats] = useState<DashboardStats | null>(null);
  const [orders, setOrders] = useState<OrderStats | null>(null);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(true);
  const [retry, setRetry] = useState(0);
  useEffect(() => {
    let active = true;
    setLoading(true);
    setError('');
    void Promise.all([adminApi.getDashboardStats(), adminApi.getOrderStats()]).then(([a,b]) => {
      if (!active) return;
      if (!a.success || !a.data || !b.success || !b.data) { setError(a.error || b.error || 'Không thể tải thống kê'); return; }
      setStats(a.data); setOrders(b.data);
    }).catch(() => { if (active) setError('Không thể tải thống kê'); }).finally(() => { if (active) setLoading(false); });
    return () => { active = false; };
  }, [retry]);
  const cards = stats ? [
    ['Doanh thu', formatCurrency(stats.totalRevenue), '/admin/reports'],
    ['Đơn chờ xử lý', stats.pendingOrders, '/admin/orders'],
    ['Sản phẩm', stats.totalProducts, '/admin/products'],
    ['Khách hàng', stats.totalCustomers, '/admin/customers'],
    ['Sản phẩm sắp hết', stats.lowStockProducts, '/admin/inventory/alerts'],
    ['Đánh giá chờ duyệt', stats.pendingReviews, '/admin/reviews'],
  ] as const : [];
  return <div className="dashboard-admin-page" style={{ maxWidth: 1400 }}>
    <header className="page-header">
      <div><h1>Tổng quan cửa hàng</h1><p>Thống kê bán hàng và tồn kho.</p></div>
      <div className="page-actions"><Link to="/admin/products/add" className="dashboard-action-button primary">Thêm sản phẩm</Link><Link to="/admin/stock-receipts/new" className="dashboard-action-button subtle">Nhập hàng</Link></div>
    </header>
    {loading ? <p role="status">Đang tải thống kê...</p> : error ? <div role="alert"><p>{error}</p><button onClick={() => setRetry(n => n + 1)}>Thử lại</button></div> : <>
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit,minmax(min(220px,100%),1fr))', gap: 12, marginBottom: 20 }}>
        {cards.map(([label,value,to]) => <Link key={label} to={to} style={{ display: 'grid', gap: 8, padding: 20, background: 'var(--admin-surface, #fff)', border: '1px solid #dbe1e8', borderRadius: 8, color: 'inherit', textDecoration: 'none' }}><span>{label}</span><strong style={{ fontSize: 26, fontVariantNumeric: 'tabular-nums' }}>{value}</strong></Link>)}
      </div>
      {orders && <section style={{ padding: 20, background: 'var(--admin-surface, #fff)', border: '1px solid #dbe1e8', borderRadius: 8 }}>
        <h2>Trạng thái đơn hàng</h2>
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit,minmax(115px,1fr))', gap: 12, margin: '16px 0' }}>
          {([['Chờ xác nhận', orders.pending],['Đã xác nhận', orders.confirmed],['Đang giao', orders.shipping],['Hoàn thành', orders.completed],['Đã hủy', orders.cancelled]] as const).map(([label,n]) => <div key={label} style={{ padding: 12, border: '1px solid #dbe1e8', borderRadius: 6 }}><span>{label}</span><p style={{ margin: '8px 0 0', fontWeight: 700, fontSize: 22 }}>{n}</p></div>)}
        </div>
        <Link to="/admin/orders">Xem danh sách đơn hàng</Link>
      </section>}
    </>}
  </div>;
}
