import ProductCard from '../../components/common/ProductCard';
import { DEMO_PRODUCTS } from '../../utils/demoData';

export default function ProductsPage() {
  return (
    <section className="section container">
      <div className="section-header">
        <h1>Marketplace Products</h1>
      </div>
      <div className="grid">
        {DEMO_PRODUCTS.map((product) => (
          <ProductCard key={product.id} product={product} />
        ))}
      </div>
    </section>
  );
}
