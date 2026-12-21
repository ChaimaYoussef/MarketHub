import { useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import { useCart } from '../../context/CartContext';

export default function ProductCard({ product }) {
  const { addItem } = useCart();
  const { isAuthenticated } = useAuth();
  const navigate = useNavigate();

  const handleAdd = async () => {
    if (!isAuthenticated) {
      navigate('/login');
      return;
    }
    try {
      await addItem(product.id, 1);
    } catch {
      navigate('/products');
    }
  };

  return (
    <article className="card">
      <div className="card-image">{product.icon}</div>
      <div className="card-body">
        <span className="badge">{product.category}</span>
        <h3 className="card-title">{product.title}</h3>
        <p className="card-meta">Sold by {product.shop}</p>
        <div className="card-footer">
          <span className="price">&euro;{product.price.toFixed(2)}</span>
          <button className="btn btn-primary" onClick={handleAdd}>
            Add to cart
          </button>
        </div>
      </div>
    </article>
  );
}
