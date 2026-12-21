import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { productService } from '../../services/productService';
import { useCart } from '../../context/CartContext';

export default function ProductDetailPage() {
  const { id } = useParams();
  const { addItem } = useCart();
  const [product, setProduct] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    productService
      .getById(id)
      .then((res) => setProduct(res.data?.data || null))
      .catch(() => setError('Product not found or backend unavailable.'))
      .finally(() => setLoading(false));
  }, [id]);

  if (loading) {
    return (
      <section className="section container">
        <p className="card-meta">Loading product details...</p>
      </section>
    );
  }

  if (error || !product) {
    return (
      <section className="section container">
        <p style={{ color: '#991b1b', marginBottom: '1rem' }}>{error || 'Product not found.'}</p>
        <Link to="/products" className="btn btn-outline">Back to products</Link>
      </section>
    );
  }

  return (
    <section className="section container">
      <Link to="/products" className="card-meta">&larr; Back to products</Link>
      <div className="card" style={{ marginTop: '1rem', padding: '2rem' }}>
        <span className="badge" style={{ width: 'fit-content' }}>{product.categoryName}</span>
        <h1 style={{ margin: '0.5rem 0' }}>{product.title}</h1>
        <p className="card-meta">Sold by {product.shopName} &middot; Stock: {product.stockQuantity}</p>
        <p style={{ margin: '1rem 0' }}>{product.description || 'No description provided.'}</p>
        <div style={{ display: 'flex', alignItems: 'center', gap: '1.25rem' }}>
          <span className="price" style={{ fontSize: '1.5rem' }}>&euro;{Number(product.price).toFixed(2)}</span>
          <button
            className="btn btn-primary"
            onClick={() => addItem({ ...product, price: Number(product.price) })}
          >
            Add to cart
          </button>
        </div>
      </div>
    </section>
  );
}
