import { useCart } from '../../context/CartContext';

export default function CartPage() {
  const { items, removeItem, clearCart, totalPrice } = useCart();

  return (
    <section className="section container">
      <h1 style={{ marginBottom: '1rem' }}>Shopping Cart</h1>
      {items.length === 0 ? (
        <p className="card-meta">Your cart is currently empty.</p>
      ) : (
        <div className="card" style={{ padding: '1.25rem' }}>
          {items.map((item) => (
            <div
              key={item.id}
              style={{
                display: 'flex',
                justifyContent: 'space-between',
                alignItems: 'center',
                padding: '0.75rem 0',
                borderBottom: '1px solid var(--color-border)',
              }}
            >
              <div>
                <strong>{item.title}</strong>
                <p className="card-meta">Qty: {item.quantity}</p>
              </div>
              <div style={{ display: 'flex', alignItems: 'center', gap: '1rem' }}>
                <span className="price">&euro;{(item.price * item.quantity).toFixed(2)}</span>
                <button className="btn btn-outline" onClick={() => removeItem(item.id)}>
                  Remove
                </button>
              </div>
            </div>
          ))}
          <div style={{ display: 'flex', justifyContent: 'space-between', marginTop: '1.25rem' }}>
            <strong>Total: &euro;{totalPrice.toFixed(2)}</strong>
            <button className="btn btn-outline" onClick={clearCart}>Clear cart</button>
          </div>
        </div>
      )}
    </section>
  );
}
