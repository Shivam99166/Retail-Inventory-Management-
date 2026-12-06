import { useContext, useState, useEffect, useMemo } from 'react';
import { Link } from 'react-router-dom';
import useAuth from '../../hooks/useAuth';
import { CartContext } from '../../context/CartContext';
import orderService from '../../services/orderService';
import productService from '../../services/productService';
import StatCard from '../../components/admin/StatCard';
import StatusBadge from '../../components/common/StatusBadge';
import Button from '../../components/common/Button';
import { PackageSearch, ShoppingBag, Clock, ArrowRight, RefreshCw } from 'lucide-react';

function Dashboard() {
  const { user } = useAuth();
  const { cartCount } = useContext(CartContext);

  const [orders, setOrders] = useState([]);
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [isSlowLoad, setIsSlowLoad] = useState(false);
  const [error, setError] = useState('');
  const [refreshTick, setRefreshTick] = useState(0);

  useEffect(() => {
    let cancelled = false;
    (async () => {
      try {
        const [ordersRes, productsRes] = await Promise.allSettled([
          orderService.getUserOrders(),
          productService.getProducts({ activeOnly: true }),
        ]);
        if (cancelled) return;

        let failedCount = 0;
        let firstError = '';

        if (ordersRes.status === 'fulfilled') {
          const orderList = Array.isArray(ordersRes.value)
            ? ordersRes.value
            : (ordersRes.value?.data ?? []);
          setOrders(Array.isArray(orderList) ? orderList : []);
        } else {
          failedCount++;
          firstError = ordersRes.reason?.message || 'Unable to load your orders.';
        }

        if (productsRes.status === 'fulfilled') {
          const prodList = Array.isArray(productsRes.value)
            ? productsRes.value
            : (productsRes.value?.data ?? []);
          setProducts(Array.isArray(prodList) ? prodList : []);
        } else {
          failedCount++;
          if (!firstError) firstError = productsRes.reason?.message || 'Unable to load featured products.';
        }

        setError(failedCount > 0 ? firstError : '');
      } catch (err) {
        if (!cancelled) {
          setError(err?.message || 'Unable to load dashboard data. Please try again.');
        }
      } finally {
        if (!cancelled) {
          setLoading(false);
          setIsSlowLoad(false);
        }
      }
    })();
    return () => {
      cancelled = true;
    };
  }, [refreshTick]);

  const handleRetry = () => {
    setLoading(true);
    setError('');
    setIsSlowLoad(false);
    setRefreshTick((t) => t + 1);
  };

  useEffect(() => {
    if (!loading) return;
    const timer = setTimeout(() => {
      setIsSlowLoad(true);
    }, 3500);
    return () => clearTimeout(timer);
  }, [loading]);

  const activeOrdersCount = useMemo(
    () => orders.filter(o => !['DELIVERED', 'CANCELLED'].includes(o.status)).length,
    [orders]
  );

  const recentOrders = useMemo(() => orders.slice(0, 4), [orders]);
  const featuredProducts = useMemo(() => products.slice(0, 4), [products]);

  return (
    <div className="page-container">
      <div className="page-header">
        <h2>Welcome back, {user?.name || 'User'}!</h2>
      </div>

      {loading && isSlowLoad && (
        <div className="auth-alert-info mb-xl" role="status">
          <span className="auth-spinner" style={{ borderColor: 'rgba(29, 78, 216, 0.25)', borderTopColor: '#1d4ed8', flexShrink: 0, marginTop: 2 }} aria-hidden="true"></span>
          <div>
            Loading your storefront dashboard… The backend or database may be waking from idle sleep, which can take a few extra seconds.
          </div>
        </div>
      )}

      {error && !loading && (
        <div className="auth-alert-error flex items-center justify-between mb-xl" role="alert">
          <span>{error}</span>
          <Button variant="outline" size="sm" icon={<RefreshCw size={14} />} onClick={handleRetry}>
            Retry
          </Button>
        </div>
      )}

      <div className="grid grid-3 mb-xl">
        <StatCard
          title="Active Orders"
          value={loading ? '…' : activeOrdersCount}
          icon={Clock}
          color="orange"
        />
        <StatCard
          title="Items in Cart"
          value={cartCount}
          icon={ShoppingBag}
          color="blue"
        />
        <StatCard
          title="Total Orders"
          value={loading ? '…' : orders.length}
          icon={PackageSearch}
          color="green"
        />
      </div>

      <div className="grid grid-2">
        {/* Recent Orders Section */}
        <div className="card">
          <div className="card-header">
            <h3>Recent Orders</h3>
            <Link to="/user/orders" className="flex items-center gap-sm text-primary text-sm font-medium hover:underline">
              View All <ArrowRight size={16} />
            </Link>
          </div>
          <div className="card-body p-0">
            {loading ? (
              <div className="p-xl text-center text-muted">Loading recent orders…</div>
            ) : recentOrders.length > 0 ? (
              <div className="data-table-container">
                <table className="data-table">
                  <thead>
                    <tr>
                      <th>Order ID</th>
                      <th>Date</th>
                      <th>Status</th>
                      <th>Total</th>
                    </tr>
                  </thead>
                  <tbody>
                    {recentOrders.map(order => (
                      <tr key={order.id}>
                        <td>
                          <Link to={`/user/orders/${order.id}`} className="text-primary hover:underline font-medium">
                            ORD-{order.id}
                          </Link>
                        </td>
                        <td>{order.orderDate ? new Date(order.orderDate).toLocaleDateString() : '-'}</td>
                        <td><StatusBadge text={order.status} /></td>
                        <td className="font-medium">${Number(order.totalAmount ?? 0).toFixed(2)}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            ) : (
              <div className="p-xl text-center text-muted">No recent orders found.</div>
            )}
          </div>
        </div>

        {/* Quick Product Access Section */}
        <div className="card">
          <div className="card-header">
            <h3>Featured Products</h3>
            <Link to="/user/products" className="flex items-center gap-sm text-primary text-sm font-medium hover:underline">
              Shop Now <ArrowRight size={16} />
            </Link>
          </div>
          <div className="card-body">
            {loading ? (
              <div className="p-lg text-center text-muted">Loading featured products…</div>
            ) : featuredProducts.length > 0 ? (
              <div className="flex flex-col gap-md">
                {featuredProducts.map(product => (
                  <div key={product.id} className="flex items-center gap-md p-md border border-border-light rounded-md hover:border-primary transition-base">
                    <div className="w-12 h-12 bg-bg rounded-sm flex items-center justify-center text-muted flex-shrink-0 overflow-hidden">
                      {product.imageUrl ? (
                        <img src={product.imageUrl} alt={product.name} className="w-full h-full object-cover" />
                      ) : (
                        'IMG'
                      )}
                    </div>
                    <div className="flex-1 min-w-0">
                      <Link to={`/user/products/${product.id}`} className="text-base font-medium text-primary hover:underline truncate block">
                        {product.name}
                      </Link>
                      <div className="text-sm text-muted">${Number(product.price ?? 0).toFixed(2)}</div>
                    </div>
                  </div>
                ))}
              </div>
            ) : (
              <div className="p-lg text-center text-muted">No active products available.</div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}

export default Dashboard;
