import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { accountApi, type AccountDTO } from '../services/api';
import toast from 'react-hot-toast';

const field = { padding: '10px 12px', width: '100%', boxSizing: 'border-box' as const, border: '1px solid #d1d5db', borderRadius: 6 };
const panel = { padding: 20, border: '1px solid #e5e7eb', borderRadius: 10, background: '#fff', marginTop: 16 };
const button = { padding: '10px 18px', background: '#b4533c', color: '#fff', border: 0, borderRadius: 6, cursor: 'pointer' };

export default function Account() {
  const { logout, refreshUser } = useAuth();
  const [profile, setProfile] = useState<AccountDTO | null>(null);
  const [name, setName] = useState('');
  const [phone, setPhone] = useState('');
  const [current, setCurrent] = useState('');
  const [next, setNext] = useState('');
  const [confirm, setConfirm] = useState('');
  const [error, setError] = useState('');
  const [saving, setSaving] = useState(false);
  const [changing, setChanging] = useState(false);
  useEffect(() => {
    let active = true;
    void accountApi.getProfile().then(r => {
      if (!active) return;
      if (r.success && r.data) { setProfile(r.data); setName(r.data.name); setPhone(r.data.phone || ''); }
      else setError(r.error || 'Không tải được tài khoản.');
    });
    return () => { active = false; };
  }, []);
  async function save(e: React.FormEvent) {
    e.preventDefault();
    if (!name.trim()) { toast.error('Vui lòng nhập họ tên'); return; }
    setSaving(true);
    try {
      const r = await accountApi.updateProfile({ name: name.trim(), phone: phone.trim() });
      if (r.success && r.data) { setProfile(r.data); await refreshUser(); toast.success('Đã cập nhật thông tin'); }
      else toast.error(r.error || 'Không lưu được thông tin');
    } finally { setSaving(false); }
  }
  async function change(e: React.FormEvent) {
    e.preventDefault();
    if (!current || next.length < 8 || next !== confirm) { toast.error('Kiểm tra mật khẩu hiện tại, mật khẩu mới và xác nhận'); return; }
    setChanging(true);
    try {
      const r = await accountApi.changePassword({ currentPassword: current, newPassword: next });
      if (r.success) { setCurrent(''); setNext(''); setConfirm(''); toast.success('Đã đổi mật khẩu'); }
      else toast.error(r.error || 'Không đổi được mật khẩu');
    } finally { setChanging(false); }
  }
  return <section style={{ maxWidth: 760, padding: '28px 20px', margin: '0 auto' }}>
    <h1>Tài khoản của tôi</h1>
    <nav style={{ display: 'flex', gap: 16, flexWrap: 'wrap', marginTop: 16 }}><Link to="/orders">Đơn hàng</Link><Link to="/address">Địa chỉ giao hàng</Link><Link to="/wishlist">Yêu thích</Link></nav>
    {!profile ? <p role="status">{error || 'Đang tải thông tin...'}</p> : <>
      <form style={panel} onSubmit={save}>
        <h2>Thông tin cá nhân</h2>
        <label>Họ tên<input style={field} value={name} onChange={e => setName(e.target.value)} required /></label>
        <label>Email<input style={field} value={profile.email} readOnly /></label>
        <label>Số điện thoại<input style={field} type="tel" value={phone} onChange={e => setPhone(e.target.value)} /></label>
        <button style={{ ...button, marginTop: 12 }} disabled={saving}>Lưu thông tin</button>
      </form>
      <form style={panel} onSubmit={change}>
        <h2>Đổi mật khẩu</h2>
        <label>Mật khẩu hiện tại<input type="password" autoComplete="current-password" style={field} value={current} onChange={e => setCurrent(e.target.value)} required /></label>
        <label>Mật khẩu mới<input type="password" autoComplete="new-password" style={field} value={next} onChange={e => setNext(e.target.value)} required minLength={8} /></label>
        <label>Xác nhận mật khẩu mới<input type="password" autoComplete="new-password" style={field} value={confirm} onChange={e => setConfirm(e.target.value)} required /></label>
        <button style={{ ...button, marginTop: 12 }} disabled={changing}>Đổi mật khẩu</button>
      </form>
      <button type="button" style={{ ...button, marginTop: 16 }} onClick={logout}>Đăng xuất</button>
    </>}
  </section>;
}
