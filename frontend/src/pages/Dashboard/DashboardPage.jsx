import DashboardLayout from '../../components/layout/DashboardLayout';

export default function DashboardPage() {
  return (
    <DashboardLayout title="Dashboard">
      <div className="grid">
        <div className="card" style={{ padding: '1.25rem' }}>
          <span className="badge">BUYER</span>
          <h3 style={{ marginTop: '0.5rem' }}>Orders &amp; Cart</h3>
          <p className="card-meta">Track your marketplace purchases and deliveries.</p>
        </div>
        <div className="card" style={{ padding: '1.25rem' }}>
          <span className="badge">SELLER</span>
          <h3 style={{ marginTop: '0.5rem' }}>Shop Management</h3>
          <p className="card-meta">Manage your products, inventory, and sales.</p>
        </div>
        <div className="card" style={{ padding: '1.25rem' }}>
          <span className="badge badge-rental">RENTER</span>
          <h3 style={{ marginTop: '0.5rem' }}>Rentals &amp; Contracts</h3>
          <p className="card-meta">Approve reservations and sign electronic contracts.</p>
        </div>
      </div>
    </DashboardLayout>
  );
}
