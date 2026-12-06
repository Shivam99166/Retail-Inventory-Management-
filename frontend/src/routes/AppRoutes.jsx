import { Suspense, lazy } from 'react';
import { Routes, Route, Navigate } from 'react-router-dom';

import Login from '../pages/auth/Login';
import Register from '../pages/auth/Register';
import ProtectedRoute from './ProtectedRoute';
import Loader from '../components/common/Loader';

const UserLayout = lazy(() => import('../layouts/UserLayout'));
const AdminLayout = lazy(() => import('../layouts/AdminLayout'));

// User pages (code-split)
const UserDashboard = lazy(() => import('../pages/user/Dashboard'));
const UserProducts = lazy(() => import('../pages/user/Products'));
const UserProductDetails = lazy(() => import('../pages/user/ProductDetails'));
const UserCart = lazy(() => import('../pages/user/Cart'));
const UserCheckout = lazy(() => import('../pages/user/Checkout'));
const UserOrders = lazy(() => import('../pages/user/Orders'));
const UserOrderDetails = lazy(() => import('../pages/user/OrderDetails'));
const UserProfile = lazy(() => import('../pages/user/Profile'));

// Admin pages (code-split so customer/login bundles avoid Recharts & admin modules)
const AdminDashboard = lazy(() => import('../pages/admin/Dashboard'));
const AdminProducts = lazy(() => import('../pages/admin/Products'));
const AdminInventory = lazy(() => import('../pages/admin/Inventory'));
const AdminWarehouses = lazy(() => import('../pages/admin/Warehouses'));
const AdminSuppliers = lazy(() => import('../pages/admin/Suppliers'));
const AdminPurchaseOrders = lazy(() => import('../pages/admin/PurchaseOrders'));
const AdminOrders = lazy(() => import('../pages/admin/Orders'));
const AdminStockTransfers = lazy(() => import('../pages/admin/StockTransfers'));
const AdminStockTransactions = lazy(() => import('../pages/admin/StockTransactions'));
const AdminReports = lazy(() => import('../pages/admin/Reports'));

const PageLoader = () => (
  <div className="page-container flex justify-center mt-3xl">
    <Loader text="Loading page..." />
  </div>
);

function AppRoutes() {
  return (
    <Suspense fallback={<PageLoader />}>
      <Routes>
        {/* Public routes */}
        <Route path="/" element={<Navigate to="/login" replace />} />
        <Route path="/login" element={<Login />} />
        <Route path="/register" element={<Register />} />

        {/* User protected routes */}
        <Route
          path="/user/*"
          element={
            <ProtectedRoute role="USER">
              <UserLayout />
            </ProtectedRoute>
          }
        >
          <Route path="dashboard" element={<UserDashboard />} />
          <Route path="products" element={<UserProducts />} />
          <Route path="products/:id" element={<UserProductDetails />} />
          <Route path="cart" element={<UserCart />} />
          <Route path="checkout" element={<UserCheckout />} />
          <Route path="orders" element={<UserOrders />} />
          <Route path="orders/:id" element={<UserOrderDetails />} />
          <Route path="profile" element={<UserProfile />} />
        </Route>

        {/* Admin protected routes */}
        <Route
          path="/admin/*"
          element={
            <ProtectedRoute role="ADMIN">
              <AdminLayout />
            </ProtectedRoute>
          }
        >
          <Route path="dashboard" element={<AdminDashboard />} />
          <Route path="products" element={<AdminProducts />} />
          <Route path="inventory" element={<AdminInventory />} />
          <Route path="warehouses" element={<AdminWarehouses />} />
          <Route path="suppliers" element={<AdminSuppliers />} />
          <Route path="purchase-orders" element={<AdminPurchaseOrders />} />
          <Route path="orders" element={<AdminOrders />} />
          <Route path="stock-transfers" element={<AdminStockTransfers />} />
          <Route path="stock-transactions" element={<AdminStockTransactions />} />
          <Route path="reports" element={<AdminReports />} />
        </Route>

        {/* Fallback for undefined routes */}
        <Route path="*" element={<Navigate to="/login" replace />} />
      </Routes>
    </Suspense>
  );
}

export default AppRoutes;
