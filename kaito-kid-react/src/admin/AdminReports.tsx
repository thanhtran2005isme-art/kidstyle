import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  Bar,
  BarChart,
  CartesianGrid,
  Cell,
  Legend,
  Pie,
  PieChart,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts';
import AdminIcon from '../components/admin/AdminIcon';
import { reportApi, type RevenueDataPoint, type TopProductItem, type OrderStatItem } from '../services/api';
import { formatCurrency } from '../utils/format';
import type { ReportPeriod } from '../utils/reportAnalytics';

const PERIOD_OPTIONS: Array<{ value: ReportPeriod; label: string; description: string }> = [
  { value: 'today', label: 'Hôm nay', description: 'Theo dõi biến động ngay trong ngày để phản ứng thật nhanh.' },
  { value: 'week', label: '7 ngày qua', description: 'Xem đà tăng giảm ngắn hạn của đơn hàng và doanh thu.' },
  { value: 'month', label: '30 ngày qua', description: 'Khoảng nhìn cân bằng nhất để đánh giá hiệu quả bán hàng.' },
  { value: 'quarter', label: '3 tháng qua', description: 'Phù hợp để nhìn xu hướng theo chiến dịch hoặc mùa vụ.' },
  { value: 'year', label: 'Năm nay', description: 'Bức tranh lớn cho tăng trưởng doanh thu và cơ cấu danh mục.' },
];

const STATUS_COLORS = ['#d97706', '#0f766e', '#2563eb', '#dc2626'];
const BAR_COLORS = ['#c96f4a', '#d39262', '#647a62', '#4f6d7a', '#9b5c5c'];

function formatChange(value: number, direction: 'up' | 'down' | 'neutral') {
  const prefix = direction === 'up' ? '+' : direction === 'down' ? '-' : '';
  return `${prefix}${value.toFixed(1)}%`;
}

function toCsvCell(value: string | number | undefined) {
  return `"${String(value ?? '').replace(/"/g, '""')}"`;
}

const STATUS_NAME_MAP: Record<string, string> = {
  pending: 'Chờ xác nhận',
  confirmed: 'Đã xác nhận',
  shipping: 'Đang giao',
  completed: 'Hoàn thành',
  cancelled: 'Đã hủy',
};

export default function AdminReports() {
  const [period, setPeriod] = useState<ReportPeriod | 'custom'>('month');
  const localDate = (d: Date) => [d.getFullYear(), String(d.getMonth()+1).padStart(2,'0'), String(d.getDate()).padStart(2,'0')].join('-');
  const [dateFrom, setDateFrom] = useState(localDate(new Date()));
  const [dateTo, setDateTo] = useState(localDate(new Date()));
  const [appliedRange, setAppliedRange] = useState({ from: dateFrom, to: dateTo });
  const [rangeError, setRangeError] = useState('');
  const [loadError, setLoadError] = useState('');
  const [loading, setLoading] = useState(true);
  const [revenueData, setRevenueData] = useState<RevenueDataPoint[]>([]);
  const [topProducts, setTopProducts] = useState<TopProductItem[]>([]);
  const [orderStats, setOrderStats] = useState<OrderStatItem[]>([]);

  useEffect(() => {
    let active = true;
    const loadReports = async () => {
      setLoading(true);
      setLoadError('');
      const now = new Date();
      const start = new Date(now.getFullYear(), now.getMonth(), now.getDate());
      const end = new Date(start);
      end.setDate(end.getDate() + 1);
      if (period === 'custom') {
        const first = new Date(appliedRange.from + 'T00:00:00');
        const last = new Date(appliedRange.to + 'T00:00:00');
        start.setTime(first.getTime()); end.setTime(last.getTime()); end.setDate(end.getDate()+1);
      } else if (period === 'year') {
        start.setMonth(0, 1);
      } else {
        const days = { today: 1, week: 7, month: 30, quarter: 90 }[period];
        start.setDate(start.getDate() - (days - 1));
      }
      const range = { from: start.toISOString(), to: end.toISOString() };
      const [revResult, topResult, statsResult] = await Promise.all([
        reportApi.getRevenue(undefined, range),
        reportApi.getTopProducts(500, undefined, range),
        reportApi.getOrderStats(undefined, range),
      ]);
      if (!active) return;
      if (!revResult.success || !topResult.success || !statsResult.success) {
        setRevenueData([]); setTopProducts([]); setOrderStats([]);
        setLoadError('Không thể tải báo cáo. Vui lòng thử lại.');
      } else {
        setRevenueData(revResult.data || []); setTopProducts(topResult.data || []); setOrderStats(statsResult.data || []);
      }
      setLoading(false);
    };
    void loadReports().catch(() => { if (active) { setLoadError('Không thể tải báo cáo.'); setLoading(false); } });
    return () => { active = false; };
  }, [period, appliedRange]);

  // Derived data for charts
  const totalRevenue = revenueData.reduce((sum, d) => sum + d.revenue, 0);
  const totalOrders = revenueData.reduce((sum, d) => sum + d.orders, 0);
  const averageOrderValue = totalOrders > 0 ? totalRevenue / totalOrders : 0;

  const revenueSeries = revenueData.map((d) => ({
    label: new Date(d.date).toLocaleDateString('vi-VN', { day: '2-digit', month: '2-digit' }),
    revenue: d.revenue,
    orders: d.orders,
  }));

  const statusData = orderStats.map((s) => ({
    name: STATUS_NAME_MAP[s.status] || s.status,
    value: s.count,
  }));

  const topProductsChart = topProducts.map((p) => ({
    productId: p.id,
    name: p.tenSanPham,
    quantity: p.soLuongDaBan,
    revenue: p.doanhThu,
    share: 0,
  }));

  // Snapshot-like object for UI compatibility
  const snapshot = {
    revenue: totalRevenue,
    orderCount: orderStats.reduce((sum, s) => sum + s.count, 0),
    itemsSold: revenueData.reduce((sum, d) => sum + d.itemsSold, 0),
    newCustomers: 0,
    averageOrderValue,
    revenueChange: { value: 0, direction: 'neutral' as 'up' | 'down' | 'neutral' },
    orderChange: { value: 0, direction: 'neutral' as 'up' | 'down' | 'neutral' },
    customerChange: { value: 0, direction: 'neutral' as 'up' | 'down' | 'neutral' },
    averageOrderChange: { value: 0, direction: 'neutral' as 'up' | 'down' | 'neutral' },
    revenueSeries,
    statusData,
    topProducts: topProductsChart,
    categoryData: [] as Array<{ category: string; quantity: number; revenue: number; share: number }>,
    currentOrders: { length: orderStats.reduce((sum, s) => sum + s.count, 0) },
  };

  const activePeriod = period === 'custom' ? { label: 'Khoảng ngày tùy chọn', description: appliedRange.from + ' – ' + appliedRange.to } : PERIOD_OPTIONS.find((option) => option.value === period) || PERIOD_OPTIONS[2];
  const hasRevenueData = snapshot.revenueSeries.some((point) => point.revenue > 0);
  const hasStatusData = snapshot.statusData.some((point) => point.value > 0);
  const hasTopProducts = snapshot.topProducts.length > 0;
  const hasCategoryData = snapshot.categoryData.length > 0;
  const topProduct = snapshot.topProducts[0];
  const topCategory = snapshot.categoryData[0];
  const leadStatus = [...snapshot.statusData].sort((left, right) => right.value - left.value)[0];

  const statCards = [
    { label: 'Doanh thu', value: formatCurrency(snapshot.revenue), icon: 'fa-line-chart', change: snapshot.revenueChange },
    { label: 'Đơn hàng', value: String(snapshot.orderCount), icon: 'fa-shopping-cart', change: snapshot.orderChange },
    { label: 'Khách mới', value: String(snapshot.newCustomers), icon: 'fa-user-plus', change: snapshot.customerChange },
    { label: 'Giá trị đơn TB', value: formatCurrency(snapshot.averageOrderValue), icon: 'fa-money', change: snapshot.averageOrderChange },
  ];

  const exportReport = () => {
    const lines = [
      ['Metric', 'Value'].join(','),
      ['Revenue', toCsvCell(snapshot.revenue)].join(','),
      ['Orders', toCsvCell(snapshot.orderCount)].join(','),
      ['Items Sold', toCsvCell(snapshot.itemsSold)].join(','),
      ['New Customers', toCsvCell(snapshot.newCustomers)].join(','),
      ['Average Order Value', toCsvCell(snapshot.averageOrderValue)].join(','),
      '',
      ['Top Products'].join(','),
      ['Product', 'Quantity', 'Revenue', 'Share'].join(','),
      ...snapshot.topProducts.map((product) =>
        [toCsvCell(product.name), toCsvCell(product.quantity), toCsvCell(product.revenue), toCsvCell(product.share)].join(','),
      ),
      '',
      ['Categories'].join(','),
      ['Category', 'Quantity', 'Revenue', 'Share'].join(','),
      ...snapshot.categoryData.map((category) =>
        [toCsvCell(category.category), toCsvCell(category.quantity), toCsvCell(category.revenue), toCsvCell(category.share)].join(','),
      ),
    ];

    const blob = new Blob([lines.join('\n')], { type: 'text/csv;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = `reports-${period}-${new Date().toISOString().slice(0, 10)}.csv`;
    link.click();
    URL.revokeObjectURL(url);
  };

  const renderEmptyState = (icon: string, title: string, description: string) => (
    <div className="reports-empty">
      <div className="reports-empty-icon">
        <AdminIcon name={icon} />
      </div>
      <strong>{title}</strong>
      <p>{description}</p>
    </div>
  );

  return (
    <div className="reports-admin-page reports-atelier-page">
      <div className="reports-shell">
      <section className="reports-hero">
        <div className="reports-hero-top">
          <div className="reports-hero-copy">
            <h1>Báo cáo thống kê</h1>
            <p>{activePeriod.description}</p>
          </div>
          <div className="reports-hero-actions">
            <select className="reports-period-select" value={period} onChange={(event) => { setRangeError(''); setPeriod(event.target.value as ReportPeriod | 'custom'); }}>
              {PERIOD_OPTIONS.map((option) => (
                <option key={option.value} value={option.value}>{option.label}</option>
              ))}
              <option value="custom">Tùy chọn khoảng ngày</option>
            </select>
            <button className="reports-export-btn" onClick={exportReport}>
              <AdminIcon name="fa-download" />
              <span>Xuất CSV</span>
            </button>
          </div>
        </div>

        {period === 'custom' && <div className="reports-date-range" style={{ display:'flex', flexWrap:'wrap', alignItems:'end', gap:12, margin:'12px 0' }}>
          <label>Từ ngày <input aria-label="Từ ngày" type="date" value={dateFrom} onChange={e => setDateFrom(e.target.value)} /></label>
          <label>Đến ngày <input aria-label="Đến ngày" type="date" value={dateTo} onChange={e => setDateTo(e.target.value)} /></label>
          <button type="button" className="reports-export-btn" onClick={() => {
            if (!dateFrom || !dateTo || dateFrom > dateTo) { setRangeError('Khoảng ngày không hợp lệ: Từ ngày phải trước hoặc bằng Đến ngày.'); return; }
            setRangeError(''); setAppliedRange({ from: dateFrom, to: dateTo });
          }}>Áp dụng</button>
        </div>}
        {rangeError && <p role="alert" className="reports-range-error">{rangeError}</p>}
        {loadError && <p role="alert" className="reports-load-error">{loadError}</p>}
        {loading && <p role="status" className="reports-loading">Đang tải báo cáo...</p>}
        <div className="reports-hero-grid" aria-busy={loading}>
          <article className="reports-focus-card">
            <h2>{activePeriod.label}</h2>
            <div className="reports-focus-stats">
              <div><span>Sản phẩm đã bán</span><strong>{snapshot.itemsSold}</strong></div>
              <div><span>Đơn trong kỳ</span><strong>{snapshot.currentOrders.length}</strong></div>
              <div><span>Khách mới</span><strong>{snapshot.newCustomers}</strong></div>
            </div>
          </article>

          <div className="reports-kpi-grid">
            {statCards.map((card) => (
              <article key={card.label} className="reports-kpi-card">
                <div className="reports-kpi-icon"><AdminIcon name={card.icon} /></div>
                <div className="reports-kpi-copy">
                  <span>{card.label}</span>
                  <strong>{card.value}</strong>
                  <small className={`reports-change is-${card.change.direction}`}>
                    <AdminIcon name={card.change.direction === 'up' ? 'fa-arrow-up' : card.change.direction === 'down' ? 'fa-arrow-down' : 'fa-minus'} />
                    {formatChange(card.change.value, card.change.direction)} so với kỳ trước
                  </small>
                </div>
              </article>
            ))}
          </div>
        </div>
      </section>

      

      <section className="reports-visual-grid">
        <article className={`reports-panel reports-panel-wide ${!hasRevenueData ? 'is-empty' : ''}`}>
          <div className="reports-panel-head">
            <div><h3>Doanh thu theo thời gian</h3><p>Quan sát nhịp tăng trưởng theo từng mốc trong kỳ.</p></div>
            <span className="reports-chip">{snapshot.itemsSold} sản phẩm đã bán</span>
          </div>
          <div className="reports-chart-box">
            {hasRevenueData ? (
              <ResponsiveContainer width="100%" height="100%">
                <BarChart data={snapshot.revenueSeries}>
                  <CartesianGrid strokeDasharray="3 3" stroke="rgba(120, 102, 84, 0.16)" />
                  <XAxis dataKey="label" tick={{ fontSize: 12, fill: '#7a6857' }} tickLine={false} axisLine={false} />
                  <YAxis tick={{ fontSize: 12, fill: '#7a6857' }} tickLine={false} axisLine={false} width={76} />
                  <Tooltip formatter={(value) => [formatCurrency(Number(value || 0)), 'Doanh thu']} contentStyle={{ borderRadius: 18, border: '1px solid rgba(120, 102, 84, 0.16)', boxShadow: '0 16px 40px rgba(54, 40, 28, 0.12)' }} />
                  <Bar dataKey="revenue" radius={[10, 10, 0, 0]} fill="#c96f4a" />
                </BarChart>
              </ResponsiveContainer>
            ) : renderEmptyState('fa-bar-chart', 'Chưa có doanh thu trong kỳ này', 'Biểu đồ sẽ tự hiển thị ngay khi hệ thống ghi nhận đơn hàng hợp lệ trong giai đoạn đang xem.')}
          </div>
        </article>

        <article className={`reports-panel ${!hasStatusData ? 'is-empty' : ''}`}>
          <div className="reports-panel-head">
            <div><h3>Đơn hàng theo trạng thái</h3><p>Tỷ trọng phân bổ đơn đang đi qua hệ thống.</p></div>
            <span className="reports-chip">{snapshot.currentOrders.length} đơn</span>
          </div>
          <div className="reports-chart-box">
            {hasStatusData ? (
              <ResponsiveContainer width="100%" height="100%">
                <PieChart>
                  <Pie data={snapshot.statusData} dataKey="value" innerRadius={58} outerRadius={102} paddingAngle={4}>
                    {snapshot.statusData.map((entry, index) => <Cell key={entry.name} fill={STATUS_COLORS[index % STATUS_COLORS.length]} />)}
                  </Pie>
                  <Tooltip />
                  <Legend verticalAlign="bottom" height={36} iconType="circle" />
                </PieChart>
              </ResponsiveContainer>
            ) : renderEmptyState('fa-box-open', 'Chưa có đơn hàng để phân tích', 'Khi có đơn phát sinh trong kỳ, hệ thống sẽ tự phân bổ trạng thái và hiển thị tỷ trọng ở đây.')}
          </div>
        </article>

        <article className={`reports-panel ${!hasTopProducts ? 'is-empty' : ''}`}>
          <div className="reports-panel-head">
            <div><h3>Top sản phẩm theo doanh thu</h3><p>Những SKU đang kéo doanh thu mạnh nhất.</p></div>
            <Link to="/admin/products" className="reports-inline-link">Xem sản phẩm</Link>
          </div>
          <div className="reports-chart-box">
            {hasTopProducts ? (
              <ResponsiveContainer width="100%" height="100%">
                <BarChart data={snapshot.topProducts.slice(0, 5)} layout="vertical">
                  <CartesianGrid strokeDasharray="3 3" stroke="rgba(120, 102, 84, 0.14)" />
                  <XAxis type="number" tick={{ fontSize: 12, fill: '#7a6857' }} tickLine={false} axisLine={false} />
                  <YAxis dataKey="name" type="category" width={138} tick={{ fontSize: 12, fill: '#7a6857' }} tickLine={false} axisLine={false} />
                  <Tooltip formatter={(value) => [formatCurrency(Number(value || 0)), 'Doanh thu']} />
                  <Bar dataKey="revenue" radius={[0, 10, 10, 0]}>{snapshot.topProducts.slice(0, 5).map((product, index) => <Cell key={product.name} fill={BAR_COLORS[index % BAR_COLORS.length]} />)}</Bar>
                </BarChart>
              </ResponsiveContainer>
            ) : renderEmptyState('fa-cube', 'Chưa có dữ liệu sản phẩm', 'Top sản phẩm sẽ xuất hiện khi có doanh thu được ghi nhận từ các SKU trong giai đoạn hiện tại.')}
          </div>
        </article>

        <article className={`reports-panel reports-panel-wide ${!hasCategoryData ? 'is-empty' : ''}`}>
          <div className="reports-panel-head">
            <div><h3>Danh mục đóng góp doanh thu</h3><p>So sánh hiệu quả giữa các nhóm sản phẩm.</p></div>
            <span className="reports-chip">{snapshot.categoryData.length} danh mục</span>
          </div>
          <div className="reports-chart-box">
            {hasCategoryData ? (
              <ResponsiveContainer width="100%" height="100%">
                <BarChart data={snapshot.categoryData.slice(0, 6)}>
                  <CartesianGrid strokeDasharray="3 3" stroke="rgba(120, 102, 84, 0.14)" />
                  <XAxis dataKey="category" tick={{ fontSize: 12, fill: '#7a6857' }} tickLine={false} axisLine={false} />
                  <YAxis tick={{ fontSize: 12, fill: '#7a6857' }} tickLine={false} axisLine={false} />
                  <Tooltip formatter={(value) => [formatCurrency(Number(value || 0)), 'Doanh thu']} />
                  <Bar dataKey="revenue" radius={[10, 10, 0, 0]} fill="#647a62" />
                </BarChart>
              </ResponsiveContainer>
            ) : renderEmptyState('fa-tags', 'Chưa có dữ liệu danh mục', 'Khi đơn hàng có sản phẩm thuộc các nhóm khác nhau, báo cáo đóng góp danh mục sẽ hiển thị rõ tại đây.')}
          </div>
        </article>
      </section>

      <section className="reports-table-grid">
        <article className="reports-table-panel reports-status-detail">
          <div className="reports-panel-head"><h3>Chi tiết trạng thái đơn hàng</h3></div>
          <table className="data-table"><thead><tr><th>Trạng thái</th><th>Số đơn</th></tr></thead>
          <tbody>{Object.entries(STATUS_NAME_MAP).map(([status, label]) => <tr key={status} data-status={status}><td>{label}</td><td>{orderStats.find(s => s.status === status)?.count || 0}</td></tr>)}</tbody></table>
        </article>
        <article className="reports-table-panel">
          <div className="reports-panel-head">
            <div><h3>Top sản phẩm bán chạy</h3><p>Danh sách chi tiết để bám sát nhóm SKU đang kéo doanh thu.</p></div>
            <Link to="/admin/products" className="reports-inline-link">Xem tất cả</Link>
          </div>
          <div className="table-responsive">
            <table className="data-table">
              <thead><tr><th>Sản phẩm</th><th>Số lượng</th><th>Doanh thu</th><th>Tỷ trọng</th></tr></thead>
              <tbody>
                {snapshot.topProducts.length === 0 ? <tr><td colSpan={4} className="loading-row">Chưa có dữ liệu sản phẩm.</td></tr> : snapshot.topProducts.map((product) => (
                  <tr key={product.productId || product.name}>
                    <td><span className="product-name-cell">{product.name}</span></td>
                    <td>{product.quantity}</td>
                    <td><span className="order-price">{formatCurrency(product.revenue)}</span></td>
                    <td>{product.share}%</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </article>

        <article className="reports-table-panel">
          <div className="reports-panel-head">
            <div><h3>Báo cáo theo danh mục</h3><p>So sánh quy mô bán ra và tỷ trọng đóng góp của từng nhóm.</p></div>
          </div>
          <div className="table-responsive">
            <table className="data-table">
              <thead><tr><th>Danh mục</th><th>Số lượng</th><th>Doanh thu</th><th>Tỷ trọng</th></tr></thead>
              <tbody>
                {snapshot.categoryData.length === 0 ? <tr><td colSpan={4} className="loading-row">Chưa có dữ liệu danh mục.</td></tr> : snapshot.categoryData.map((category) => (
                  <tr key={category.category}>
                    <td>{category.category}</td>
                    <td>{category.quantity}</td>
                    <td><span className="order-price">{formatCurrency(category.revenue)}</span></td>
                    <td>{category.share}%</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </article>
      </section>
      </div>
    </div>
  );
}
