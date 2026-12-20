export default function Footer() {
  return (
    <footer className="footer">
      <div className="container footer-inner">
        <div>
          <h3 style={{ color: '#fff', marginBottom: '0.4rem' }}>MarketHub</h3>
          <p style={{ fontSize: '0.9rem', maxWidth: '340px' }}>
            Hybrid B2C Marketplace &amp; C2C Rental Platform built with Spring Boot, React, and PostgreSQL.
          </p>
        </div>
        <div style={{ fontSize: '0.85rem' }}>
          <p>&copy; {new Date().getFullYear()} MarketHub Engineering Team</p>
          <p style={{ marginTop: '0.3rem', color: '#94a3b8' }}>Foundation Release v0.1.0</p>
        </div>
      </div>
    </footer>
  );
}
