// Header - Layout gốc: Logo + Search + Icons (hàng 1) | Menu (hàng 2)

import { useState, useEffect } from 'react';
import {
  PiHeartStraight,
  PiListBold,
  PiMagnifyingGlassBold,
  PiMapPinLineFill,
  PiPackageFill,
  PiShieldStarFill,
  PiShoppingBagOpenBold,
  PiSignOutBold,
  PiUserCircle,
  PiUserCircleFill,
} from 'react-icons/pi';
import { Link, useNavigate } from 'react-router-dom';
import { useWishlist } from '../../context/WishlistContext';
import NotificationBell from './NotificationBell';
import HeaderSearch from './HeaderSearch';
import { useAuth } from '../../context/AuthContext';
import { useCart } from '../../context/CartContext';
import { PRODUCT_MENU_TAXONOMY } from '../../utils/productTaxonomy';

export default function Header() {
  const { user, isAdmin, logout } = useAuth();
  const { count: wishlistCount } = useWishlist();
  const [mobileOpen, setMobileOpen] = useState(false);
  const { totalItems } = useCart();
  const [showDropdown, setShowDropdown] = useState(false);
  const navigate = useNavigate();
  useEffect(() => {
    if (mobileOpen) {
      document.body.style.overflow = 'hidden';
      return () => { document.body.style.overflow = ''; };
    }
  }, [mobileOpen]);
const handleLogout = () => {
    if (confirm('Bạn có chắc chắn muốn đăng xuất?')) {
      logout();
      navigate('/');
    }
    setShowDropdown(false);
  };

  return (
    <header className="main-header">
      <div className="header-container">
        {/* Logo */}
        <div className="logo">
          <Link to="/" aria-label="KidStyle - Trang chủ" style={{ fontSize: 26, fontWeight: 800, letterSpacing: "-1px", color: "#b4533c", textDecoration: "none" }}>KidStyle</Link>
        </div>

        {/* Search Bar */}
        <HeaderSearch />

        {/* Header Icons */}
        <div className="header-actions">
          <div className="account-dropdown-wrapper">
            <a
              href="#"
              className="icon-link"
              onMouseEnter={() => setShowDropdown(true)}
              onClick={e => { e.preventDefault(); setShowDropdown(!showDropdown); }}
            >
              <PiUserCircle aria-hidden="true" />
            </a>
            <div
              className={`account-dropdown ${showDropdown ? 'show' : ''}`}
              onMouseLeave={() => setShowDropdown(false)}
            >
              <div className="account-dropdown-content">
                {!user && (
                  <div className="account-guest">
                    <h4>Chào mừng bạn!</h4>
                    <p>Đăng nhập để trải nghiệm mua sắm tốt nhất</p>
                    <div className="account-actions">
                      <Link to="/login" className="btn-account-primary" onClick={() => setShowDropdown(false)}>Đăng nhập</Link>
                      <Link to="/login" className="btn-account-secondary" onClick={() => setShowDropdown(false)}>Đăng ký</Link>
                    </div>
                  </div>
                )}
                {user && (
                  <div className="account-user">
                    <div className="account-user-info">
                      <div className="account-avatar"><PiUserCircleFill aria-hidden="true" /></div>
                      <div className="account-details">
                        <h4>{user.name}</h4>
                        <p>{user.email}</p>
                      </div>
                    </div>
                    <div className="account-menu">
                      <Link to="/account" className="account-menu-item" onClick={() => setShowDropdown(false)}>
                        <PiUserCircle aria-hidden="true" />
                        <span>Thông tin tài khoản</span>
                      </Link>
                      <Link to="/orders" className="account-menu-item" onClick={() => setShowDropdown(false)}>
                        <PiPackageFill aria-hidden="true" />
                        <span>Đơn hàng của tôi</span>
                      </Link>
                      <Link to="/wishlist" className="account-menu-item" onClick={() => setShowDropdown(false)}>
                        <PiHeartStraight aria-hidden="true" />
                        <span>Sản phẩm yêu thích</span>
                      </Link>
                      <Link to="/address" className="account-menu-item" onClick={() => setShowDropdown(false)}>
                        <PiMapPinLineFill aria-hidden="true" />
                        <span>Địa chỉ giao hàng</span>
                      </Link>
                      {isAdmin && (
                        <Link to="/admin/dashboard" className="account-menu-item admin-item" onClick={() => setShowDropdown(false)}>
                          <PiShieldStarFill aria-hidden="true" />
                          <span>Trang quản trị</span>
                        </Link>
                      )}
                      <div className="account-divider"></div>
                      <a href="#" className="account-menu-item logout-item" onClick={e => { e.preventDefault(); handleLogout(); }}>
                        <PiSignOutBold aria-hidden="true" />
                        <span>Đăng xuất</span>
                      </a>
                    </div>
                  </div>
                )}
              </div>
            </div>
          </div>
          <NotificationBell />
          <Link to="/wishlist" className="icon-link">
            <PiHeartStraight aria-hidden="true" />
            {wishlistCount > 0 && <span className="cart-badge">{wishlistCount}</span>}
          </Link>
          <Link to="/cart" className="icon-link cart-link">
            <PiShoppingBagOpenBold aria-hidden="true" />
            <span className="cart-badge">{totalItems}</span>
          </Link>
          <button className="mobile-menu-btn" type="button" aria-label="Mở menu" aria-expanded={mobileOpen} onClick={() => setMobileOpen(true)}>
            <PiListBold aria-hidden="true" />
          </button>
        </div>
      </div>

      {/* Mega Menu */}
      <nav className="mega-menu">
        <ul className="menu-list">
          <li className="has-mega-dropdown">
            <Link to="/kids">THỜI TRANG TRẺ EM</Link>
            <KidsCatalogDropdown />
          </li>
          <li><Link to="/new-in">HÀNG MỚI</Link></li>
          <li><Link to="/sale">KHUYẾN MÃI</Link></li>
          <li><Link to="/collections">BỘ SƯU TẬP</Link></li>
          <li><Link to="/lookbook">LOOKBOOK</Link></li>
        </ul>
      </nav>
      {/* Mobile drawer */}
      <div
        className={`mobile-drawer-overlay ${mobileOpen ? 'open' : ''}`}
        onClick={() => setMobileOpen(false)}
        aria-hidden={!mobileOpen}
      />
      <aside
        className={`mobile-drawer ${mobileOpen ? 'open' : ''}`}
        role="dialog"
        aria-modal="true"
        aria-label="Menu di động"
      >
        <div className="mobile-drawer-head">
          <strong>Danh mục</strong>
          <button
            type="button"
            className="mobile-drawer-close"
            aria-label="Đóng menu"
            onClick={() => setMobileOpen(false)}
          >×</button>
        </div>
        <nav className="mobile-drawer-nav">
          <Link to="/kids" onClick={() => setMobileOpen(false)}>Tất cả thời trang trẻ em</Link>
          {PRODUCT_MENU_TAXONOMY.treem.groups.map((group) => (
            <details key={group.label}>
              <summary>{group.label}</summary>
              {group.children.map((name) => <Link key={name} to={kidCategoryLink(group.kind, name)} onClick={() => setMobileOpen(false)}>{name}</Link>)}
            </details>
          ))}
          <Link to="/new-in" onClick={() => setMobileOpen(false)}>Hàng mới</Link>
          <Link to="/sale" onClick={() => setMobileOpen(false)}>Khuyến mãi</Link>
          <Link to="/bestseller" onClick={() => setMobileOpen(false)}>Bán chạy</Link>
          <Link to="/collections" onClick={() => setMobileOpen(false)}>Bộ sưu tập</Link>
          <Link to="/lookbook" onClick={() => setMobileOpen(false)}>Lookbook</Link>
          <hr />
          {user ? (
            <>
              <Link to="/account" onClick={() => setMobileOpen(false)}>Tài khoản</Link>
              <Link to="/orders" onClick={() => setMobileOpen(false)}>Đơn hàng của tôi</Link>
              <Link to="/wishlist" onClick={() => setMobileOpen(false)}>Yêu thích</Link>
              <Link to="/address" onClick={() => setMobileOpen(false)}>Địa chỉ</Link>
              <button
                type="button"
                onClick={() => { setMobileOpen(false); logout(); navigate('/'); }}
                className="mobile-drawer-logout"
              >Đăng xuất</button>
            </>
          ) : (
            <>
              <Link to="/login" onClick={() => setMobileOpen(false)}>Đăng nhập</Link>
              <Link to="/login?tab=register" onClick={() => setMobileOpen(false)}>Đăng ký</Link>
            </>
          )}
          {isAdmin && (
            <Link to="/admin/dashboard" onClick={() => setMobileOpen(false)}>Trang quản trị</Link>
          )}
        </nav>
      </aside>
    </header>
  );
}

function kidCategoryLink(kind: string, value: string) {
  return '/products?' + new URLSearchParams({ [kind === 'age' ? 'ageGroup' : 'category']: value }).toString();
}

function KidsCatalogDropdown() {
  return (
    <div className="mega-dropdown">
      <div className="mega-dropdown-content">
        <div className="mega-columns">
          {PRODUCT_MENU_TAXONOMY.treem.groups.map((group) => (
            <div className="mega-column" key={group.label}>
              <h4>{group.label}</h4>
              <ul>{group.children.map((name) => (
                <li key={name}><Link to={kidCategoryLink(group.kind, name)}>{name}</Link></li>
              ))}</ul>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}
