import ProductListPage from '../components/ProductListPage';

export default function NewIn() {
  return (
    <ProductListPage
      title="Hàng mới"
      subtitle="Trang phục trẻ em mới nhất tại KidStyle"
      fixedFilters={{ isNew: true }}
    />
  );
}
