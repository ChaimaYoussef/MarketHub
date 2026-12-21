import { createContext, useCallback, useContext, useEffect, useState } from 'react';
import { cartService } from '../services/cartService';
import { useAuth } from './AuthContext';

const CartContext = createContext(null);

export function CartProvider({ children }) {
  const { isAuthenticated } = useAuth();
  const [items, setItems] = useState([]);
  const [totalItems, setTotalItems] = useState(0);
  const [totalAmount, setTotalAmount] = useState(0);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const applyCart = (cart) => {
    setItems(cart?.items || []);
    setTotalItems(cart?.totalItems || 0);
    setTotalAmount(Number(cart?.totalAmount || 0));
  };

  const refreshCart = useCallback(async () => {
    if (!isAuthenticated) {
      applyCart(null);
      setError('');
      return;
    }
    setLoading(true);
    setError('');
    try {
      const res = await cartService.getCart();
      applyCart(res.data?.data);
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to load your shopping cart.');
    } finally {
      setLoading(false);
    }
  }, [isAuthenticated]);

  useEffect(() => {
    refreshCart();
  }, [refreshCart]);

  const addItem = async (productId, quantity = 1) => {
    const res = await cartService.addItem(productId, quantity);
    applyCart(res.data?.data);
    return res.data?.data;
  };

  const updateQuantity = async (itemId, quantity) => {
    const res = await cartService.updateItem(itemId, quantity);
    applyCart(res.data?.data);
    return res.data?.data;
  };

  const removeItem = async (itemId) => {
    const res = await cartService.removeItem(itemId);
    applyCart(res.data?.data);
    return res.data?.data;
  };

  const clearCart = async () => {
    await cartService.clearCart();
    applyCart(null);
  };

  return (
    <CartContext.Provider
      value={{
        items,
        totalCount: totalItems,
        totalPrice: totalAmount,
        loading,
        error,
        refreshCart,
        addItem,
        updateQuantity,
        removeItem,
        clearCart,
      }}
    >
      {children}
    </CartContext.Provider>
  );
}

export function useCart() {
  const context = useContext(CartContext);
  if (!context) {
    throw new Error('useCart must be used within a CartProvider');
  }
  return context;
}
