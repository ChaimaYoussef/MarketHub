import { NavLink } from 'react-router-dom';

export default function DashboardLayout({ title, children }) {
  return (
    <div className="container dashboard-layout">
      <aside className="sidebar">
        <NavLink to="/dashboard" end>Overview</NavLink>
        <NavLink to="/orders">Orders</NavLink>
        <NavLink to="/rentals">My Rentals</NavLink>
        <NavLink to="/shops">Shops</NavLink>
        <NavLink to="/admin">Admin Panel</NavLink>
      </aside>
      <main>
        <h1 style={{ marginBottom: '1rem' }}>{title}</h1>
        {children}
      </main>
    </div>
  );
}
