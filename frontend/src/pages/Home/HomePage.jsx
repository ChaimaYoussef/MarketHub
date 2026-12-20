import { useState } from 'react';
import { Link } from 'react-router-dom';
import ProductCard from '../../components/common/ProductCard';
import RentalCard from '../../components/common/RentalCard';
import { DEMO_CATEGORIES, DEMO_PRODUCTS, DEMO_RENTALS } from '../../utils/demoData';

export default function HomePage() {
  const [query, setQuery] = useState('');

  const filteredProducts = DEMO_PRODUCTS.filter((p) =>
    p.title.toLowerCase().includes(query.toLowerCase())
  );

  return (
    <>
      <section className="hero">
        <div className="container">
          <h1>Buy from trusted shops.<br />Rent from your community.</h1>
          <p>
            MarketHub brings B2C e-commerce and C2C peer-to-peer rentals together in one modern,
            secure platform with electronic contracts.
          </p>
          <form className="search-bar" onSubmit={(e) => e.preventDefault()}>
            <input
              type="search"
              placeholder="Search products, shops, or objects to rent..."
              value={query}
              onChange={(e) => setQuery(e.target.value)}
            />
            <button type="submit" className="btn btn-primary">Search</button>
          </form>
        </div>
      </section>

      <section className="section container">
        <div className="section-header">
          <h2>Browse Categories</h2>
        </div>
        <div className="categories-grid">
          {DEMO_CATEGORIES.map((category) => (
            <div key={category.id} className="category-pill">
              <div style={{ fontSize: '1.6rem', marginBottom: '0.35rem' }}>{category.icon}</div>
              {category.name}
            </div>
          ))}
        </div>
      </section>

      <section className="section container">
        <div className="section-header">
          <h2>Featured Products</h2>
          <Link to="/products" className="btn btn-outline">View all</Link>
        </div>
        <div className="grid">
          {filteredProducts.map((product) => (
            <ProductCard key={product.id} product={product} />
          ))}
        </div>
      </section>

      <section className="section container">
        <div className="section-header">
          <h2>Popular Rental Objects</h2>
          <Link to="/rentals" className="btn btn-outline">Explore rentals</Link>
        </div>
        <div className="grid">
          {DEMO_RENTALS.map((rental) => (
            <RentalCard key={rental.id} rental={rental} />
          ))}
        </div>
      </section>
    </>
  );
}
