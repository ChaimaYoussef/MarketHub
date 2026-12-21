import { Link, NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import { useCart } from '../../context/CartContext';

export default function Navbar() {
  const { user, isAuthenticated, logout } = useAuth();
  const { totalCount } = useCart();
  const navigate = useNavigate();

  const handleLogout = async () => {
    await logout();
    navigate('/');
  };

  return (
    <>
      <div className="demo-banner">
        Preview Mode — Homepage displays demonstration data while Auth, Marketplace, Cart, and Orders use the live REST API.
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
            {isAuthenticated ? (
              <>
                <span className="badge" title={(user.roles || []).join(', ')}>
                  {user.firstName} ({(user.roles || [])[0] || 'USER'})
                </span>
                <button className="btn btn-outline" onClick={handleLogout}>
                  Logout
                </button>
              </>
            ) : (
              <Link to="/login" className="btn btn-primary">
                Sign in
              </Link>
            )}
          </div>
        </div>
      </header>
    </>
  );
}
