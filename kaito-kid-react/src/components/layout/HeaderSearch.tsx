import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { PiMagnifyingGlassBold } from 'react-icons/pi';

export default function HeaderSearch() {
  const [keyword, setKeyword] = useState('');
  const navigate = useNavigate();
  return <form className="header-search" role="search" onSubmit={(e) => {
    e.preventDefault();
    const q = keyword.trim();
    navigate(q ? '/products?search=' + encodeURIComponent(q) : '/products');
  }}>
    <input type="search" aria-label="Tìm kiếm sản phẩm" placeholder="Tìm áo, quần, váy cho bé..." value={keyword} onChange={e => setKeyword(e.target.value)} />
    <button type="submit" aria-label="Tìm kiếm"><PiMagnifyingGlassBold aria-hidden="true" /></button>
  </form>;
}
