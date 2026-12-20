import { Link, Navigate, useLocation } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function ProtectedRoute({ children, allowedRoles = [] }) {
  const { isAuthenticated, loading, hasAnyRole } = useAuth();
  const location = useLocation();

  if (loading) {
    return (
      <section className="section container">
        <p className="card-meta">Checking authentication...</p>
      </section>
    );
  }

  if (!isAuthenticated) {
    return <Navigate to="/login" state={{ from: location }} replace />;
  }

  if (!hasAnyRole(allowedRoles)) {
    return (
      <section className="section container">
        <div className="form-card" style={{ textAlign: 'center' }}>
          <h1 style={{ marginBottom: '0.5rem' }}>Access Denied</h1>
          <p className="card-meta" style={{ marginBottom: '1.25rem' }}>
            You do not have permission to view this page.
          </p>
          <Link to="/" className="btn btn-primary">
            Back to Home
          </Link>
        </div>
      </section>
    );
  }

  return children;
}
