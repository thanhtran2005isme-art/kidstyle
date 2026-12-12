import { Link } from 'react-router-dom';
import { useStaffAuth } from '../context/StaffAuthContext';

export default function AdminProfile() {
  const { staff } = useStaffAuth();
  if (!staff) return null;
  return <section style={{ padding: 24, maxWidth: 800 }}>
    <h1>Hồ sơ nhân viên</h1>
    <div style={{ background: '#fff', padding: 24, borderRadius: 12, marginTop: 20, lineHeight: 2 }}>
      <p><strong>Họ tên:</strong> {staff.hoTen}</p>
      <p><strong>Email:</strong> {staff.email}</p>
      <p><strong>Số điện thoại:</strong> {staff.soDienThoai || 'Chưa cập nhật'}</p>
      <p><strong>Vai trò:</strong> {staff.tenVaiTro}</p>
      <p><strong>Quyền hạn:</strong> {staff.laSuperAdmin ? 'Toàn quyền quản trị' : staff.permissions.length + ' quyền'}</p>
      <Link to="/admin/dashboard">Về tổng quan</Link>
    </div>
  </section>;
}
