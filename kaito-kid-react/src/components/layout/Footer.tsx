import { Link } from 'react-router-dom';

const help = [
  ['Điều khoản sử dụng', '/pages/terms'], ['Chính sách bảo mật', '/pages/privacy'],
  ['Hướng dẫn mua hàng', '/pages/shopping'], ['Thông tin thanh toán', '/pages/payment'],
  ['Đổi trả và bảo hành', '/pages/returns'], ['Giao nhận', '/pages/shipping'],
];
export default function Footer() {
  return <footer className="ivy-footer">
    <div className="ivy-footer-main" style={{ gridTemplateColumns: 'repeat(auto-fit, minmax(min(220px, 100%), 1fr))' }}>
      <div className="ivy-footer-col ivy-footer-brand">
        <Link to="/" style={{ fontSize: 26, fontWeight: 800, color: '#b4533c' }}>KidStyle</Link>
        <p>Thời trang dành cho bé</p>
      </div>
      <div className="ivy-footer-col"><h4>Mua sắm</h4><ul>
        <li><Link to="/products">Tất cả sản phẩm</Link></li>
        <li><Link to="/products?isNew=true">Hàng mới</Link></li>
        <li><Link to="/products?isSale=true">Giảm giá</Link></li>
        <li><Link to="/orders">Đơn hàng của tôi</Link></li>
      </ul></div>
      <div className="ivy-footer-col"><h4>Hỗ trợ khách hàng</h4><ul>{help.map(([label, to]) => <li key={to}><Link to={to}>{label}</Link></li>)}</ul></div>
      <div className="ivy-footer-col"><h4>KidStyle</h4><ul>
        <li><Link to="/pages/about">Giới thiệu</Link></li><li><Link to="/pages/contact">Liên hệ</Link></li>
      </ul></div>
    </div>
    <div className="ivy-footer-bottom"><p>© KidStyle. Bảo lưu mọi quyền.</p></div>
  </footer>;
}
