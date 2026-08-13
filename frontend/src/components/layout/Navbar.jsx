import { useState, useEffect, useRef } from 'react'
import { Link, useNavigate, useLocation } from 'react-router-dom'
import { Menu, X, Bell, ChevronDown, Calendar, LogOut, LayoutDashboard, Search } from 'lucide-react'
import { useAuth } from '../../context/AuthContext'
import { notificationsApi } from '../../services/api'
import { getInitials, timeAgo } from '../../utils/helpers'
import './Navbar.css'

export default function Navbar() {
  const { user, logout, isAdmin } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const [mobileOpen, setMobileOpen] = useState(false)
  const [userMenuOpen, setUserMenuOpen] = useState(false)
  const [notifOpen, setNotifOpen] = useState(false)
  const [unreadCount, setUnreadCount] = useState(0)
  const [notifications, setNotifications] = useState([])
  const [scrolled, setScrolled] = useState(false)
  const userMenuRef = useRef(null)
  const notifRef = useRef(null)

  useEffect(() => {
    const onScroll = () => setScrolled(window.scrollY > 20)
    window.addEventListener('scroll', onScroll)
    return () => window.removeEventListener('scroll', onScroll)
  }, [])

  useEffect(() => {
    setMobileOpen(false); setUserMenuOpen(false); setNotifOpen(false)
  }, [location.pathname])

  useEffect(() => {
    if (!user) return
    notificationsApi.getUnreadCount().then(r => setUnreadCount(r.data.data?.count || 0)).catch(() => {})
  }, [user])

  useEffect(() => {
    if (!notifOpen || !user) return
    notificationsApi.getAll(0, 5).then(r => {
      setNotifications(r.data.data?.content || [])
      setUnreadCount(0)
      notificationsApi.markAllRead().catch(() => {})
    }).catch(() => {})
  }, [notifOpen, user])

  useEffect(() => {
    const handler = e => {
      if (userMenuRef.current && !userMenuRef.current.contains(e.target)) setUserMenuOpen(false)
      if (notifRef.current && !notifRef.current.contains(e.target)) setNotifOpen(false)
    }
    document.addEventListener('mousedown', handler)
    return () => document.removeEventListener('mousedown', handler)
  }, [])

  const handleLogout = () => { logout(); navigate('/') }

  const navLinks = [
    { to: '/', label: 'Home', exact: true },
    { to: '/events', label: 'Events' },
    { to: '/departments', label: 'Departments' },
    ...(user ? [{ to: isAdmin ? '/admin' : '/student', label: 'Dashboard' }] : []),
  ]

  const isActive = (link) => link.exact ? location.pathname === link.to : location.pathname.startsWith(link.to) && link.to !== '/'

  return (
    <nav className={`navbar${scrolled ? ' navbar-scrolled' : ''}`}>
      <div className="navbar-inner container">
        <Link to="/" className="navbar-logo">
          <span className="logo-icon">◈</span>
          <span className="logo-text">CampusSync</span>
        </Link>

        <div className="navbar-links">
          {navLinks.map(l => (
            <Link key={l.to} to={l.to} className={`nav-link${isActive(l) ? ' active' : ''}`}>{l.label}</Link>
          ))}
        </div>

        <div className="navbar-right">
          <Link to="/events" className="nav-icon-btn" title="Search Events"><Search size={18} /></Link>
          {user ? (
            <>
              <div className="notif-wrap" ref={notifRef}>
                <button className="nav-icon-btn" onClick={() => setNotifOpen(o => !o)} title="Notifications">
                  <Bell size={18} />
                  {unreadCount > 0 && <span className="notif-dot" />}
                </button>
                {notifOpen && (
                  <div className="notif-dropdown animate-slide-up">
                    <div className="notif-header">
                      <span>Notifications</span>
                      <Link to="/notifications" className="notif-see-all">See all</Link>
                    </div>
                    {notifications.length === 0
                      ? <div className="notif-empty">No notifications yet</div>
                      : notifications.map(n => (
                        <div key={n.id} className={`notif-item${!n.isRead ? ' unread' : ''}`}>
                          <div className="notif-item-title">{n.title}</div>
                          <div className="notif-item-msg">{n.message}</div>
                          <div className="notif-item-time">{timeAgo(n.createdAt)}</div>
                        </div>
                      ))
                    }
                  </div>
                )}
              </div>
              <div className="user-menu-wrap" ref={userMenuRef}>
                <button className="user-menu-btn" onClick={() => setUserMenuOpen(o => !o)}>
                  <div className="avatar avatar-sm">{getInitials(user.name)}</div>
                  <span className="user-name">{user.name.split(' ')[0]}</span>
                  <ChevronDown size={14} />
                </button>
                {userMenuOpen && (
                  <div className="user-dropdown animate-slide-up">
                    <div className="user-dropdown-header">
                      <div className="avatar avatar-md">{getInitials(user.name)}</div>
                      <div>
                        <div className="user-dropdown-name">{user.name}</div>
                        <div className="user-dropdown-role">{user.role?.replace(/_/g, ' ')}</div>
                      </div>
                    </div>
                    <div className="dropdown-divider" />
                    <Link to={isAdmin ? '/admin' : '/student'} className="dropdown-item"><LayoutDashboard size={15} /> Dashboard</Link>
                    <Link to="/student/registrations" className="dropdown-item"><Calendar size={15} /> My Events</Link>
                    <div className="dropdown-divider" />
                    <button className="dropdown-item danger" onClick={handleLogout}><LogOut size={15} /> Sign Out</button>
                  </div>
                )}
              </div>
            </>
          ) : (
            <div className="auth-btns">
              <Link to="/login" className="btn btn-ghost btn-sm">Login</Link>
              <Link to="/register" className="btn btn-primary btn-sm">Sign Up</Link>
            </div>
          )}
        </div>

        <button className="mobile-menu-btn" onClick={() => setMobileOpen(o => !o)}>
          {mobileOpen ? <X size={22} /> : <Menu size={22} />}
        </button>
      </div>

      {mobileOpen && (
        <div className="mobile-menu animate-slide-up">
          {navLinks.map(l => (
            <Link key={l.to} to={l.to} className={`mobile-nav-link${isActive(l) ? ' active' : ''}`}>{l.label}</Link>
          ))}
          <div className="mobile-menu-divider" />
          {user ? (
            <>
              <div className="mobile-user-info">
                <div className="avatar avatar-sm">{getInitials(user.name)}</div>
                <div>
                  <div style={{fontSize:'14px',fontWeight:600}}>{user.name}</div>
                  <div style={{fontSize:'12px',color:'var(--text-muted)'}}>{user.email}</div>
                </div>
              </div>
              <Link to="/notifications" className="mobile-nav-link">Notifications {unreadCount > 0 && `(${unreadCount})`}</Link>
              <button className="mobile-nav-link danger-link" onClick={handleLogout}>Sign Out</button>
            </>
          ) : (
            <div className="mobile-auth">
              <Link to="/login" className="btn btn-secondary">Login</Link>
              <Link to="/register" className="btn btn-primary">Sign Up Free</Link>
            </div>
          )}
        </div>
      )}
    </nav>
  )
}
