import { useEffect, useState } from 'react';
import { shopService } from '../../services/shopService';

export default function ShopsPage() {
  const [shops, setShops] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    shopService
      .getAll()
      .then((res) => setShops(res.data?.data || []))
      .catch(() => setError('Could not load shops from the API.'))
      .finally(() => setLoading(false));
  }, []);

  return (
    <section className="section container">
      <h1 style={{ marginBottom: '1rem' }}>Partner Shops</h1>
      {loading && <p className="card-meta">Loading shops...</p>}
      {error && <p style={{ color: '#991b1b' }}>{error}</p>}
      {!loading && !error && shops.length === 0 && (
        <p className="card-meta">No shops available yet.</p>
      )}
      <div className="grid">
        {shops.map((shop) => (
          <article key={shop.id} className="card" style={{ padding: '1.25rem' }}>
            <h3>{shop.name}</h3>
            <p className="card-meta">Owner: {shop.ownerName}</p>
            <p style={{ marginTop: '0.5rem', fontSize: '0.9rem' }}>
              {shop.description || 'Verified B2C partner shop.'}
            </p>
          </article>
        ))}
      </div>
    </section>
  );
}
