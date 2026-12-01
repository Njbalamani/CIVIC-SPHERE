import { useEffect, useMemo, useState } from 'react';
import { Bar, Doughnut, Line } from 'react-chartjs-2';
import { Chart as ChartJS, ArcElement, BarElement, CategoryScale, Filler, Legend, LinearScale, PointElement, Tooltip } from 'chart.js';
import { CircleMarker, MapContainer, Popup, TileLayer } from 'react-leaflet';
import { Navigate, NavLink, Route, Routes, useNavigate } from 'react-router-dom';
import api, { AuthResponse, clearAuth, currentAuth, saveAuth } from './api/client';

ChartJS.register(ArcElement, BarElement, CategoryScale, Filler, Legend, LinearScale, PointElement, Tooltip);

const navItems = [
  { to: '/command', label: 'Command Center', group: 'Operations' },
  { to: '/citizen', label: 'Citizen Portal', group: 'Citizen' },
  { to: '/requests', label: 'Service Requests', group: 'Citizen' },
  { to: '/roads', label: 'Road Management', group: 'Infrastructure' },
  { to: '/waste', label: 'Waste Management', group: 'Infrastructure' },
  { to: '/water', label: 'Water Management', group: 'Infrastructure' },
  { to: '/streetlights', label: 'Streetlights', group: 'Infrastructure' },
  { to: '/emergency', label: 'Emergency', group: 'Operations' },
  { to: '/gis', label: 'GIS Map', group: 'Operations' },
  { to: '/iot', label: 'IoT Monitoring', group: 'Operations' },
  { to: '/finance', label: 'Finance & Contracts', group: 'Governance' },
  { to: '/analytics', label: 'Analytics', group: 'Governance' },
  { to: '/admin', label: 'Administration', group: 'Governance' },
  { to: '/settings', label: 'Settings', group: 'Governance' }
];

function useFetch<T>(url: string | null, deps: unknown[] = []) {
  const [data, setData] = useState<T | null>(null);
  const [loading, setLoading] = useState(Boolean(url));
  const [error, setError] = useState('');
  const reload = () => {
    if (!url) { setLoading(false); return; }
    setLoading(true);
    api.get<T>(url).then(r => { setData(r.data); setError(''); }).catch(e => setError(e.response?.data?.error || e.message)).finally(() => setLoading(false));
  };
  useEffect(() => { reload(); }, [url, ...deps]);
  return { data, loading, error, reload };
}

function StateBox({ loading, error, empty }: { loading: boolean; error: string; empty?: boolean }) {
  if (loading) return <div className="state">Loading live data…</div>;
  if (error) return <div className="state error">Unable to load data: {error}</div>;
  if (empty) return <div className="state">No records found.</div>;
  return null;
}

function Header({ title, subtitle, action }: { title: string; subtitle: string; action?: React.ReactNode }) {
  return <div className="page-header"><div><h1>{title}</h1><p>{subtitle}</p></div>{action}</div>;
}

function DataTable({ rows, columns }: { rows: any[]; columns: { key: string; label: string; render?: (row: any) => React.ReactNode }[] }) {
  if (!rows.length) return <div className="state">No records found.</div>;
  return <div className="table-wrap"><table><thead><tr>{columns.map(c => <th key={c.key}>{c.label}</th>)}</tr></thead>
    <tbody>{rows.map((row, i) => <tr key={row.id ?? i}>{columns.map(c => <td key={c.key}>{c.render ? c.render(row) : String(row[c.key] ?? '—')}</td>)}</tr>)}</tbody></table></div>;
}

function Shell({ children }: { children: React.ReactNode }) {
  const auth = currentAuth();
  const navigate = useNavigate();
  return <div className="app-shell">
    <aside className="sidebar">
      <div className="brand"><div className="brand-mark">CS</div><div><div className="brand-name">CIVICSPHERE</div><div className="brand-sub">Smart City Platform</div></div></div>
      <div className="nav-group-label">Navigation</div>
      <nav className="nav">
        <NavLink to="/command">Command Center</NavLink>
        {navItems.slice(1).map(item => <NavLink key={item.to} to={item.to}>{item.label}</NavLink>)}
      </nav>
      <div className="sidebar-footer">
        <div className="small">Signed in as <b>{auth?.role || 'guest'}</b></div>
        <button className="btn ghost" style={{ marginTop: 8 }} onClick={() => { clearAuth(); navigate('/login'); }}>Sign out</button>
      </div>
    </aside>
    <div className="main">
      <div className="topbar"><div className="topbar-title">Municipal Operations Console</div>
        <div className="topbar-actions"><span className="status-pill"><span className="live-dot" /> Synthetic environment</span><span className="muted small">UTC {new Date().toISOString().slice(11, 16)}</span></div>
      </div>
      <main className="page">{children}</main>
    </div>
  </div>;
}

function Protected({ children }: { children: React.ReactNode }) {
  return currentAuth()?.token ? <Shell>{children}</Shell> : <Navigate to="/login" replace />;
}

function Landing() {
  return <div className="landing"><div className="landing-nav"><div className="brand"><div className="brand-mark">CS</div><div className="brand-name">CIVICSPHERE</div></div><div className="row"><NavLink className="btn ghost" to="/login">Sign in</NavLink><NavLink className="btn primary" to="/register">Create citizen account</NavLink></div></div>
    <div className="landing-hero"><div><div className="badge">Enterprise smart city operations</div><h1>One command center for <span>every city service.</span></h1><p>Unify citizens, infrastructure, field operations, emergency response, IoT telemetry and municipal finance on a secure geospatial platform.</p><div className="row" style={{ marginTop: 28 }}><NavLink className="btn primary" to="/command">Open command center</NavLink><NavLink className="btn" to="/login">Citizen portal</NavLink></div></div>
      <div className="landing-visual"><div style={{ textAlign: 'center' }}><div style={{ fontSize: 90 }}>◎</div><div className="muted">Live city map · service operations · telemetry</div></div></div></div></div>;
}

function Login() {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const navigate = useNavigate();
  const submit = async (e: React.FormEvent) => {
    e.preventDefault(); setError('');
    try { const { data } = await api.post<AuthResponse>('/auth/login', { username, password }); saveAuth(data); navigate('/command'); }
    catch (err: any) { setError(err.response?.data?.error || 'Login failed'); }
  };
  return <div className="login-wrap"><form className="card login-card" onSubmit={submit}>
    <div className="brand-mark">CS</div><h1 style={{ marginTop: 18 }}>Sign in to CivicSphere</h1><p>Use your municipal or citizen account.</p>
    <div className="field"><label>Username</label><input value={username} onChange={e => setUsername(e.target.value)} required /></div>
    <div className="field"><label>Password</label><input type="password" value={password} onChange={e => setPassword(e.target.value)} required /></div>
    {error && <div className="error">{error}</div>}
    <button className="btn primary" style={{ width: '100%', marginTop: 12 }}>Sign in</button>
    <div className="small muted" style={{ marginTop: 16 }}>Synthetic demo credentials: <b>superadmin / password</b> · <b>citizen / password</b></div>
    <div className="small muted" style={{ marginTop: 8 }}><NavLink to="/register">Register as a citizen</NavLink></div>
  </form></div>;
}

function Register() {
  const [form, setForm] = useState({ firstName: '', lastName: '', email: '', password: '', addressLine1: '', city: '', latitude: 37.7749, longitude: -122.4194 });
  const [error, setError] = useState('');
  const navigate = useNavigate();
  const update = (key: string, value: string | number) => setForm({ ...form, [key]: value });
  const submit = async (e: React.FormEvent) => {
    e.preventDefault(); setError('');
    try { const { data } = await api.post<AuthResponse>('/auth/register', form); saveAuth(data); navigate('/citizen'); }
    catch (err: any) { setError(err.response?.data?.error || 'Registration failed'); }
  };
  return <div className="login-wrap"><form className="card login-card" onSubmit={submit}>
    <h1>Citizen registration</h1><p>Create your secure citizen portal account.</p>
    <div className="form-grid">
      {['firstName','lastName','email','password','addressLine1','city'].map(k => <div className="field" key={k}><label>{k.replace(/([A-Z])/g,' $1')}</label><input type={k === 'password' ? 'password' : k === 'email' ? 'email' : 'text'} value={(form as any)[k]} onChange={e => update(k, e.target.value)} required /></div>)}
      <div className="field"><label>Latitude</label><input type="number" step="any" value={form.latitude} onChange={e => update('latitude', Number(e.target.value))} /></div>
      <div className="field"><label>Longitude</label><input type="number" step="any" value={form.longitude} onChange={e => update('longitude', Number(e.target.value))} /></div>
    </div>
    {error && <div className="error">{error}</div>}
    <button className="btn primary" style={{ width: '100%' }}>Create account</button>
  </form></div>;
}

function CommandCenter() {
  const { data, loading, error } = useFetch<any>('/dashboard/command');
  const cards = data ? [
    ['Registered citizens', data.totalCitizens], ['Open service requests', data.openServiceRequests],
    ['Pending complaints', data.pendingComplaints], ['Active maintenance', data.activeMaintenanceTasks],
    ['Active incidents', data.activeIncidents], ['Online IoT devices', `${data.onlineDevices}/${data.iotDevices}`],
    ['Road assets', data.registeredRoads], ['Water assets', data.waterAssets]
  ] : [];
  return <><Header title="City Command Center" subtitle="Live operational posture from registered municipal records" />
    <StateBox loading={loading} error={error} />
    <div className="grid stats">{cards.map(([label, value]) => <div className="card" key={label}><div className="card-title">{label}</div><div className="stat-value">{String(value)}</div></div>)}</div>
    {data && <div className="grid two" style={{ marginTop: 16 }}>
      <div className="card"><div className="card-title">Infrastructure status</div><div className="chart-box"><Doughnut data={{ labels: ['Streetlights', 'Faults'], datasets: [{ data: [data.streetlights - data.streetlightFaults, data.streetlightFaults], backgroundColor: ['#22e6d3', '#ff5c7a'] }] }} /></div></div>
      <div className="card"><div className="card-title">Operational indicators</div><div className="chart-box"><Bar data={{ labels: ['Requests', 'Maintenance', 'Incidents', 'Waste'], datasets: [{ label: 'Count', data: [data.openServiceRequests, data.activeMaintenanceTasks, data.activeIncidents, data.wasteCollections], backgroundColor: '#22e6d3' }] }} /></div></div>
    </div>}</>;
}

function CitizenPortal() {
  const auth = currentAuth();
  const { data, loading, error } = useFetch<any>('/citizens/me');
  const { data: requests, loading: loadingRequests } = useFetch<any>(auth?.citizenId ? `/service-requests/mine?size=10` : null);
  const { data: notes, loading: loadingNotes } = useFetch<any>('/notifications');
  return <><Header title="Citizen Portal" subtitle="Your profile, requests and notifications" />
    <StateBox loading={loading || loadingRequests || loadingNotes} error={error} />
    {data && <div className="grid two">
      <div className="card"><div className="card-title">Profile</div><h2>{data.firstName} {data.lastName}</h2><p className="muted">{data.citizenNumber} · {data.email}</p><p className="small muted">{data.addressLine1}, {data.city}</p><p className="small">Notification preferences: {data.notificationPreferences}</p></div>
      <div className="card"><div className="card-title">Notifications</div>{Array.isArray(notes) && notes.length ? notes.slice(0,5).map((n: any) => <div key={n.id} className="small" style={{ padding: '8px 0', borderBottom: '1px solid var(--line)' }}><b>{n.title}</b><div className="muted">{n.message}</div></div>) : <div className="muted small">No notifications.</div>}</div>
    </div>}
    <div style={{ marginTop: 16 }}><div className="card-title">Your service requests</div><DataTable rows={requests?.content || []} columns={[{ key: 'requestNumber', label: 'Number' }, { key: 'title', label: 'Title' }, { key: 'status', label: 'Status', render: r => <span className="badge">{r.status}</span> }, { key: 'createdAt', label: 'Submitted', render: r => r.createdAt?.slice(0,10) }]} /></div>
  </>;
}

function ServiceRequests() {
  const { data, loading, error, reload } = useFetch<any>('/service-requests?size=20');
  const [form, setForm] = useState({ categoryId: 1, title: '', description: '', latitude: 37.7749, longitude: -122.4194, priority: 'NORMAL' });
  const [message, setMessage] = useState('');
  const submit = async (e: React.FormEvent) => {
    e.preventDefault(); setMessage('');
    try { await api.post('/service-requests', form); setMessage('Request submitted'); reload(); }
    catch (err: any) { setMessage(err.response?.data?.error || 'Submission failed'); }
  };
  return <><Header title="Municipal Service Requests" subtitle="Submit, assign and track citizen service requests" />
    <StateBox loading={loading} error={error} />
    <div className="grid two">
      <form className="card" onSubmit={submit}><div className="card-title">Submit a request</div>
        <div className="field"><label>Category ID</label><input type="number" value={form.categoryId} onChange={e => setForm({...form, categoryId: Number(e.target.value)})} /></div>
        <div className="field"><label>Title</label><input value={form.title} onChange={e => setForm({...form, title: e.target.value})} required /></div>
        <div className="field"><label>Description</label><textarea value={form.description} onChange={e => setForm({...form, description: e.target.value})} required /></div>
        <div className="form-grid"><div className="field"><label>Latitude</label><input type="number" step="any" value={form.latitude} onChange={e => setForm({...form, latitude: Number(e.target.value)})} /></div><div className="field"><label>Longitude</label><input type="number" step="any" value={form.longitude} onChange={e => setForm({...form, longitude: Number(e.target.value)})} /></div></div>
        <div className="field"><label>Priority</label><select value={form.priority} onChange={e => setForm({...form, priority: e.target.value})}><option>NORMAL</option><option>HIGH</option><option>CRITICAL</option><option>LOW</option></select></div>
        <button className="btn primary">Submit request</button>{message && <div className="small" style={{ marginTop: 8 }}>{message}</div>}
      </form>
      <div className="card"><div className="card-title">Request workflow</div><p className="small muted">Submitted → Registered → Assigned → Under Investigation → In Progress → Resolved → Closed. Rejected requests require a reason; resolved requests require resolution details.</p></div>
    </div>
    <div style={{ marginTop: 16 }}><DataTable rows={data?.content || []} columns={[{ key: 'requestNumber', label: 'Number' }, { key: 'title', label: 'Title' }, { key: 'category', label: 'Category', render: r => r.category?.name }, { key: 'department', label: 'Department', render: r => r.department?.name }, { key: 'status', label: 'Status', render: r => <span className="badge">{r.status}</span> }, { key: 'priority', label: 'Priority' }]} /></div>
  </>;
}

function ResourcePage({ title, subtitle, resource, columns }: { title: string; subtitle: string; resource: string; columns: { key: string; label: string; render?: (row: any) => React.ReactNode }[] }) {
  const { data, loading, error, reload } = useFetch<any>(`/resources/${resource}?size=50`);
  const [body, setBody] = useState('{}');
  const [message, setMessage] = useState('');
  const create = async () => {
    try { setMessage(''); await api.post(`/resources/${resource}`, JSON.parse(body)); setMessage('Record created'); reload(); }
    catch (err: any) { setMessage(err.response?.data?.error || 'Create failed'); }
  };
  return <><Header title={title} subtitle={subtitle} action={<button className="btn primary" onClick={() => document.getElementById(`create-${resource}`)?.scrollIntoView({ behavior: 'smooth' })}>New record</button>} />
    <StateBox loading={loading} error={error} />
    <div className="card" id={`create-${resource}`} style={{ marginBottom: 16 }}><div className="card-title">Register record (JSON)</div><div className="field"><textarea rows={3} value={body} onChange={e => setBody(e.target.value)} /></div><button className="btn" onClick={create}>Create</button>{message && <span className="small muted" style={{ marginLeft: 12 }}>{message}</span>}</div>
    <DataTable rows={data?.content || []} columns={columns} /></>;
}

function Roads() { return <ResourcePage title="Road & Infrastructure Management" subtitle="Registered road assets, condition, repairs and maintenance" resource="roads" columns={[{key:'roadCode',label:'Code'},{key:'name',label:'Name'},{key:'roadType',label:'Type'},{key:'conditionStatus',label:'Condition',render:r=><span className={"badge "+(r.conditionStatus==='POOR'?'danger':'')}>{r.conditionStatus}</span>},{key:'repairStatus',label:'Repair'},{key:'lengthMeters',label:'Length (m)'}]} />; }
function Waste() { return <ResourcePage title="Smart Waste Management" subtitle="Collection schedules, vehicles and collection records" resource="waste-schedules" columns={[{key:'routeCode',label:'Route'},{key:'routeName',label:'Name'},{key:'collectionDay',label:'Day'},{key:'startTime',label:'Start'},{key:'vehiclePlate',label:'Vehicle'},{key:'active',label:'Active',render:r=>String(r.active)}]} />; }
function Water() { return <ResourcePage title="Water Resource Management" subtitle="Reservoirs, pipelines, telemetry and water quality records" resource="water-assets" columns={[{key:'assetCode',label:'Code'},{key:'name',label:'Name'},{key:'assetType',label:'Type'},{key:'status',label:'Status',render:r=><span className="badge">{r.status}</span>},{key:'capacityM3',label:'Capacity m³'}]} />; }
function Streetlights() { return <ResourcePage title="Smart Streetlight Management" subtitle="Asset registry, status and simulated energy telemetry" resource="streetlights" columns={[{key:'assetCode',label:'Code'},{key:'locationDescription',label:'Location'},{key:'status',label:'Status',render:r=><span className={"badge "+(r.status==='FAULT'?'danger':'')}>{r.status}</span>},{key:'wattage',label:'Watts'},{key:'energyKwhToday',label:'kWh today'},{key:'simulated',label:'Simulated',render:r=>String(r.simulated)}]} />; }

function Emergency() {
  const { data, loading, error, reload } = useFetch<any>('/emergency/incidents?size=50');
  const [form, setForm] = useState({ title: '', incidentType: 'FLOOD', priority: 'HIGH', description: '', latitude: 37.7755, longitude: -122.418 });
  const [message, setMessage] = useState('');
  const create = async (e: React.FormEvent) => { e.preventDefault(); setMessage(''); try { await api.post('/emergency/incidents', form); setMessage('Incident registered — CivicSphere is not an official dispatch service'); reload(); } catch (err: any) { setMessage(err.response?.data?.error || 'Failed'); } };
  return <><Header title="Emergency Management" subtitle="Incident registration, classification and response coordination" />
    <StateBox loading={loading} error={error} />
    <form className="card" onSubmit={create} style={{ marginBottom: 16 }}><div className="card-title">Register incident</div><div className="form-grid">
      {['title','incidentType','priority','description'].map(k => <div className="field" key={k}><label>{k}</label><input value={(form as any)[k]} onChange={e => setForm({...form,[k]:e.target.value})} required /></div>)}
      <div className="field"><label>Latitude</label><input type="number" step="any" value={form.latitude} onChange={e => setForm({...form,latitude:Number(e.target.value)})} /></div>
      <div className="field"><label>Longitude</label><input type="number" step="any" value={form.longitude} onChange={e => setForm({...form,longitude:Number(e.target.value)})} /></div>
    </div><button className="btn primary">Register incident</button>{message && <div className="small muted">{message}</div>}</form>
    <DataTable rows={data?.content || []} columns={[{key:'incidentNumber',label:'Number'},{key:'title',label:'Title'},{key:'incidentType',label:'Type'},{key:'priority',label:'Priority'},{key:'status',label:'Status',render:r=><span className="badge danger">{r.status}</span>},{key:'officialDispatch',label:'Official dispatch',render:r=>String(r.officialDispatch)}]} /></>;
}

function GisMap() {
  const [point, setPoint] = useState({ latitude: 37.7749, longitude: -122.4194, radiusMeters: 3000 });
  const { data, loading, error } = useFetch<any[]>(`/gis/nearby?latitude=${point.latitude}&longitude=${point.longitude}&radiusMeters=${point.radiusMeters}`, [point.latitude, point.longitude, point.radiusMeters]);
  return <><Header title="GIS & City Map" subtitle="PostGIS-powered nearby asset search — citizen addresses are never exposed on public layers" />
    <div className="grid two" style={{ marginBottom: 16 }}><div className="card"><div className="field"><label>Search latitude</label><input type="number" step="any" value={point.latitude} onChange={e => setPoint({...point, latitude: Number(e.target.value)})} /></div></div><div className="card"><div className="field"><label>Search longitude</label><input type="number" step="any" value={point.longitude} onChange={e => setPoint({...point, longitude: Number(e.target.value)})} /></div></div></div>
    <StateBox loading={loading} error={error} />
    <div className="map"><MapContainer center={[point.latitude, point.longitude]} zoom={13} scrollWheelZoom style={{ height: '100%', width: '100%' }}>
      <TileLayer attribution="&copy; OpenStreetMap contributors" url={import.meta.env.VITE_MAP_TILE_URL || 'https://tile.openstreetmap.org/{z}/{x}/{y}.png'} />
      <CircleMarker center={[point.latitude, point.longitude]} radius={8} pathOptions={{ color: '#22e6d3' }}><Popup>Search center</Popup></CircleMarker>
      {(data || []).filter((p: any) => p.latitude && p.longitude).map((p: any, i: number) => <CircleMarker key={i} center={[p.latitude, p.longitude]} radius={5} pathOptions={{ color: '#ffc857' }}><Popup>{p.layer}: {p.label} · {Math.round(p.distance_meters)}m</Popup></CircleMarker>)}
    </MapContainer></div>
    <div style={{ marginTop: 16 }}><DataTable rows={data || []} columns={[{key:'layer',label:'Layer'},{key:'label',label:'Asset'},{key:'distance_meters',label:'Distance (m)',render:r=>Math.round(r.distance_meters)}]} /></div></>;
}

function IoTMonitoring() {
  const { data, loading, error, reload } = useFetch<any>('/iot/status');
  const [form, setForm] = useState({ deviceKey: 'BIN-001', metricName: 'fill_level_percent', metricValue: 68, unit: 'PERCENT', secret: '' });
  const [message, setMessage] = useState('');
  const ingest = async (e: React.FormEvent) => { e.preventDefault(); setMessage(''); try { await api.post('/iot/telemetry', form); setMessage('Telemetry recorded'); reload(); } catch (err: any) { setMessage(err.response?.data?.error || 'Failed'); } };
  const simulate = async () => { await api.post('/iot/simulate'); reload(); };
  return <><Header title="IoT Monitoring" subtitle="Device registry, telemetry ingestion and simulated sensor feeds" action={<button className="btn" onClick={simulate}>Generate simulated readings</button>} />
    <StateBox loading={loading} error={error} />
    {data && <div className="grid stats"><div className="card"><div className="card-title">Devices</div><div className="stat-value">{data.devices}</div></div><div className="card"><div className="card-title">Telemetry records</div><div className="stat-value">{data.telemetryRecords}</div></div><div className="card"><div className="card-title">Simulation mode</div><div className="stat-value">{String(data.simulated)}</div></div></div>}
    <div className="grid two" style={{ marginTop: 16 }}><form className="card" onSubmit={ingest}><div className="card-title">Ingest telemetry</div>{Object.keys(form).map(k => <div className="field" key={k}><label>{k}</label><input value={(form as any)[k]} onChange={e => setForm({...form,[k]: k === 'metricValue' ? Number(e.target.value) : e.target.value})} /></div>)}<button className="btn primary">Ingest</button>{message && <div className="small muted">{message}</div>}</form>
      <div className="card"><div className="card-title">Latest readings</div><DataTable rows={data?.lastTelemetry || []} columns={[{key:'device',label:'Device'},{key:'metric',label:'Metric'},{key:'value',label:'Value'},{key:'unit',label:'Unit'},{key:'simulated',label:'Simulated',render:r=>String(r.simulated)}]} /></div></div></>;
}

function Finance() {
  return <><Header title="Finance & Contracts" subtitle="Budgets, projects, contracts and purchase requests with decimal-safe amounts" />
    <div className="grid two"><ResourcePage title="Budgets" subtitle="Department budget allocations" resource="budgets" columns={[{key:'department',label:'Department',render:r=>r.department?.name},{key:'fiscalYear',label:'Year'},{key:'category',label:'Category'},{key:'allocatedAmount',label:'Allocated'},{key:'spentAmount',label:'Spent'}]} />
    <ResourcePage title="Projects" subtitle="Municipal project portfolio" resource="projects" columns={[{key:'projectCode',label:'Code'},{key:'name',label:'Name'},{key:'status',label:'Status'},{key:'budgetAmount',label:'Budget'},{key:'spentAmount',label:'Spent'}]} /></div>
    <div className="grid two"><ResourcePage title="Contracts" subtitle="Contractor agreements" resource="contracts" columns={[{key:'contractNumber',label:'Number'},{key:'title',label:'Title'},{key:'value',label:'Value'},{key:'status',label:'Status'}]} />
    <ResourcePage title="Purchase Requests" subtitle="Department procurement pipeline" resource="purchase-requests" columns={[{key:'requestNumber',label:'Number'},{key:'description',label:'Description'},{key:'amount',label:'Amount'},{key:'status',label:'Status'}]} /></div></>;
}

function Analytics() {
  const { data, loading, error } = useFetch<any>('/analytics/summary');
  const status = data?.requestStatusCounts || {};
  return <><Header title="Analytics & Reporting" subtitle="Operational analytics derived from database records" action={<div className="row"><a className="btn" href="/api/v1/analytics/export.csv" target="_blank">CSV</a><a className="btn" href="/api/v1/analytics/export.pdf" target="_blank">PDF</a></div>} />
    <StateBox loading={loading} error={error} />
    {data && <div className="grid two"><div className="card"><div className="card-title">Service request status</div><div className="chart-box"><Line data={{ labels: Object.keys(status), datasets: [{ label: 'Requests', data: Object.values(status), borderColor: '#22e6d3', backgroundColor: 'rgba(34,230,211,.2)', fill: true }] }} /></div></div>
      <div className="card"><div className="card-title">Key metrics</div><p>Average resolution hours: <b>{Number(data.averageResolutionHours).toFixed(2)}</b></p><p>Waste collections: <b>{data.waste.totalCollections}</b></p><p>Water readings: <b>{data.water.readings}</b> ({data.water.simulatedReadings} simulated)</p><p>Open incidents: <b>{data.emergency.openIncidents}</b></p><p>Budget allocated: <b>{data.finance.allocated}</b></p><p>Budget spent: <b>{data.finance.spent}</b></p></div></div>}</>;
}

function Administration() {
  const { data, loading, error, reload } = useFetch<any>('/admin/users?size=50');
  const [form, setForm] = useState({ username: '', email: '', password: '', fullName: '', role: 'MUNICIPAL_OFFICER' });
  const [message, setMessage] = useState('');
  const create = async (e: React.FormEvent) => { e.preventDefault(); setMessage(''); try { await api.post('/admin/users', form); setMessage('User created'); reload(); } catch (err: any) { setMessage(err.response?.data?.error || 'Failed'); } };
  return <><Header title="Administration" subtitle="User accounts, roles and administrative controls" />
    <StateBox loading={loading} error={error} />
    <form className="card" onSubmit={create} style={{ marginBottom: 16 }}><div className="card-title">Create user</div><div className="form-grid">{Object.keys(form).map(k => <div className="field" key={k}><label>{k}</label>{k === 'role' ? <select value={form.role} onChange={e => setForm({...form, role: e.target.value})}>{['SUPER_ADMIN','CITY_ADMIN','MUNICIPAL_OFFICER','DEPARTMENT_MANAGER','FIELD_ENGINEER','MAINTENANCE_WORKER','EMERGENCY_RESPONSE_OFFICER','CITIZEN','AUDITOR'].map(r => <option key={r}>{r}</option>)}</select> : <input value={(form as any)[k]} onChange={e => setForm({...form,[k]:e.target.value})} />}</div>)}</div><button className="btn primary">Create user</button>{message && <div className="small muted">{message}</div>}</form>
    <DataTable rows={data?.content || []} columns={[{key:'username',label:'Username'},{key:'fullName',label:'Name'},{key:'role',label:'Role'},{key:'active',label:'Active',render:r=>String(r.active)}]} /></>;
}

function Settings() {
  const auth = currentAuth();
  const { data, loading, error } = useFetch<any>('/citizens/me');
  const [prefs, setPrefs] = useState('EMAIL');
  useEffect(() => { if (data?.notificationPreferences) setPrefs(data.notificationPreferences); }, [data]);
  const [message, setMessage] = useState('');
  const save = async () => { try { await api.put('/citizens/me', {...data, notificationPreferences: prefs}); setMessage('Preferences saved'); } catch (err: any) { setMessage(err.response?.data?.error || 'Failed'); } };
  return <><Header title="Settings" subtitle="Citizen notification preferences and platform settings" /><StateBox loading={loading} error={error} />
    <div className="card" style={{ maxWidth: 640 }}><div className="card-title">Notification preferences</div><div className="field"><label>Channels</label><select value={prefs} onChange={e => setPrefs(e.target.value)}><option>EMAIL</option><option>SMS</option><option>EMAIL,SMS</option><option>IN_APP</option></select></div><button className="btn primary" onClick={save}>Save preferences</button>{message && <div className="small muted">{message}</div>}
      <div className="small muted" style={{ marginTop: 20 }}>Session role: {auth?.role} · Telemetry in this deployment is synthetic unless MQTT ingestion is explicitly enabled and configured.</div>
    </div></>;
}

export default function App() {
  const routes = useMemo(() => [
    ['/', <Landing />], ['/login', <Login />], ['/register', <Register />],
    ['/command', <Protected><CommandCenter /></Protected>], ['/citizen', <Protected><CitizenPortal /></Protected>],
    ['/requests', <Protected><ServiceRequests /></Protected>], ['/roads', <Protected><Roads /></Protected>],
    ['/waste', <Protected><Waste /></Protected>], ['/water', <Protected><Water /></Protected>],
    ['/streetlights', <Protected><Streetlights /></Protected>], ['/emergency', <Protected><Emergency /></Protected>],
    ['/gis', <Protected><GisMap /></Protected>], ['/iot', <Protected><IoTMonitoring /></Protected>],
    ['/finance', <Protected><Finance /></Protected>], ['/analytics', <Protected><Analytics /></Protected>],
    ['/admin', <Protected><Administration /></Protected>], ['/settings', <Protected><Settings /></Protected>]
  ] as const, []);
  return <Routes>{routes.map(([path, element]) => <Route key={path} path={path} element={element} />)}<Route path="*" element={<Navigate to="/" />} /></Routes>;
}
