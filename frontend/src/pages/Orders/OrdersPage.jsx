import DashboardLayout from '../../components/layout/DashboardLayout';

export default function OrdersPage() {
  return (
    <DashboardLayout title="Orders">
      <div className="card" style={{ padding: '1.5rem' }}>
        <p className="card-meta">
          No orders yet. Order history will appear here once connected to `/api/v1/orders`.
        </p>
      </div>
    </DashboardLayout>
  );
}
