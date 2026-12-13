import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import Seo from '../components/Seo';
import ProductCard from '../components/product/ProductCard';
import { productApi, publicBannerApi, type PublicBannerDTO } from '../services/api';
import type { Product } from '../types';

const categoryLinks = [
  ['Áo bé trai', 'Áo bé trai'], ['Áo bé gái', 'Áo bé gái'],
  ['Đồ sơ sinh', 'Đồ sơ sinh'], ['Giày thể thao', 'Giày thể thao'],
];
function safeCatalogLink(link?: string) {
  if (!link || !/^\/(products(?:\?|$)|product\/\d+$|kids(?:\?|$)|sale$|new-in$|bestseller$)/.test(link)) return '/products';
  return link;
}
export default function Home() {
  const [banners, setBanners] = useState<PublicBannerDTO[]>([]);
  const [items, setItems] = useState<Product[]>([]);
  const [sales, setSales] = useState<Product[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(false);
  useEffect(() => {
    let active = true;
    void Promise.all([productApi.getAll({ pageSize: 8, sortBy: 'newest', isNew: true }), productApi.getAll({ pageSize: 8, isSale: true }), publicBannerApi.getActive('homepage')]).then(([p, s, b]) => {
      if (!active) return;
      setItems(p.success && p.data ? p.data.products : []);
      setSales(s.success && s.data ? s.data.products : []);
      setBanners(b.success && b.data ? b.data.filter(x => x.image).slice(0, 1) : []);
      setError(!p.success);
    }).catch(() => { if (active) setError(true); }).finally(() => { if (active) setLoading(false); });
    return () => { active = false; };
  }, []);
  const banner = banners[0];
  return <div className="home-page">
    <Seo title="KidStyle - Thời trang trẻ em" description="Quần áo, giày dép và phụ kiện trẻ em." canonical="/" />
    <section style={{ margin: '0 auto', maxWidth: 1440, padding: '16px 20px' }}>
      <Link to={safeCatalogLink(banner?.link)}><img src={banner?.image || '/kidstyle-catalog.svg'} alt={banner?.title || 'Thời trang cho bé'} onError={(event) => { const img = event.currentTarget; if (!img.src.endsWith('/kidstyle-catalog.svg')) img.src = '/kidstyle-catalog.svg'; }} style={{ display: 'block', width: '100%', maxHeight: 480, objectFit: 'cover', borderRadius: 12 }} /></Link>
    </section>
    <section style={{ maxWidth: 1200, margin: '0 auto', padding: '24px 20px' }}>
      <h2>Danh mục sản phẩm</h2>
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(140px, 1fr))', gap: 12, marginTop: 16 }}>
        {categoryLinks.map(([label, category]) => <Link key={label} to={'/products?category=' + encodeURIComponent(category)} style={{ padding: '24px 16px', background: '#f8eee8', borderRadius: 10, textAlign: 'center', fontWeight: 600, color: '#713f33' }}>{label}</Link>)}
      </div>
    </section>
    {([{ label: 'Sản phẩm mới', products: items, to: '/products?isNew=true' }, { label: 'Sản phẩm giảm giá', products: sales, to: '/products?isSale=true' }]).map(section => <section key={section.label} className="products-section" style={{ maxWidth: 1280, margin: '0 auto', padding: '24px 20px' }}>
      <div className="section-header"><h2>{section.label}</h2></div>
      {loading ? <p>Đang tải sản phẩm...</p> : error ? <p>Chưa tải được danh sách sản phẩm. Vui lòng thử lại.</p> : section.products.length ? <div className="products-grid">{section.products.map(product => <ProductCard key={product.id} product={product} />)}</div> : <p style={{ textAlign: 'center', padding: 24 }}>Chưa có sản phẩm trong danh mục này.</p>}
      <div style={{ textAlign: 'center', padding: 20 }}><Link className="btn-view-all" to={section.to}>Xem tất cả</Link></div>
    </section>)}
  </div>;
}
