import { useState, useEffect } from 'react'
import { useParams, Link, useNavigate } from 'react-router-dom'
import { Calendar, MapPin, Users, Clock, Tag, ArrowLeft, CheckCircle, AlertCircle } from 'lucide-react'
import toast from 'react-hot-toast'
import { eventsApi, registrationsApi } from '../services/api'
import { useAuth } from '../context/AuthContext'
import { formatDate, formatDateTime, formatTime, getCategoryClass, getStatusBadge, getStatusLabel, handleApiError, isRegistrationOpen } from '../utils/helpers'
import './EventDetailPage.css'

export default function EventDetailPage() {
  const { id } = useParams()
  const { user } = useAuth()
  const navigate = useNavigate()
  const [event, setEvent] = useState(null)
  const [loading, setLoading] = useState(true)
  const [registering, setRegistering] = useState(false)
  const [cancelling, setCancelling] = useState(false)

  useEffect(() => {
    eventsApi.getById(id).then(r => setEvent(r.data.data)).catch(()=>navigate('/events')).finally(()=>setLoading(false))
  },[id])

  const handleRegister = async () => {
    if (!user) { navigate('/login'); return }
    setRegistering(true)
    try {
      await registrationsApi.register(id)
      toast.success('🎉 Registered successfully! Check your notifications for QR code.')
      setEvent(e => ({...e, isRegistered:true, registeredCount:(e.registeredCount||0)+1}))
    } catch(err) {
      toast.error(handleApiError(err))
    } finally { setRegistering(false) }
  }

  const handleCancel = async () => {
    if (!window.confirm('Cancel your registration for this event?')) return
    setCancelling(true)
    try {
      await registrationsApi.cancel(id)
      toast.success('Registration cancelled.')
      setEvent(e => ({...e, isRegistered:false, registeredCount:Math.max(0,(e.registeredCount||1)-1)}))
    } catch(err) {
      toast.error(handleApiError(err))
    } finally { setCancelling(false) }
  }

  if (loading) return <div className="loading-screen"><div className="spinner"/></div>
  if (!event) return null

  const regOpen = isRegistrationOpen(event.registrationDeadline)
  const isFull = event.maxCapacity && event.registeredCount >= event.maxCapacity
  const isPast = event.status === 'COMPLETED' || event.status === 'CANCELLED'
  const tags = event.tags ? event.tags.split(',').map(t=>t.trim()).filter(Boolean) : []
  const fillPct = event.maxCapacity ? Math.min(100,Math.round(((event.registeredCount||0)/event.maxCapacity)*100)) : 0

  return (
    <div className="event-detail container animate-fade">
      <Link to="/events" className="btn btn-ghost btn-sm" style={{marginBottom:24,display:'inline-flex'}}>
        <ArrowLeft size={16}/> Back to Events
      </Link>

      {/* Hero image */}
      <div className="event-hero">
        {event.imageUrl ? <img src={event.imageUrl} alt={event.title}/> : <div style={{width:'100%',height:'100%',background:'linear-gradient(135deg,var(--bg-elevated),var(--bg-hover))'}}/>}
        <div className="event-hero-overlay"/>
        <div className="event-hero-badges">
          {event.isFeatured&&<span className="badge badge-warning">⭐ Featured</span>}
          <span className={`badge ${getStatusBadge(event.status)}`}>{getStatusLabel(event.status)}</span>
          {event.categoryName&&<span className={`badge ${getCategoryClass(event.categoryName)}`}>{event.categoryName}</span>}
        </div>
      </div>

      <div className="event-layout">
        {/* Main content */}
        <div className="event-main">
          <h1 className="event-title">{event.title}</h1>

          <div className="event-meta-row">
            <div className="event-meta-item">
              <div className="event-meta-icon"><Calendar size={16}/></div>
              <div><div className="event-meta-label">Date</div><div className="event-meta-value">{formatDate(event.startTime)}</div></div>
            </div>
            <div className="event-meta-item">
              <div className="event-meta-icon"><Clock size={16}/></div>
              <div><div className="event-meta-label">Time</div><div className="event-meta-value">{formatTime(event.startTime)} – {formatTime(event.endTime)}</div></div>
            </div>
            <div className="event-meta-item">
              <div className="event-meta-icon"><MapPin size={16}/></div>
              <div><div className="event-meta-label">Venue</div><div className="event-meta-value">{event.venue}</div></div>
            </div>
            <div className="event-meta-item">
              <div className="event-meta-icon"><Users size={16}/></div>
              <div><div className="event-meta-label">Organizer</div><div className="event-meta-value">{event.organizerName}</div></div>
            </div>
          </div>

          <div className="event-section-title">About This Event</div>
          <p className="event-desc">{event.description}</p>

          {event.eligibilityRules?.length > 0 && (
            <>
              <div className="event-section-title">Eligibility</div>
              <div className="eligibility-list">
                {event.eligibilityRules.map((rule,i) => (
                  <div key={i} className="eligibility-item">
                    {rule.departmentName && <span>Department: <strong>{rule.departmentName}</strong> · </span>}
                    {rule.yearOfStudy && <span>Year: <strong>{rule.yearOfStudy}</strong> · </span>}
                    {rule.branch && <span>Branch: <strong>{rule.branch}</strong> · </span>}
                    {rule.course && <span>Course: <strong>{rule.course}</strong></span>}
                    {rule.customCriteria && <span>{rule.customCriteria}</span>}
                  </div>
                ))}
              </div>
            </>
          )}

          {tags.length > 0 && (
            <div style={{marginTop:24}}>
              <div className="event-section-title">Tags</div>
              <div className="tags-row">{tags.map(t=><span key={t} className="tag"><Tag size={11}/> {t}</span>)}</div>
            </div>
          )}

          {event.departmentName && (
            <div style={{marginTop:24,padding:'16px',background:'var(--bg-card)',borderRadius:'var(--radius-md)',border:'1px solid var(--border)',fontSize:14,color:'var(--text-secondary)'}}>
              🏛️ Organized by <strong style={{color:'var(--text-primary)'}}>{event.departmentName}</strong> Department
            </div>
          )}
        </div>

        {/* Sidebar */}
        <div className="event-sidebar">
          <div className="sidebar-card">
            <div className="sidebar-price">FREE</div>
            <div className="sidebar-free-tag">No registration fee</div>

            {event.maxCapacity && (
              <>
                <div style={{marginBottom:12}}>
                  <div style={{display:'flex',justifyContent:'space-between',fontSize:13,marginBottom:6}}>
                    <span style={{color:'var(--text-muted)'}}>Seats filled</span>
                    <span style={{fontWeight:600,color:fillPct>=90?'var(--rose)':fillPct>=70?'var(--amber)':'var(--emerald)'}}>{fillPct}%</span>
                  </div>
                  <div className="progress-bar">
                    <div className={`progress-fill ${fillPct>=90?'rose':fillPct>=70?'amber':'green'}`} style={{width:`${fillPct}%`}}/>
                  </div>
                </div>
                <div className="sidebar-stat"><span className="sidebar-stat-label">Capacity</span><span className="sidebar-stat-value">{event.maxCapacity}</span></div>
                <div className="sidebar-stat"><span className="sidebar-stat-label">Registered</span><span className="sidebar-stat-value">{event.registeredCount||0}</span></div>
                <div className="sidebar-stat"><span className="sidebar-stat-label">Available</span><span className="sidebar-stat-value" style={{color:'var(--emerald)'}}>{Math.max(0,event.maxCapacity-(event.registeredCount||0))}</span></div>
              </>
            )}

            {event.registrationDeadline && (
              <div className="sidebar-stat">
                <span className="sidebar-stat-label">Register by</span>
                <span className="sidebar-stat-value" style={{fontSize:12}}>{formatDateTime(event.registrationDeadline)}</span>
              </div>
            )}

            <div style={{height:1,background:'var(--border)',margin:'16px 0'}}/>

            {/* Action button */}
            {isPast ? (
              <div style={{textAlign:'center',color:'var(--text-muted)',fontSize:14,padding:'12px 0'}}>This event has ended.</div>
            ) : !regOpen ? (
              <div style={{background:'var(--rose-dim)',border:'1px solid rgba(244,63,94,0.25)',borderRadius:'var(--radius-md)',padding:12,fontSize:13,color:'var(--rose)',textAlign:'center'}}>
                <AlertCircle size={14} style={{verticalAlign:'middle',marginRight:6}}/>Registration closed
              </div>
            ) : isFull && !event.isRegistered ? (
              <div style={{background:'var(--amber-dim)',border:'1px solid rgba(245,158,11,0.25)',borderRadius:'var(--radius-md)',padding:12,fontSize:13,color:'var(--amber)',textAlign:'center'}}>
                Event is full
              </div>
            ) : event.isRegistered ? (
              <div>
                <div style={{background:'var(--emerald-dim)',border:'1px solid rgba(16,185,129,0.25)',borderRadius:'var(--radius-md)',padding:12,fontSize:13,color:'var(--emerald)',textAlign:'center',marginBottom:12}}>
                  <CheckCircle size={14} style={{verticalAlign:'middle',marginRight:6}}/>You are registered!
                </div>
                <button className="btn btn-danger" style={{width:'100%'}} onClick={handleCancel} disabled={cancelling}>
                  {cancelling?<><div className="spinner-sm spinner"/>Cancelling...</>:'Cancel Registration'}
                </button>
              </div>
            ) : !user ? (
              <Link to="/login" className="btn btn-primary" style={{width:'100%',justifyContent:'center'}}>Login to Register</Link>
            ) : (
              <button className="btn btn-primary" style={{width:'100%'}} onClick={handleRegister} disabled={registering}>
                {registering?<><div className="spinner-sm spinner"/>Registering...</>:'Register Now →'}
              </button>
            )}
          </div>

          {/* QR code display after registration */}
          {event.isRegistered && (
            <div className="sidebar-card">
              <div className="event-section-title" style={{marginBottom:12}}>Your QR Code</div>
              <div className="qr-section">
                <div style={{fontSize:48,marginBottom:8}}>📱</div>
                <div className="qr-label">Show this at the event entrance for check-in.</div>
                <div style={{marginTop:12,fontSize:12,color:'var(--text-muted)'}}>QR code is sent to your notifications.</div>
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  )
}
