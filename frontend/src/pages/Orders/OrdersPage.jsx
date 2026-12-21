import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import DashboardLayout from '../../components/layout/DashboardLayout';
import { useAuth } from '../../context/AuthContext';
import { orderService } from '../../services/orderService';

const STATUS_STYLES = {
  PENDING_PAYMENT: { background: '#fef3c7', color: '#92400e' },
  PAID: { background: '#dcfce7', color: '#166534' },
  CANCELLED: { background: '#fee2e2', color: '#991b1b' },
};

export default function OrdersPage() {
  const { hasAnyRole } = useAuth();
  const canViewSellerTab = hasAnyRole(['SELLER', 'ADMIN']);

  const [tab, setTab] = useState('buyer');
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    setLoading(true);
    setError('');
    const request = tab === 'seller'
      ? orderService.getSellerOrders({ page: 0, size: 20 })
      : orderService.getAll({ page: 0, size: 20 });

    request
      .then((res) => setOrders(res.data?.data?.content || []))
      .catch((err) => {
        setError(err.response?.data?.message || 'Unable to load orders.');
        setOrders([]);
      })
      .finally(() => setLoading(false));
  }, [tab]);

  return (
    <DashboardLayout title="Orders">
      {canViewSellerTab && (
        <div style={{ display: 'flex', gap: '0.5rem', marginBottom: '1rem' }}>
          <button
            type="button"
            className={`btn ${tab === 'buyer' ? 'btn-primary' : 'btn-outline'}`}
            onClick={() => setTab('buyer')}
          >
            My orders
          </button>
          <button
            type="button"
            className={`btn ${tab === 'seller' ? 'btn-primary' : 'btn-outline'}`}
            onClick={() => setTab('seller')}
          >
            Shop orders (Seller)
          </button>
        </div>
      )}

      {error && (
        <p style={{ color: '#991b1b', marginBottom: '1rem' }}>{error}</p>
      )}

      {loading && <p className="card-meta">Loading orders...</p>}

      {!loading && !error && orders.length === 0 && (
        <div className="card" style={{ padding: '1.5rem' }}>
          <p className="card-meta" style={{ marginBottom: '1rem' }}>
            {tab === 'seller'
              ? 'No orders have been placed for your shop yet.'
              : 'You have not placed any orders yet.'}
          </p>
          {tab === 'buyer' && (
            <Link to="/products" className="btn btn-primary" style={{ width: 'fit-content' }}>
              Browse products
            </Link>
          )}
        </div>
      )}

      {!loading && orders.length > 0 && (
        <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
          {orders.map((order) => (
            <article key={order.id} className="card" style={{ padding: '1.25rem' }}>
              <div
                style={{
                  display: 'flex',
                  flexWrap: 'wrap',
                  justifyContent: 'space-between',
                  alignItems: 'center',
                  gap: '0.75rem',
                }}
              >
                <div>
                  <strong>{order.orderNumber}</strong>
                  <p className="card-meta">
                    {new Date(order.createdAt).toLocaleString()} &middot; {order.items?.length || 0} item(s)
                    {tab === 'seller' ? ` · Buyer: ${order.buyerName}` : ''}
                  </p>
                </div>
                <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
                  <span className="badge" style={STATUS_STYLES[order.status] || {}}>
                    {order.status}
                  </span>
                  <span className="price">&euro;{Number(order.totalAmount).toFixed(2)}</span>
                  <Link to={`/orders/${order.id}`} className="btn btn-outline">
                    Details
                  </Link>
                </div>
              </div>
            </article>
          ))}
        </div>
      )}
    </DashboardLayout>
  );
}
