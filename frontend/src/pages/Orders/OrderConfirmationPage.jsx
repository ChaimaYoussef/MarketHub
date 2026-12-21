import { useEffect, useState } from 'react';
import { Link, useLocation, useParams } from 'react-router-dom';
import { orderService } from '../../services/orderService';

export default function OrderConfirmationPage() {
  const { id } = useParams();
  const location = useLocation();
  const [order, setOrder] = useState(location.state?.order || null);
  const [loading, setLoading] = useState(!location.state?.order);
  const [error, setError] = useState('');

  useEffect(() => {
    if (order) return;
    orderService
      .getById(id)
      .then((res) => setOrder(res.data?.data || null))
      .catch((err) => setError(err.response?.data?.message || 'Unable to load order confirmation.'))
      .finally(() => setLoading(false));
  }, [id, order]);

  if (loading) {
    return (
      <section className="section container">
        <p className="card-meta">Loading order confirmation...</p>
      </section>
    );
  }

  if (error || !order) {
    return (
      <section className="section container">
        <p style={{ color: '#991b1b', marginBottom: '1rem' }}>{error || 'Order not found.'}</p>
        <Link to="/orders" className="btn btn-outline">Go to my orders</Link>
      </section>
    );
  }

  return (
    <section className="section container">
      <div className="card" style={{ maxWidth: '680px', margin: '0 auto', padding: '2rem' }}>
        <span className="badge" style={{ width: 'fit-content', marginBottom: '0.75rem' }}>
          {order.status}
        </span>
        <h1 style={{ marginBottom: '0.4rem' }}>Order created — awaiting payment</h1>
        <p className="card-meta" style={{ marginBottom: '1.25rem' }}>
          Order reference: <strong>{order.orderNumber}</strong>
        </p>

        <div
          style={{
            background: '#fef3c7',
            color: '#92400e',
            border: '1px solid #fde68a',
            borderRadius: '8px',
            padding: '0.85rem 1rem',
            marginBottom: '1.5rem',
            fontSize: '0.92rem',
          }}
        >
          Your order has been saved with status <strong>PENDING_PAYMENT</strong>. Payment confirmation
          and stock deduction will occur automatically once the <strong>Stripe Sandbox</strong> integration
          receives a verified webhook event.
        </div>

        <p style={{ marginBottom: '0.5rem' }}>
          <strong>Shipping address:</strong> {order.shippingAddress}
        </p>
        <p style={{ marginBottom: '1.25rem' }}>
          <strong>Total amount:</strong> &euro;{Number(order.totalAmount).toFixed(2)} {order.currency}
        </p>

        <div style={{ display: 'flex', flexWrap: 'wrap', gap: '0.75rem' }}>
          <Link to={`/orders/${order.id}`} className="btn btn-primary">
            View order details
          </Link>
          <Link to="/orders" className="btn btn-outline">
            My orders
          </Link>
          <Link to="/products" className="btn btn-outline">
            Continue shopping
          </Link>
        </div>
      </div>
    </section>
  );
}
