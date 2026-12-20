import { Link, NavLink } from 'react-router-dom';
import { useCart } from '../../context/CartContext';

export default function Navbar() {
  const { totalCount } = useCart();

  return (
    <>
      <div className="demo-banner">
        Preview Mode — Displaying demonstration data (backend API integration coming next).
      </div>
      <header className="navbar">
        <div className="container navbar-inner">
          <Link to="/" className="brand">
            Market<span>Hub</span>
          </Link>

          <nav className="nav-links">
            <NavLink to="/">Home</NavLink>
            <NavLink to="/products">Products</NavLink>
            <NavLink to="/shops">Shops</NavLink>
            <NavLink to="/rentals">Rentals</NavLink>
            <NavLink to="/dashboard">Dashboard</NavLink>
          </nav>

          <div className="nav-actions">
            <Link to="/cart" className="btn btn-outline">
              Cart ({totalCount})
            </Link>
            <Link to="/login" className="btn btn-primary">
              Sign in
            </Link>
          </div>
        </div>
      </header>
    </>
  );
}
