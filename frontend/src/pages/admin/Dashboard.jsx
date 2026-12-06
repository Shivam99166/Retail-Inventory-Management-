import { useState, useEffect, useMemo } from 'react';
import {
  Package, Boxes, AlertTriangle, Clock, ClipboardList, Warehouse, RefreshCw
} from 'lucide-react';
import {
  BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer,
  PieChart, Pie, Cell, Legend
} from 'recharts';
import StatCard from '../../components/admin/StatCard';
import Button from '../../components/common/Button';
import reportService from '../../services/reportService';

const COLORS = ['#2563eb', '#16a34a', '#d97706', '#dc2626', '#0891b2', '#6b7280'];

function Dashboard() {
  const [summary, setSummary] = useState(null);
  const [loading, setLoading] = useState(true);
  const [isSlowLoad, setIsSlowLoad] = useState(false);
  const [error, setError] = useState('');
  const [refreshTick, setRefreshTick] = useState(0);

  useEffect(() => {
    let cancelled = false;
    (async () => {
      try {
        const res = await reportService.getDashboardSummary();
        if (cancelled) return;
        const d = res?.data ?? res;
        setSummary(d || null);
        setError('');
      } catch (err) {
        if (!cancelled) {
          setError(err?.message || 'Unable to load dashboard metrics. Please try again.');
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

  const categoryData = useMemo(() => {
    const list = summary?.categoryInventory;
    if (!Array.isArray(list)) return [];
    return list.filter(entry => entry && Number(entry.value) > 0);
  }, [summary]);

  // Month labels for trend chart (structural — no fake numbers)
  const salesData = summary?.monthlySales ?? [];

  return (
    <div className="flex flex-col gap-xl">
      {loading && isSlowLoad && (
        <div className="auth-alert-info" role="status" style={{ marginBottom: 0 }}>
          <span className="auth-spinner" style={{ borderColor: 'rgba(29, 78, 216, 0.25)', borderTopColor: '#1d4ed8', flexShrink: 0, marginTop: 2 }} aria-hidden="true"></span>
          <div>
            Loading dashboard analytics… The backend or cloud database may be waking from idle sleep, which can take a few extra seconds on the first request.
          </div>
        </div>
      )}

      {error && !loading && (
        <div className="auth-alert-error flex items-center justify-between" role="alert" style={{ marginBottom: 0 }}>
          <span>{error}</span>
          <Button variant="outline" size="sm" icon={<RefreshCw size={14} />} onClick={handleRetry}>
            Retry
          </Button>
        </div>
      )}

      <div className="grid grid-3">
        <StatCard title="Total Products" value={loading ? '…' : (summary?.totalProducts ?? 0)} icon={Package} color="blue" />
        <StatCard title="Total Inventory" value={loading ? '…' : (summary?.totalInventoryUnits ?? 0)} icon={Boxes} color="green" />
        <StatCard title="Low Stock Items" value={loading ? '…' : (summary?.lowStockItems ?? 0)} icon={AlertTriangle} color="red" />
        <StatCard title="Pending Orders" value={loading ? '…' : (summary?.pendingOrders ?? 0)} icon={Clock} color="orange" />
        <StatCard title="Purchase Orders" value={loading ? '…' : (summary?.totalPurchaseOrders ?? 0)} icon={ClipboardList} color="cyan" />
        <StatCard title="Warehouses" value={loading ? '…' : (summary?.totalWarehouses ?? 0)} icon={Warehouse} color="blue" />
      </div>

      <div className="grid grid-2">
        {/* Category inventory distribution */}
        <div className="card">
          <div className="card-header">
            <h3>Inventory by Category</h3>
          </div>
          <div className="card-body" style={{ height: 350 }}>
            {categoryData.length > 0 ? (
              <ResponsiveContainer width="100%" height="100%">
                <PieChart>
                  <Pie
                    data={categoryData}
                    cx="50%"
                    cy="50%"
                    innerRadius={70}
                    outerRadius={110}
                    paddingAngle={2}
                    dataKey="value"
                  >
                    {categoryData.map((entry, index) => (
                      <Cell key={`cell-${entry.name || index}`} fill={COLORS[index % COLORS.length]} />
                    ))}
                  </Pie>
                  <Tooltip contentStyle={{ borderRadius: '8px', border: '1px solid #e2e5ec' }} />
                  <Legend verticalAlign="bottom" height={36} iconType="circle" />
                </PieChart>
              </ResponsiveContainer>
            ) : (
              <div className="flex items-center justify-center h-full text-muted">
                {loading ? 'Loading inventory…' : 'No inventory data available.'}
              </div>
            )}
          </div>
        </div>

        <div className="card">
          <div className="card-header">
            <h3>Revenue Trend</h3>
          </div>
          <div className="card-body" style={{ height: 350 }}>
            {salesData.length > 0 ? (
              <ResponsiveContainer width="100%" height="100%">
                <BarChart data={salesData} margin={{ top: 20, right: 30, left: 0, bottom: 0 }}>
                  <CartesianGrid strokeDasharray="3 3" vertical={false} stroke="#e2e5ec" />
                  <XAxis dataKey="name" axisLine={false} tickLine={false} tick={{ fill: '#6b7280', fontSize: 12 }} />
                  <YAxis axisLine={false} tickLine={false} tick={{ fill: '#6b7280', fontSize: 12 }} />
                  <Tooltip cursor={{ fill: '#f5f6fa' }} contentStyle={{ borderRadius: '8px', border: '1px solid #e2e5ec' }} />
                  <Bar dataKey="revenue" fill="#2563eb" radius={[4, 4, 0, 0]} maxBarSize={50} />
                </BarChart>
              </ResponsiveContainer>
            ) : (
              <div className="flex items-center justify-center h-full text-muted text-center px-lg">
                {loading ? 'Loading report…' : 'Revenue trend data is not yet available. As orders are placed and fulfilled, this chart will populate automatically.'}
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}

export default Dashboard;
