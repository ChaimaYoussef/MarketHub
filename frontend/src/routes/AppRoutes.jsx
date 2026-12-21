import { Routes, Route } from 'react-router-dom';
import HomePage from '../pages/Home/HomePage';
import LoginPage from '../pages/Auth/LoginPage';
import RegisterPage from '../pages/Auth/RegisterPage';
import ProductsPage from '../pages/Products/ProductsPage';
import ProductDetailPage from '../pages/Products/ProductDetailPage';
import ShopsPage from '../pages/Shops/ShopsPage';
import CartPage from '../pages/Cart/CartPage';
import OrdersPage from '../pages/Orders/OrdersPage';
import OrderDetailPage from '../pages/Orders/OrderDetailPage';
import OrderConfirmationPage from '../pages/Orders/OrderConfirmationPage';
import RentalsPage from '../pages/Rentals/RentalsPage';
import DashboardPage from '../pages/Dashboard/DashboardPage';
import AdminPage from '../pages/Admin/AdminPage';
import ProtectedRoute from './ProtectedRoute';

export default function AppRoutes() {
  return (
    <Routes>
      <Route path="/" element={<HomePage />} />
      <Route path="/login" element={<LoginPage />} />
      <Route path="/register" element={<RegisterPage />} />
      <Route path="/products" element={<ProductsPage />} />
      <Route path="/products/:id" element={<ProductDetailPage />} />
      <Route path="/shops" element={<ShopsPage />} />
      <Route path="/cart" element={<CartPage />} />
      <Route path="/rentals" element={<RentalsPage />} />
      <Route
        path="/orders"
        element={
          <ProtectedRoute allowedRoles={['BUYER', 'SELLER', 'ADMIN']}>
            <OrdersPage />
          </ProtectedRoute>
        }
      />
      <Route
        path="/orders/:id"
        element={
          <ProtectedRoute allowedRoles={['BUYER', 'SELLER', 'ADMIN']}>
            <OrderDetailPage />
          </ProtectedRoute>
        }
      />
      <Route
        path="/orders/:id/confirmation"
        element={
          <ProtectedRoute allowedRoles={['BUYER', 'SELLER', 'ADMIN']}>
            <OrderConfirmationPage />
          </ProtectedRoute>
        }
      />
      <Route
        path="/dashboard"
        element={
          <ProtectedRoute>
            <DashboardPage />
          </ProtectedRoute>
        }
      />
      <Route
        path="/admin"
        element={
          <ProtectedRoute allowedRoles={['ADMIN']}>
            <AdminPage />
          </ProtectedRoute>
        }
      />
    </Routes>
  );
}
