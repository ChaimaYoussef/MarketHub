import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { productService } from '../../services/productService';
import { categoryService } from '../../services/categoryService';
import { useCart } from '../../context/CartContext';
import { useAuth } from '../../context/AuthContext';

export default function ProductsPage() {
  const { addItem } = useCart();
  const { isAuthenticated } = useAuth();
  const navigate = useNavigate();
  const [products, setProducts] = useState([]);
  const [categories, setCategories] = useState([]);
  const [keyword, setKeyword] = useState('');
  const [categoryId, setCategoryId] = useState('');
  const [minPrice, setMinPrice] = useState('');
  const [maxPrice, setMaxPrice] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [feedback, setFeedback] = useState('');

  const handleAddToCart = async (productId) => {
    setError('');
    setFeedback('');
    if (!isAuthenticated) {
      navigate('/login');
      return;
    }
    try {
      await addItem(productId, 1);
      setFeedback('Product added to your cart.');
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to add product to cart.');
    }
  };

  const loadProducts = async (params = {}) => {
    setLoading(true);
    setError('');
    try {
      const res = await productService.search({
        keyword: params.keyword || undefined,
        categoryId: params.categoryId || undefined,
        minPrice: params.minPrice || undefined,
        maxPrice: params.maxPrice || undefined,
        page: 0,
        size: 12,
      });
      setProducts(res.data?.data?.content || []);
    } catch {
      setError('Could not load products from the API. Make sure the backend is running.');
      setProducts([]);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    categoryService
      .getAll()
      .then((res) => setCategories(res.data?.data || []))
      .catch(() => setCategories([]));
    loadProducts({});
  }, []);

  const handleFilter = (e) => {
    e.preventDefault();
    loadProducts({ keyword, categoryId, minPrice, maxPrice });
  };

  return (
    <section className="section container">
      <div className="section-header">
        <h1>Marketplace Products</h1>
      </div>

      <form
        onSubmit={handleFilter}
        style={{ display: 'flex', flexWrap: 'wrap', gap: '0.75rem', marginBottom: '1.5rem' }}
      >
        <input
          type="search"
          placeholder="Search keyword..."
          value={keyword}
          onChange={(e) => setKeyword(e.target.value)}
          style={{ padding: '0.55rem 0.8rem', border: '1px solid var(--color-border)', borderRadius: '8px' }}
        />
        <select
          value={categoryId}
          onChange={(e) => setCategoryId(e.target.value)}
          style={{ padding: '0.55rem 0.8rem', border: '1px solid var(--color-border)', borderRadius: '8px' }}
        >
          <option value="">All categories</option>
          {categories.map((cat) => (
            <option key={cat.id} value={cat.id}>
              {cat.name}
            </option>
          ))}
        </select>
        <input
          type="number"
          min="0"
          placeholder="Min €"
          value={minPrice}
          onChange={(e) => setMinPrice(e.target.value)}
          style={{ width: '100px', padding: '0.55rem 0.8rem', border: '1px solid var(--color-border)', borderRadius: '8px' }}
        />
        <input
          type="number"
          min="0"
          placeholder="Max €"
          value={maxPrice}
          onChange={(e) => setMaxPrice(e.target.value)}
          style={{ width: '100px', padding: '0.55rem 0.8rem', border: '1px solid var(--color-border)', borderRadius: '8px' }}
        />
        <button type="submit" className="btn btn-primary">Filter</button>
      </form>

      {loading && <p className="card-meta">Loading products...</p>}
      {feedback && <p style={{ color: '#166534', marginBottom: '1rem' }}>{feedback}</p>}
      {error && <p style={{ color: '#991b1b', marginBottom: '1rem' }}>{error}</p>}

      {!loading && !error && products.length === 0 && (
        <p className="card-meta">No products found matching your criteria.</p>
      )}

      <div className="grid">
        {products.map((product) => (
          <article key={product.id} className="card">
            <div className="card-image">📦</div>
            <div className="card-body">
              <span className="badge">{product.categoryName}</span>
              <Link to={`/products/${product.id}`}>
                <h3 className="card-title">{product.title}</h3>
              </Link>
              <p className="card-meta">Sold by {product.shopName}</p>
              <div className="card-footer">
                <span className="price">&euro;{Number(product.price).toFixed(2)}</span>
                <button
                  className="btn btn-primary"
                  onClick={() => handleAddToCart(product.id)}
                  disabled={product.stockQuantity < 1}
                >
                  {product.stockQuantity < 1 ? 'Out of stock' : 'Add to cart'}
                </button>
              </div>
            </div>
          </article>
        ))}
      </div>
    </section>
  );
}
