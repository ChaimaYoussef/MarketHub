import { Link } from 'react-router-dom';

export default function LoginPage() {
  return (
    <div className="container">
      <form className="form-card" onSubmit={(e) => e.preventDefault()}>
        <h1 style={{ marginBottom: '0.4rem' }}>Sign in to MarketHub</h1>
        <p className="card-meta" style={{ marginBottom: '1.5rem' }}>
          Authentication API integration will be connected in the auth sprint.
        </p>
        <div className="form-group">
          <label htmlFor="email">Email</label>
          <input id="email" type="email" placeholder="you@example.com" required />
        </div>
        <div className="form-group">
          <label htmlFor="password">Password</label>
          <input id="password" type="password" placeholder="••••••••" required />
        </div>
        <button type="submit" className="btn btn-primary" style={{ width: '100%' }}>
          Sign in
        </button>
        <p className="card-meta" style={{ marginTop: '1rem', textAlign: 'center' }}>
          New here? <Link to="/register" style={{ color: 'var(--color-primary)' }}>Create an account</Link>
        </p>
      </form>
    </div>
  );
}
