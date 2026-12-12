import { Link, useParams } from 'react-router-dom';

type Info = { title: string; paragraphs: string[]; link?: { to: string; label: string } };

const pages: Record<string, Info> = {
  about: { title: 'Về KidStyle', paragraphs: ['KidStyle là website mua sắm và quản lý cửa hàng thời trang trẻ em, với danh mục quần áo, giày dép và phụ kiện dành cho bé.', 'Phụ huynh có thể tham khảo sản phẩm theo độ tuổi, kích thước và nhu cầu sử dụng.'], link: { to: '/kids', label: 'Khám phá thời trang trẻ em' } },
  terms: { title: 'Điều khoản sử dụng', paragraphs: ['KidStyle hiện là hệ thống phục vụ phát triển và kiểm thử. Các nội dung dưới đây là điều khoản dự thảo, chưa phải cam kết thương mại chính thức.', 'Người dùng cần cung cấp thông tin chính xác, bảo vệ thông tin đăng nhập và sử dụng hệ thống đúng mục đích. Vui lòng kiểm tra sản phẩm, giá, phí và thông tin giao nhận trước khi xác nhận đơn hàng.', 'Không sử dụng thông tin cá nhân hoặc phương tiện thanh toán thật để thực hiện giao dịch kiểm thử. Điều khoản bán hàng chính thức cần được đơn vị vận hành phê duyệt trước khi kinh doanh.'], link: { to: '/pages/privacy', label: 'Xem chính sách bảo mật' } },
  privacy: { title: 'Chính sách bảo mật', paragraphs: ['Đây là thông tin bảo mật dự thảo cho môi trường kiểm thử KidStyle.', 'Hệ thống có các chức năng tài khoản, giỏ hàng, đơn hàng, địa chỉ giao nhận và hỗ trợ khách hàng. Những chức năng này có thể xử lý thông tin bạn nhập để thực hiện yêu cầu tương ứng.', 'Chỉ sử dụng dữ liệu mẫu trong môi trường kiểm thử. Không nhập mật khẩu đang dùng ở dịch vụ khác, thông tin thanh toán thật hoặc thông tin nhạy cảm của trẻ em.', 'Đơn vị vận hành cần công bố chính sách chính thức về mục đích xử lý, thời hạn lưu trữ, bên nhận dữ liệu, quyền của người dùng và kênh liên hệ trước khi đưa website vào kinh doanh.'], link: { to: '/pages/terms', label: 'Xem điều khoản sử dụng' } },
  shopping: { title: 'Hướng dẫn mua hàng', paragraphs: ['Chọn danh mục dành cho bé, xem thông tin sản phẩm, lựa chọn kích thước và màu sắc còn hàng, sau đó thêm vào giỏ hàng.', 'Kiểm tra giỏ hàng, đăng nhập, nhập thông tin giao nhận và xác nhận phương thức thanh toán nếu chức năng tương ứng đã được cấu hình.'], link: { to: '/kids', label: 'Bắt đầu mua sắm' } },
  payment: { title: 'Thông tin thanh toán', paragraphs: ['Phương thức thanh toán khả dụng được hiển thị ở bước đặt hàng. Kiểm tra tổng giá trị đơn hàng trước khi xác nhận.', 'Môi trường kiểm thử không dùng để chuyển tiền thật. Chính sách thanh toán chính thức đang chờ cấu hình.'], link: { to: '/cart', label: 'Xem giỏ hàng' } },
  returns: { title: 'Thông tin đổi trả và bảo hành', paragraphs: ['Kiểm tra kích thước, chất liệu và tình trạng sản phẩm khi nhận hàng. Nếu cần hỗ trợ, chuẩn bị mã đơn hàng và thông tin sản phẩm.', 'Điều kiện, thời hạn và chi phí đổi trả hoặc bảo hành chính thức đang chờ đơn vị vận hành phê duyệt.'], link: { to: '/orders', label: 'Xem đơn hàng' } },
  shipping: { title: 'Thông tin giao nhận', paragraphs: ['Nhập địa chỉ giao hàng chính xác và kiểm tra phương thức giao nhận tại bước đặt hàng.', 'Phí, phạm vi và thời gian giao hàng phụ thuộc cấu hình vận chuyển. Thông tin thương mại chính thức đang chờ phê duyệt.'] },
  membership: { title: 'Thông tin thành viên', paragraphs: ['Tài khoản giúp quản lý đơn hàng, địa chỉ và danh sách yêu thích. Các chương trình tích điểm, hạng thành viên và ưu đãi phụ thuộc cấu hình hiện hành.'], link: { to: '/account', label: 'Tài khoản của tôi' } },
  contact: { title: 'Liên hệ và hỗ trợ', paragraphs: ['Bạn có thể mở công cụ hỗ trợ trực tuyến ở góc dưới màn hình để trao đổi về sản phẩm hoặc đơn hàng.', 'Kênh hotline, email, địa chỉ cửa hàng và mạng xã hội chính thức chưa được xác nhận.'] },
  faq: { title: 'Câu hỏi thường gặp', paragraphs: ['Chọn size như thế nào? Hãy đối chiếu kích thước của bé với bảng size của từng sản phẩm; độ tuổi chỉ là tham khảo.', 'Xem đơn hàng ở đâu? Đăng nhập và mở mục đơn hàng của tôi.', 'Cần thêm trợ giúp? Sử dụng công cụ hỗ trợ trực tuyến.'], link: { to: '/pages/contact', label: 'Liên hệ và hỗ trợ' } },
};

export function NotFound() {
  return <section style={{ maxWidth: 760, margin: '0 auto', padding: '64px 20px', textAlign: 'center' }}>
    <p style={{ color: '#b4533c', fontSize: 48, fontWeight: 800 }}>404</p>
    <h1>Không tìm thấy trang</h1>
    <p>Đường dẫn không tồn tại hoặc nội dung đã được chuyển đến nơi khác.</p>
    <p><Link to="/">Về trang chủ</Link> · <Link to="/kids">Khám phá sản phẩm</Link></p>
  </section>;
}

export default function InfoPage() {
  const { slug = '' } = useParams();
  const page = Object.hasOwn(pages, slug) ? pages[slug] : undefined;
  if (!page) return <NotFound />;
  return <article style={{ maxWidth: 820, margin: '0 auto', padding: '40px 20px 64px', lineHeight: 1.8, overflowWrap: 'anywhere' }}>
    <nav aria-label="Đường dẫn"><Link to="/">Trang chủ</Link> / {page.title}</nav>
    <h1 style={{ fontSize: 'clamp(24px, 4vw, 36px)', margin: '22px 0' }}>{page.title}</h1>
    {page.paragraphs.map((paragraph) => <p key={paragraph} style={{ margin: '0 0 16px' }}>{paragraph}</p>)}
    {page.link && <p><Link to={page.link.to}>{page.link.label}</Link></p>}
    {slug === 'contact' && <button type="button" onClick={() => document.querySelector<HTMLButtonElement>('.kk-chat__bubble')?.click()}>Mở hỗ trợ trực tuyến</button>}
  </article>;
}
