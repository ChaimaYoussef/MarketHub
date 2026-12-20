import DashboardLayout from '../../components/layout/DashboardLayout';

export default function AdminPage() {
  return (
    <DashboardLayout title="Admin Panel">
      <div className="card" style={{ padding: '1.5rem' }}>
        <p className="card-meta">
          Administrator overview for users, shops, listings, and platform moderation.
        </p>
      </div>
    </DashboardLayout>
  );
}
