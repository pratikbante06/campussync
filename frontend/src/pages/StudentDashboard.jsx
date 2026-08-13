import { useState, useEffect } from 'react'
import { Link } from 'react-router-dom'
import { Calendar, CheckCircle, Clock, Star, Bell, ArrowRight } from 'lucide-react'
import { registrationsApi, notificationsApi } from '../services/api'
import { useAuth } from '../context/AuthContext'
import { formatDate, formatTime, getStatusBadge, getStatusLabel, timeAgo, getInitials } from '../utils/helpers'
import './StudentDashboard.css'

export default function StudentDashboard({ tab: initialTab }) {
  const { user } = useAuth()
  const [tab, setTab] = useState(initialTab||'overview')
  const [registrations, setRegistrations] = useState([])
  const [notifications, setNotifications] = useState([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    Promise.all([
      registrationsApi.getMyRegistrations(),
      notificationsApi.getAll(0,10),
    ]).then(([r,n])=>{
      setRegistrations(r.data.data||[])
      setNotifications(n.data.data?.content||[])
    }).catch(()=>{}).finally(()=>setLoading(false))
  },[])

  const upcoming = registrations.filter(r=>r.status==='CONFIRMED' && new Date(r.eventStartTime)>new Date())
  const past = registrations.filter(r=>r.status==='CONFIRMED' && new Date(r.eventStartTime)<=new Date())

  if(loading) return <div className="loading-screen"><div className="spinner"/></div>

  return (
    <div className="student-dash container animate-fade">
      {/* Header */}
      <div className="dash-header">
        <div className="dash-user-info">
          <div className="avatar avatar-lg">{getInitials(user?.name)}</div>
          <div>
            <h1 className="dash-greeting">Hello, {user?.name?.split(' ')[0]} 👋</h1>
            <p className="dash-role">{user?.role?.replace(/_/g,' ')} · {user?.departmentName||'RBU'}</p>
            {user?.rollNumber && <p className="dash-meta">Roll: {user.rollNumber} · Year {user.yearOfStudy}</p>}
          </div>
        </div>
        <Link to="/events" className="btn btn-primary"><Calendar size={16}/> Browse Events</Link>
      </div>

      {/* Stats */}
      <div className="dash-stats">
        {[
          {icon:'📅',label:'Total Registered',value:registrations.length,color:'var(--accent)'},
          {icon:'✅',label:'Upcoming Events',value:upcoming.length,color:'var(--emerald)'},
          {icon:'🏆',label:'Attended',value:past.length,color:'var(--amber)'},
          {icon:'⭐',label:'Reliability Score',value:`${Math.round(user?.reliabilityScore||100)}%`,color:'var(--pink)'},
        ].map((s,i)=>(
          <div key={i} className="stat-card">
            <div style={{fontSize:28,marginBottom:4}}>{s.icon}</div>
            <div className="stat-value" style={{color:s.color,fontSize:28}}>{s.value}</div>
            <div className="stat-label">{s.label}</div>
          </div>
        ))}
      </div>

      {/* Tabs */}
      <div className="tabs">
        {['overview','registrations','notifications'].map(t=>(
          <div key={t} className={`tab${tab===t?' active':''}`} onClick={()=>setTab(t)}>
            {t.charAt(0).toUpperCase()+t.slice(1)}
          </div>
        ))}
      </div>

      {/* Overview */}
      {tab==='overview' && (
        <div className="animate-fade">
          <div className="section-heading"><div><h2>Upcoming Registrations</h2><p>Events you're registered for</p></div></div>
          {upcoming.length===0 ? (
            <div className="empty-state">
              <div style={{fontSize:40,marginBottom:12}}>🎯</div>
              <h3>No upcoming events</h3>
              <p>Browse and register for events to see them here.</p>
              <Link to="/events" className="btn btn-primary" style={{marginTop:16}}>Browse Events</Link>
            </div>
          ) : (
            <div className="reg-list">
              {upcoming.slice(0,5).map(r=><RegistrationCard key={r.id} reg={r}/>)}
              {upcoming.length>5&&<Link to="#" className="btn btn-ghost" onClick={()=>setTab('registrations')}>View all {upcoming.length} →</Link>}
            </div>
          )}
          {notifications.length>0 && (
            <>
              <div className="section-heading" style={{marginTop:40}}><div><h2>Recent Notifications</h2></div></div>
              <div style={{display:'flex',flexDirection:'column',gap:8}}>
                {notifications.slice(0,4).map(n=>(
                  <div key={n.id} className={`notif-row${!n.isRead?' unread':''}`}>
                    <div className="notif-row-title">{n.title}</div>
                    <div className="notif-row-msg">{n.message}</div>
                    <div className="notif-row-time">{timeAgo(n.createdAt)}</div>
                  </div>
                ))}
              </div>
            </>
          )}
        </div>
      )}

      {/* All Registrations */}
      {tab==='registrations' && (
        <div className="animate-fade">
          <div className="section-heading"><div><h2>My Registrations</h2><p>{registrations.length} total</p></div></div>
          {registrations.length===0 ? (
            <div className="empty-state"><h3>No registrations yet</h3><p>Register for events to see them here.</p></div>
          ) : (
            <div className="reg-list">{registrations.map(r=><RegistrationCard key={r.id} reg={r}/>)}</div>
          )}
        </div>
      )}

      {/* Notifications */}
      {tab==='notifications' && (
        <div className="animate-fade">
          <div className="section-heading"><div><h2>Notifications</h2></div></div>
          {notifications.length===0 ? (
            <div className="empty-state"><h3>No notifications</h3></div>
          ) : (
            <div style={{display:'flex',flexDirection:'column',gap:8}}>
              {notifications.map(n=>(
                <div key={n.id} className={`notif-row${!n.isRead?' unread':''}`}>
                  <div className="notif-row-title">{n.title}</div>
                  <div className="notif-row-msg">{n.message}</div>
                  <div className="notif-row-time">{timeAgo(n.createdAt)}</div>
                </div>
              ))}
            </div>
          )}
        </div>
      )}
    </div>
  )
}

function RegistrationCard({ reg }) {
  return (
    <Link to={`/events/${reg.eventId}`} className="reg-card">
      <div className="reg-card-left">
        <div className="reg-card-event">{reg.eventTitle}</div>
        <div className="reg-card-meta"><Calendar size={12}/>{formatDate(reg.eventStartTime)} · {formatTime(reg.eventStartTime)}</div>
        {reg.eventVenue&&<div className="reg-card-meta" style={{marginTop:2}}>📍 {reg.eventVenue}</div>}
      </div>
      <div className="reg-card-right">
        <span className={`badge ${getStatusBadge(reg.status)}`}>{getStatusLabel(reg.status)}</span>
        {reg.qrToken&&<div style={{fontSize:11,color:'var(--text-muted)',marginTop:6}}>QR: {reg.qrToken.slice(0,8)}...</div>}
      </div>
    </Link>
  )
}
