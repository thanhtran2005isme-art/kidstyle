import { useState } from 'react';
import { Link } from 'react-router-dom';
import { newsletterApi } from '../../services/api/newsletterApi';

const helpLinks = [
  ['Điều khoản sử dụng', '/pages/terms'], ['Chính sách bảo mật', '/pages/privacy'],
  ['Hướng dẫn mua hàng', '/pages/shopping'], ['Thông tin thanh toán', '/pages/payment'],
  ['Đổi trả và bảo hành', '/pages/returns'], ['Giao nhận', '/pages/shipping'],
  ['Thông tin thành viên', '/pages/membership'], ['Câu hỏi thường gặp', '/pages/faq'],
];

export default function Footer() {
  const [email, setEmail] = useState('');
  const [consent, setConsent] = useState(false);
  const [busy, setBusy] = useState(false);
  const [message, setMessage] = useState('');
  const handleSubscribe = async (e: React.FormEvent) => {
    e.preventDefault();
    if (busy || !consent || !email.trim()) return;
    setBusy(true);
    setMessage('');
    try {
      const result = await newsletterApi.subscribe(email.trim().toLowerCase(), 'footer');
      if (result.success && result.data) {
        setMessage(result.data.message || 'Đã đăng ký nhận tin.');
        setEmail('');
        setConsent(false);
      } else setMessage(result.error || 'Chưa đăng ký được. Vui lòng thử lại.');
    } catch {
      setMessage('Không thể kết nối. Vui lòng thử lại.');
    } finally { setBusy(false); }
  };

  return (
    <footer className="ivy-footer">
      <div className="ivy-footer-main">
        <div className="ivy-footer-col ivy-footer-brand">
          <div className="ivy-footer-logo">
            <Link to="/" style={{ fontSize: 26, fontWeight: 800, color: '#b4533c' }}>KidStyle</Link>
          </div>
          <p>Thời trang dành cho bé</p>
          <p><Link to="/pages/contact">Kênh liên hệ và hỗ trợ</Link></p>
        </div>
        <div className="ivy-footer-col">
          <h4>Giới thiệu</h4>
          <ul>
            <li><Link to="/pages/about">Về KidStyle</Link></li>
            <li><Link to="/kids">Thời trang trẻ em</Link></li>
            <li><Link to="/collections">Bộ sưu tập</Link></li>
          </ul>
        </div>
        <div className="ivy-footer-col">
          <h4>Dịch vụ khách hàng</h4>
          <ul>{helpLinks.map(([label, to]) => <li key={to}><Link to={to}>{label}</Link></li>)}</ul>
        </div>
        <div className="ivy-footer-col">
          <h4>Liên hệ</h4>
          <ul>
            <li><Link to="/pages/contact">Liên hệ và hỗ trợ</Link></li>
            <li><Link to="/pages/contact">Hỗ trợ trực tuyến</Link></li>
            <li><Link to="/orders">Đơn hàng của tôi</Link></li>
          </ul>
        </div>
        <div className="ivy-footer-col ivy-footer-newsletter">
          <div className="ivy-newsletter-box">
            <p className="ivy-newsletter-title">Nhận thông tin từ KidStyle</p>
            <form onSubmit={handleSubscribe}>
              <div className="ivy-newsletter-form">
                <input type="email" aria-label="Email nhận tin" placeholder="Nhập địa chỉ email" value={email} onChange={e => setEmail(e.target.value)} required disabled={busy} />
                <button type="submit" disabled={busy}>{busy ? 'Đang gửi...' : 'Đăng ký'}</button>
              </div>
              <label style={{ display: 'flex', alignItems: 'flex-start', gap: 8, marginTop: 12, fontSize: 12 }}>
                <input type="checkbox" required checked={consent} onChange={e => setConsent(e.target.checked)} disabled={busy} />
                <span>Tôi đồng ý với <Link to="/pages/privacy">chính sách bảo mật</Link>.</span>
              </label>
              {message && <p role="status" style={{ marginTop: 8, overflowWrap: 'anywhere' }}>{message}</p>}
            </form>
          </div>
        </div>
      </div>
      <div className="ivy-footer-bottom"><p>© KidStyle. Bảo lưu mọi quyền.</p></div>
    </footer>
  );
}
