import { useState, useEffect } from 'react'
import { Bell, CheckCheck } from 'lucide-react'
import toast from 'react-hot-toast'
import { notificationsApi } from '../services/api'
import { timeAgo } from '../utils/helpers'

const TYPE_ICON = {
  EVENT_CREATED:'🎉', EVENT_UPDATED:'📝', EVENT_CANCELLED:'❌',
  REGISTRATION_CONFIRMED:'✅', REMINDER:'⏰', ATTENDANCE_CONFIRMED:'🎯',
  FEEDBACK_REQUEST:'📋', SYSTEM:'🔔',
}

export default function NotificationsPage() {
  const [notifications, setNotifications] = useState([])
  const [loading, setLoading] = useState(true)
  const [page, setPage] = useState(0)
  const [totalPages, setTotalPages] = useState(1)

  const fetchNotifs = (p=0) => {
    setLoading(true)
    notificationsApi.getAll(p,15).then(r=>{
      const d=r.data.data
      setNotifications(d?.content||[])
      setTotalPages(d?.totalPages||1)
    }).catch(()=>{}).finally(()=>setLoading(false))
  }

  useEffect(()=>fetchNotifs(0),[])

  const handleMarkAll = async () => {
    await notificationsApi.markAllRead().catch(()=>{})
    setNotifications(n=>n.map(x=>({...x,isRead:true})))
    toast.success('All notifications marked as read.')
  }

  return (
    <div className="container animate-fade" style={{padding:'40px 0 80px'}}>
      <div className="page-header">
        <div style={{display:'flex',alignItems:'center',justifyContent:'space-between',flexWrap:'wrap',gap:12}}>
          <div><h1 className="page-title">Notifications</h1><p className="page-subtitle">Your recent activity and alerts</p></div>
          <button className="btn btn-secondary btn-sm" onClick={handleMarkAll}><CheckCheck size={14}/> Mark all read</button>
        </div>
      </div>
      {loading ? <div className="loading-screen"><div className="spinner"/></div>
      : notifications.length===0 ? (
        <div className="empty-state">
          <div style={{fontSize:48,marginBottom:12}}>🔔</div>
          <h3>No notifications yet</h3>
          <p>Register for events to receive updates and reminders here.</p>
        </div>
      ) : (
        <>
          <div style={{display:'flex',flexDirection:'column',gap:8}}>
            {notifications.map(n=>(
              <div key={n.id} className="card" style={{padding:'16px 20px',display:'flex',gap:16,alignItems:'flex-start',borderLeft:!n.isRead?'3px solid var(--accent)':'none',background:!n.isRead?'rgba(99,102,241,0.05)':'var(--bg-card)'}}>
                <div style={{fontSize:24,flexShrink:0,marginTop:2}}>{TYPE_ICON[n.type]||'🔔'}</div>
                <div style={{flex:1}}>
                  <div style={{fontSize:15,fontWeight:600,color:'var(--text-primary)',marginBottom:4}}>{n.title}</div>
                  <div style={{fontSize:13,color:'var(--text-secondary)',lineHeight:1.55}}>{n.message}</div>
                  <div style={{fontSize:11,color:'var(--text-muted)',marginTop:8}}>{timeAgo(n.createdAt)}</div>
                </div>
                {!n.isRead&&<div style={{width:8,height:8,borderRadius:'50%',background:'var(--accent)',flexShrink:0,marginTop:6}}/>}
              </div>
            ))}
          </div>
          {totalPages>1&&(
            <div className="pagination">
              <button className="page-btn" disabled={page===0} onClick={()=>{setPage(p=>p-1);fetchNotifs(page-1)}}>←</button>
              {Array.from({length:totalPages},(_,i)=><button key={i} className={`page-btn${page===i?' active':''}`} onClick={()=>{setPage(i);fetchNotifs(i)}}>{i+1}</button>)}
              <button className="page-btn" disabled={page>=totalPages-1} onClick={()=>{setPage(p=>p+1);fetchNotifs(page+1)}}>→</button>
            </div>
          )}
        </>
      )}
    </div>
  )
}
