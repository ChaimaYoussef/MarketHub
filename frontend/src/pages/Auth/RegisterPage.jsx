import { Link } from 'react-router-dom';

export default function RegisterPage() {
  return (
    <div className="container">
      <form className="form-card" onSubmit={(e) => e.preventDefault()}>
        <h1 style={{ marginBottom: '0.4rem' }}>Create an account</h1>
        <p className="card-meta" style={{ marginBottom: '1.5rem' }}>
          Choose your role to get started on MarketHub.
        </p>
        <div className="form-group">
          <label htmlFor="fullName">Full name</label>
          <input id="fullName" type="text" placeholder="Alex Martin" required />
        </div>
        <div className="form-group">
          <label htmlFor="email">Email</label>
          <input id="email" type="email" placeholder="alex@example.com" required />
        </div>
        <div className="form-group">
          <label htmlFor="role">Account role</label>
          <select id="role" defaultValue="BUYER">
            <option value="BUYER">Buyer</option>
            <option value="SELLER">Seller (B2C Shop)</option>
            <option value="RENTER">Renter (C2C Rentals)</option>
          </select>
        </div>
        <div className="form-group">
          <label htmlFor="password">Password</label>
          <input id="password" type="password" placeholder="Minimum 8 characters" required />
        </div>
        <button type="submit" className="btn btn-primary" style={{ width: '100%' }}>
          Register
        </button>
        <p className="card-meta" style={{ marginTop: '1rem', textAlign: 'center' }}>
          Already have an account? <Link to="/login" style={{ color: 'var(--color-primary)' }}>Sign in</Link>
        </p>
      </form>
    </div>
  );
}
