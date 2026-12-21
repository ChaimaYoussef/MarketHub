import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import DashboardLayout from '../../components/layout/DashboardLayout';
import { orderService } from '../../services/orderService';

const STATUS_STYLES = {
  PENDING_PAYMENT: { background: '#fef3c7', color: '#92400e' },
  PAID: { background: '#dcfce7', color: '#166534' },
  CANCELLED: { background: '#fee2e2', color: '#991b1b' },
};

export default function OrderDetailPage() {
  const { id } = useParams();
  const [order, setOrder] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [cancelling, setCancelling] = useState(false);

  const loadOrder = () => {
    setLoading(true);
    setError('');
    orderService
      .getById(id)
      .then((res) => setOrder(res.data?.data || null))
      .catch((err) => setError(err.response?.data?.message || 'Unable to load order details.'))
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    loadOrder();
  }, [id]);

  const handleCancel = async () => {
    setError('');
    setCancelling(true);
    try {
      const res = await orderService.cancel(order.id, 'Cancelled by customer');
      setOrder(res.data?.data);
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to cancel this order.');
    } finally {
      setCancelling(false);
    }
  };

  return (
    <DashboardLayout title={order ? `Order ${order.orderNumber}` : 'Order Details'}>
      <Link to="/orders" className="card-meta" style={{ display: 'inline-block', marginBottom: '1rem' }}>
        &larr; Back to orders
      </Link>

      {error && (
        <p style={{ color: '#991b1b', marginBottom: '1rem' }}>{error}</p>
      )}

      {loading && <p className="card-meta">Loading order...</p>}

      {!loading && order && (
        <div className="card" style={{ padding: '1.5rem' }}>
          <div
            style={{
              display: 'flex',
              flexWrap: 'wrap',
              justifyContent: 'space-between',
              alignItems: 'center',
              gap: '0.75rem',
              marginBottom: '1.25rem',
            }}
          >
            <div>
              <span className="badge" style={STATUS_STYLES[order.status] || {}}>
                {order.status}
              </span>
              <p className="card-meta" style={{ marginTop: '0.35rem' }}>
                Placed on {new Date(order.createdAt).toLocaleString()}
              </p>
            </div>
            <span className="price" style={{ fontSize: '1.35rem' }}>
              &euro;{Number(order.totalAmount).toFixed(2)} {order.currency}
            </span>
          </div>

          <p style={{ marginBottom: '0.5rem' }}>
            <strong>Shipping address:</strong> {order.shippingAddress}
          </p>
          {order.externalPaymentId && (
            <p className="card-meta" style={{ marginBottom: '0.5rem' }}>
              Payment reference: {order.externalPaymentId}
            </p>
          )}
          {order.paymentFailureReason && (
            <p style={{ color: '#991b1b', marginBottom: '0.5rem' }}>
              <strong>Last payment error:</strong> {order.paymentFailureReason}
            </p>
          )}
          {order.cancellationReason && (
            <p className="card-meta" style={{ marginBottom: '0.5rem' }}>
              Cancellation reason: {order.cancellationReason}
            </p>
          )}

          <h3 style={{ margin: '1.25rem 0 0.75rem' }}>Items</h3>
          {(order.items || []).map((item) => (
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
                <strong>{item.productTitle}</strong>
                <p className="card-meta">
                  {item.shopName} &middot; Qty: {item.quantity} &times; &euro;{Number(item.unitPrice).toFixed(2)}
                </p>
              </div>
              <span className="price">&euro;{Number(item.subtotal).toFixed(2)}</span>
            </div>
          ))}

          {order.status === 'PENDING_PAYMENT' && (
            <div style={{ marginTop: '1.25rem', display: 'flex', flexWrap: 'wrap', gap: '0.75rem', alignItems: 'center' }}>
              <span className="card-meta">
                Awaiting verified Stripe webhook payment confirmation.
              </span>
              <button
                type="button"
                className="btn btn-outline"
                onClick={handleCancel}
                disabled={cancelling}
              >
                {cancelling ? 'Cancelling...' : 'Cancel order'}
              </button>
            </div>
          )}
        </div>
      )}
    </DashboardLayout>
  );
}
