import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { productService } from '../../services/productService';
import { useCart } from '../../context/CartContext';
import { useAuth } from '../../context/AuthContext';

export default function ProductDetailPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { addItem } = useCart();
  const { isAuthenticated } = useAuth();
  const [product, setProduct] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [cartMessage, setCartMessage] = useState('');
  const [cartError, setCartError] = useState('');

  const handleAddToCart = async () => {
    setCartMessage('');
    setCartError('');
    if (!isAuthenticated) {
      navigate('/login');
      return;
    }
    try {
      await addItem(product.id, 1);
      setCartMessage('Added to your shopping cart.');
    } catch (err) {
      setCartError(err.response?.data?.message || 'Unable to add item to cart.');
    }
  };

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
            onClick={handleAddToCart}
            disabled={product.stockQuantity < 1}
          >
            {product.stockQuantity < 1 ? 'Out of stock' : 'Add to cart'}
          </button>
        </div>
        {cartMessage && <p style={{ color: '#166534', marginTop: '0.75rem' }}>{cartMessage}</p>}
        {cartError && <p style={{ color: '#991b1b', marginTop: '0.75rem' }}>{cartError}</p>}
      </div>
    </section>
  );
}
