import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import { useCart } from '../../context/CartContext';
import { orderService } from '../../services/orderService';

export default function CartPage() {
  const { isAuthenticated } = useAuth();
  const { items, totalPrice, loading, error, updateQuantity, removeItem, clearCart, refreshCart } = useCart();
  const navigate = useNavigate();

  const [shippingAddress, setShippingAddress] = useState('');
  const [actionError, setActionError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  if (!isAuthenticated) {
    return (
      <section className="section container">
        <div className="form-card" style={{ textAlign: 'center' }}>
          <h1 style={{ marginBottom: '0.5rem' }}>Shopping Cart</h1>
          <p className="card-meta" style={{ marginBottom: '1.25rem' }}>
            Please sign in to view and manage your personal shopping cart.
          </p>
          <Link to="/login" className="btn btn-primary">
            Sign in
          </Link>
        </div>
      </section>
    );
  }

  const handleQuantityChange = async (itemId, nextQty) => {
    if (nextQty < 1) return;
    setActionError('');
    try {
      await updateQuantity(itemId, nextQty);
    } catch (err) {
      setActionError(err.response?.data?.message || 'Unable to update item quantity.');
    }
  };

  const handleRemove = async (itemId) => {
    setActionError('');
    try {
      await removeItem(itemId);
    } catch (err) {
      setActionError(err.response?.data?.message || 'Unable to remove item.');
    }
  };

  const handleClear = async () => {
    setActionError('');
    try {
      await clearCart();
    } catch (err) {
      setActionError(err.response?.data?.message || 'Unable to clear cart.');
    }
  };

  const handleCheckout = async (e) => {
    e.preventDefault();
    setActionError('');

    if (!shippingAddress.trim()) {
      setActionError('Please enter a shipping address before creating your order.');
      return;
    }

    setSubmitting(true);
    try {
      const res = await orderService.create(shippingAddress.trim());
      const createdOrder = res.data?.data;
      await refreshCart();
      navigate(`/orders/${createdOrder.id}/confirmation`, { state: { order: createdOrder } });
    } catch (err) {
      setActionError(err.response?.data?.message || 'Unable to create order. Please check product availability.');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <section className="section container">
      <h1 style={{ marginBottom: '1rem' }}>Shopping Cart</h1>

      {(error || actionError) && (
        <p
          style={{
            background: '#fee2e2',
            color: '#991b1b',
            padding: '0.65rem 0.9rem',
            borderRadius: '8px',
            marginBottom: '1rem',
          }}
        >
          {actionError || error}
        </p>
      )}

      {loading && <p className="card-meta">Loading your cart...</p>}

      {!loading && items.length === 0 && (
        <div className="card" style={{ padding: '1.5rem' }}>
          <p className="card-meta" style={{ marginBottom: '1rem' }}>
            Your cart is currently empty.
          </p>
          <Link to="/products" className="btn btn-primary" style={{ width: 'fit-content' }}>
            Browse products
          </Link>
        </div>
      )}

      {!loading && items.length > 0 && (
        <div className="card" style={{ padding: '1.5rem' }}>
          {items.map((item) => (
            <div
              key={item.id}
              style={{
                display: 'flex',
                flexWrap: 'wrap',
                justifyContent: 'space-between',
                alignItems: 'center',
                gap: '1rem',
                padding: '0.9rem 0',
                borderBottom: '1px solid var(--color-border)',
              }}
            >
              <div>
                <Link to={`/products/${item.productId}`}>
                  <strong>{item.productTitle}</strong>
                </Link>
                <p className="card-meta">
                  {item.shopName} &middot; Unit: &euro;{Number(item.unitPrice).toFixed(2)} &middot; Stock: {item.availableStock}
                </p>
              </div>

              <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
                <button
                  type="button"
                  className="btn btn-outline"
                  onClick={() => handleQuantityChange(item.id, item.quantity - 1)}
                  disabled={item.quantity <= 1}
                  aria-label="Decrease quantity"
                >
                  -
                </button>
                <span style={{ minWidth: '24px', textAlign: 'center', fontWeight: 600 }}>
                  {item.quantity}
                </span>
                <button
                  type="button"
                  className="btn btn-outline"
                  onClick={() => handleQuantityChange(item.id, item.quantity + 1)}
                  disabled={item.quantity >= item.availableStock}
                  aria-label="Increase quantity"
                >
                  +
                </button>
                <span className="price" style={{ minWidth: '90px', textAlign: 'right' }}>
                  &euro;{Number(item.subtotal).toFixed(2)}
                </span>
                <button type="button" className="btn btn-outline" onClick={() => handleRemove(item.id)}>
                  Remove
                </button>
              </div>
            </div>
          ))}

          <div
            style={{
              display: 'flex',
              justifyContent: 'space-between',
              alignItems: 'center',
              marginTop: '1.25rem',
              marginBottom: '1.5rem',
            }}
          >
            <button type="button" className="btn btn-outline" onClick={handleClear}>
              Clear cart
            </button>
            <strong style={{ fontSize: '1.25rem' }}>
              Total: &euro;{Number(totalPrice).toFixed(2)}
            </strong>
          </div>

          <form onSubmit={handleCheckout} style={{ borderTop: '1px solid var(--color-border)', paddingTop: '1.25rem' }}>
            <div className="form-group">
              <label htmlFor="shippingAddress">Shipping address</label>
              <input
                id="shippingAddress"
                type="text"
                placeholder="123 Market Street, 75001 Paris, France"
                value={shippingAddress}
                onChange={(e) => setShippingAddress(e.target.value)}
                required
              />
            </div>
            <p className="card-meta" style={{ marginBottom: '1rem' }}>
              Creating an order reserves your checkout summary in <strong>PENDING_PAYMENT</strong> status.
              Stock is only decremented after verified Stripe webhook payment confirmation.
            </p>
            <button type="submit" className="btn btn-primary" disabled={submitting}>
              {submitting ? 'Creating order...' : 'Validate cart & create order'}
            </button>
          </form>
        </div>
      )}
    </section>
  );
}
