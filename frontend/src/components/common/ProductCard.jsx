import { useCart } from '../../context/CartContext';

export default function ProductCard({ product }) {
  const { addItem } = useCart();

  return (
    <article className="card">
      <div className="card-image">{product.icon}</div>
      <div className="card-body">
        <span className="badge">{product.category}</span>
        <h3 className="card-title">{product.title}</h3>
        <p className="card-meta">Sold by {product.shop}</p>
        <div className="card-footer">
          <span className="price">&euro;{product.price.toFixed(2)}</span>
          <button className="btn btn-primary" onClick={() => addItem(product)}>
            Add to cart
          </button>
        </div>
      </div>
    </article>
  );
}
