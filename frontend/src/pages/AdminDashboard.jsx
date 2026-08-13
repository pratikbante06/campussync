import { useState, useEffect } from 'react'
import { Link } from 'react-router-dom'
import { Plus, Users, Calendar, TrendingUp, CheckCircle, Trash2, Edit } from 'lucide-react'
import toast from 'react-hot-toast'
import { eventsApi, analyticsApi, usersApi } from '../services/api'
import { useAuth } from '../context/AuthContext'
import { formatDate, formatDateTime, getStatusBadge, getStatusLabel, handleApiError } from '../utils/helpers'
import './AdminDashboard.css'

export default function AdminDashboard() {
  const { user } = useAuth()
  const [tab, setTab] = useState('overview')
  const [analytics, setAnalytics] = useState(null)
  const [events, setEvents] = useState([])
  const [users, setUsers] = useState([])
  const [loading, setLoading] = useState(true)
  const [eventPage, setEventPage] = useState(0)
  const [totalEventPages, setTotalEventPages] = useState(1)

  useEffect(() => {
    analyticsApi.getOverview().then(r=>setAnalytics(r.data.data)).catch(()=>{})
    fetchEvents()
    if(user?.role==='SUPER_ADMIN'||user?.role==='FACULTY') {
      usersApi.getAll().then(r=>setUsers(r.data.data||[])).catch(()=>{})
    }
  },[])

  const fetchEvents = (p=0) => {
    setLoading(true)
    eventsApi.getAdminEvents(p,10).then(r=>{
      const d=r.data.data
      setEvents(d?.content||d||[])
      setTotalEventPages(d?.totalPages||1)
    }).catch(()=>{}).finally(()=>setLoading(false))
  }

  const handleDelete = async (id, title) => {
    if(!window.confirm(`Delete "${title}"? This cannot be undone.`)) return
    try {
      await eventsApi.delete(id)
      toast.success('Event deleted.')
      fetchEvents(eventPage)
    } catch(err){ toast.error(handleApiError(err)) }
  }

  const stats = analytics || {}

  return (
    <div className="admin-dash container animate-fade">
      <div className="dash-header">
        <div>
          <h1 className="page-title">Admin Dashboard</h1>
          <p className="page-subtitle">Welcome, {user?.name} · {user?.role?.replace(/_/g,' ')}</p>
        </div>
        <Link to="/admin/events/create" className="btn btn-primary"><Plus size={16}/> Create Event</Link>
      </div>

      {/* Stats */}
      <div className="admin-stats">
        {[
          {icon:'📅',label:'Total Events',value:stats.totalEvents||0,color:'var(--accent)'},
          {icon:'👥',label:'Total Students',value:stats.totalStudents||0,color:'var(--emerald)'},
          {icon:'✅',label:'Registrations',value:stats.totalRegistrations||0,color:'var(--amber)'},
          {icon:'🎯',label:'Attendances',value:stats.totalAttendances||0,color:'var(--pink)'},
          {icon:'📊',label:'Avg Fill Rate',value:`${Math.round(stats.averageFillRate||0)}%`,color:'var(--sky)'},
          {icon:'⭐',label:'Avg Rating',value:stats.averageRating?`${Number(stats.averageRating).toFixed(1)}/5`:'N/A',color:'var(--amber)'},
        ].map((s,i)=>(
          <div key={i} className="stat-card">
            <div style={{fontSize:24,marginBottom:4}}>{s.icon}</div>
            <div className="stat-value" style={{color:s.color,fontSize:26}}>{s.value}</div>
            <div className="stat-label">{s.label}</div>
          </div>
        ))}
      </div>

      {/* Tabs */}
      <div className="tabs">
        {[['overview','Overview'],['events','Events'],['users','Users']].map(([t,l])=>(
          <div key={t} className={`tab${tab===t?' active':''}`} onClick={()=>setTab(t)}>{l}</div>
        ))}
      </div>

      {/* Overview */}
      {tab==='overview' && (
        <div className="animate-fade">
          {analytics?.topEvents?.length>0 && (
            <>
              <div className="section-heading"><div><h2>Top Events</h2><p>By registration count</p></div></div>
              <div className="table-wrap">
                <table className="table">
                  <thead><tr><th>Event</th><th>Registrations</th><th>Attendance</th><th>Rating</th></tr></thead>
                  <tbody>
                    {analytics.topEvents.map((e,i)=>(
                      <tr key={i}>
                        <td><Link to={`/events/${e.id}`} style={{color:'var(--accent-light)'}}>{e.title}</Link></td>
                        <td>{e.registrations||0}</td>
                        <td>{e.attendances||0}</td>
                        <td>{e.rating?`${Number(e.rating).toFixed(1)} ⭐`:'—'}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </>
          )}
          <div className="section-heading" style={{marginTop:40}}><div><h2>Quick Actions</h2></div></div>
          <div className="quick-actions">
            <Link to="/admin/events/create" className="quick-action-card">
              <Plus size={24}/><div><div className="qa-title">Create Event</div><div className="qa-desc">Add a new event to the platform</div></div>
            </Link>
            <div className="quick-action-card" onClick={()=>setTab('events')}>
              <Calendar size={24}/><div><div className="qa-title">Manage Events</div><div className="qa-desc">Edit or remove existing events</div></div>
            </div>
            <div className="quick-action-card" onClick={()=>setTab('users')}>
              <Users size={24}/><div><div className="qa-title">View Students</div><div className="qa-desc">Browse registered students</div></div>
            </div>
          </div>
        </div>
      )}

      {/* Events Table */}
      {tab==='events' && (
        <div className="animate-fade">
          <div className="section-heading">
            <div><h2>All Events</h2><p>{events.length} events</p></div>
            <Link to="/admin/events/create" className="btn btn-primary btn-sm"><Plus size={14}/> Create</Link>
          </div>
          {loading ? <div className="loading-screen"><div className="spinner"/></div> : (
            <>
              <div className="table-wrap">
                <table className="table">
                  <thead><tr><th>Title</th><th>Status</th><th>Date</th><th>Registered</th><th>Visibility</th><th>Actions</th></tr></thead>
                  <tbody>
                    {events.map(ev=>(
                      <tr key={ev.id}>
                        <td><Link to={`/events/${ev.id}`} style={{color:'var(--accent-light)',fontWeight:500}}>{ev.title}</Link></td>
                        <td><span className={`badge ${getStatusBadge(ev.status)}`}>{getStatusLabel(ev.status)}</span></td>
                        <td style={{fontSize:12,whiteSpace:'nowrap'}}>{formatDate(ev.startTime)}</td>
                        <td>{ev.registeredCount||0}{ev.maxCapacity?` / ${ev.maxCapacity}`:''}</td>
                        <td><span className="tag" style={{fontSize:11}}>{ev.visibility?.replace('_',' ')}</span></td>
                        <td>
                          <div style={{display:'flex',gap:8}}>
                            <Link to={`/admin/events/${ev.id}/edit`} className="btn btn-secondary btn-sm"><Edit size={12}/></Link>
                            <button className="btn btn-danger btn-sm" onClick={()=>handleDelete(ev.id,ev.title)}><Trash2 size={12}/></button>
                          </div>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
              {totalEventPages>1&&(
                <div className="pagination">
                  <button className="page-btn" onClick={()=>{setEventPage(p=>p-1);fetchEvents(eventPage-1)}} disabled={eventPage===0}>←</button>
                  {Array.from({length:totalEventPages},(_,i)=>(
                    <button key={i} className={`page-btn${eventPage===i?' active':''}`} onClick={()=>{setEventPage(i);fetchEvents(i)}}>{i+1}</button>
                  ))}
                  <button className="page-btn" onClick={()=>{setEventPage(p=>p+1);fetchEvents(eventPage+1)}} disabled={eventPage>=totalEventPages-1}>→</button>
                </div>
              )}
            </>
          )}
        </div>
      )}

      {/* Users */}
      {tab==='users' && (
        <div className="animate-fade">
          <div className="section-heading"><div><h2>Registered Users</h2><p>{users.length} total</p></div></div>
          <div className="table-wrap">
            <table className="table">
              <thead><tr><th>Name</th><th>Email</th><th>Role</th><th>Department</th><th>Reliability</th></tr></thead>
              <tbody>
                {users.map(u=>(
                  <tr key={u.id}>
                    <td style={{fontWeight:500,color:'var(--text-primary)'}}>{u.name}</td>
                    <td style={{fontSize:12}}>{u.email}</td>
                    <td><span className="badge badge-primary" style={{fontSize:10}}>{u.role?.replace(/_/g,' ')}</span></td>
                    <td style={{fontSize:12}}>{u.departmentName||'—'}</td>
                    <td><span style={{color:u.reliabilityScore>=80?'var(--emerald)':u.reliabilityScore>=60?'var(--amber)':'var(--rose)',fontWeight:600}}>{Math.round(u.reliabilityScore||100)}%</span></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  )
}
