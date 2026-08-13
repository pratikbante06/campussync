import { useState, useEffect } from 'react'
import { Link } from 'react-router-dom'
import { Calendar, MapPin, Users, ArrowRight, Zap, Star, Clock } from 'lucide-react'
import { eventsApi, departmentsApi, categoriesApi } from '../services/api'
import EventCard from '../components/events/EventCard'
import { formatDate, formatTime, getCategoryClass } from '../utils/helpers'
import './HomePage.css'

const CAT_ICONS = {Technical:'💻',Cultural:'🎭',Sports:'🏆',Academic:'📚',Career:'💼',Social:'❤️',Workshop:'🔧'}
const CAT_BG = {Technical:'rgba(99,102,241,0.15)',Cultural:'rgba(236,72,153,0.15)',Sports:'rgba(245,158,11,0.15)',Academic:'rgba(16,185,129,0.15)',Career:'rgba(59,130,246,0.15)',Social:'rgba(244,63,94,0.15)',Workshop:'rgba(139,92,246,0.15)'}

export default function HomePage() {
  const [featured, setFeatured] = useState([])
  const [upcoming, setUpcoming] = useState([])
  const [departments, setDepartments] = useState([])
  const [categories, setCategories] = useState([])
  const [stats, setStats] = useState({})
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    Promise.all([
      eventsApi.getFeatured(),
      eventsApi.getUpcoming(6),
      departmentsApi.getAll(),
      categoriesApi.getAll(),
      eventsApi.getStats(),
    ]).then(([f,u,d,c,s]) => {
      setFeatured(f.data.data||[])
      setUpcoming(u.data.data||[])
      setDepartments(d.data.data||[])
      setCategories(c.data.data||[])
      setStats(s.data.data||{})
    }).catch(()=>{}).finally(()=>setLoading(false))
  },[])

  const heroEvent = featured[0]
  const sideEvents = featured.slice(1,3)
  const gridEvents = upcoming.slice(0,3)

  if(loading) return <div className="loading-screen"><div className="spinner"/><p>Loading CampusSync...</p></div>

  return (
    <div className="animate-fade">
      {/* Hero */}
      <section className="hero">
        <div className="hero-bg"><div className="hero-gradient"/><div className="hero-grid"/></div>
        <div className="hero-content container">
          <div className="hero-eyebrow"><Zap size={14}/>RBU's Official Event Platform</div>
          <h1 className="hero-title">Your Campus.<br/><span className="gradient-text">Your Events.</span><br/>All in One Place.</h1>
          <p className="hero-subtitle">Discover hackathons, cultural fests, workshops, and more at Ramdeobaba University. Register instantly, track attendance, and never miss what matters.</p>
          <div className="hero-cta">
            <Link to="/events" className="btn btn-primary btn-lg">Browse Events <ArrowRight size={18}/></Link>
            <Link to="/register" className="btn btn-secondary btn-lg">Join CampusSync</Link>
          </div>
          <div className="hero-stats">
            {[{num:stats.totalEvents||'12+',label:'Active Events'},{num:stats.totalStudents||'500+',label:'Students'},{num:stats.totalDepartments||'6',label:'Departments'},{num:stats.totalRegistrations||'200+',label:'Registrations'}].map((s,i)=>(
              <div key={i}><div className="hero-stat-num">{s.num}</div><div className="hero-stat-label">{s.label}</div></div>
            ))}
          </div>
        </div>
      </section>

      {/* Categories */}
      <section className="section-sm">
        <div className="container">
          <div className="section-heading">
            <div><h2>Browse by Category</h2><p>Find events that match your interests</p></div>
            <Link to="/events" className="btn btn-ghost btn-sm">View all <ArrowRight size={14}/></Link>
          </div>
          <div className="categories-strip">
            {categories.map(cat=>(
              <Link key={cat.id} to={`/events?category=${cat.id}`} className="cat-card">
                <div className="cat-icon" style={{background:CAT_BG[cat.name]||'var(--accent-dim)'}}>{CAT_ICONS[cat.name]||'📌'}</div>
                <div className="cat-name">{cat.name}</div>
              </Link>
            ))}
          </div>
        </div>
      </section>

      {/* Announcement */}
      <div className="container">
        <div className="announce-strip">
          <span className="strip-tag">🔥 Hot</span>
          <span className="strip-text">HackIndia 2025 registrations are now open! ₹2 Lakh prize pool — teams of 2–4 students.</span>
          <Link to="/events" className="strip-link">Register now →</Link>
        </div>
      </div>

      {/* Featured */}
      {(heroEvent||sideEvents.length>0)&&(
        <section className="section-sm">
          <div className="container">
            <div className="section-heading">
              <div><h2>⭐ Featured Events</h2><p>Hand-picked highlights from across campus</p></div>
              <Link to="/events" className="btn btn-ghost btn-sm">See all <ArrowRight size={14}/></Link>
            </div>
            <div className="events-3col">
              {heroEvent&&(
                <Link to={`/events/${heroEvent.id}`} className="featured-big">
                  <div className="featured-big-img">{heroEvent.imageUrl?<img src={heroEvent.imageUrl} alt={heroEvent.title}/>:<div style={{width:'100%',height:'100%',background:'var(--bg-elevated)'}}/>}</div>
                  <div className="featured-big-overlay"/>
                  <div className="featured-big-body">
                    <div className="flex gap-2" style={{flexWrap:'wrap'}}>
                      <span className="badge badge-warning"><Star size={10}/> Featured</span>
                      {heroEvent.categoryName&&<span className={`badge ${getCategoryClass(heroEvent.categoryName)}`}>{heroEvent.categoryName}</span>}
                    </div>
                    <div className="featured-big-title">{heroEvent.title}</div>
                    <div className="featured-big-desc">{heroEvent.shortDescription||heroEvent.description}</div>
                    <div className="featured-big-meta">
                      <span className="featured-meta-item"><Calendar size={12}/>{formatDate(heroEvent.startTime)}</span>
                      <span className="featured-meta-item"><Clock size={12}/>{formatTime(heroEvent.startTime)}</span>
                      <span className="featured-meta-item"><MapPin size={12}/>{heroEvent.venue}</span>
                    </div>
                  </div>
                </Link>
              )}
              <div className="featured-side">
                {sideEvents.map(ev=>(
                  <Link key={ev.id} to={`/events/${ev.id}`} className="side-event-card">
                    <div className="flex gap-2">{ev.categoryName&&<span className={`badge ${getCategoryClass(ev.categoryName)}`}>{ev.categoryName}</span>}</div>
                    <div className="side-event-title">{ev.title}</div>
                    <div className="side-event-meta"><Calendar size={12}/>{formatDate(ev.startTime)} · {formatTime(ev.startTime)}</div>
                    <div className="side-event-meta"><MapPin size={12}/>{ev.venue}</div>
                    {ev.maxCapacity&&<div><div className="progress-bar"><div className="progress-fill" style={{width:`${Math.min(100,Math.round(((ev.registeredCount||0)/ev.maxCapacity)*100))}%`}}/></div><div style={{fontSize:11,color:'var(--text-muted)',marginTop:4}}>{ev.registeredCount||0}/{ev.maxCapacity} registered</div></div>}
                  </Link>
                ))}
              </div>
            </div>
          </div>
        </section>
      )}

      {/* Upcoming Grid */}
      {gridEvents.length>0&&(
        <section className="section-sm">
          <div className="container">
            <div className="section-heading">
              <div><h2>Upcoming Events</h2><p>Don't miss out — register before spots fill up</p></div>
              <Link to="/events" className="btn btn-ghost btn-sm">View all <ArrowRight size={14}/></Link>
            </div>
            <div className="events-3col">{gridEvents.map(ev=><EventCard key={ev.id} event={ev}/>)}</div>
          </div>
        </section>
      )}

      {/* Departments */}
      {departments.length>0&&(
        <section className="section-sm">
          <div className="container">
            <div className="section-heading">
              <div><h2>Departments</h2><p>Events organized by RBU's academic departments</p></div>
              <Link to="/departments" className="btn btn-ghost btn-sm">All departments <ArrowRight size={14}/></Link>
            </div>
            <div className="dept-grid">
              {departments.slice(0,6).map(d=>(
                <Link key={d.id} to={`/events?dept=${d.id}`} className="dept-card">
                  <div className="dept-card-code">{d.code}</div>
                  <div className="dept-card-name">{d.name}</div>
                  <div className="dept-card-head">{d.headName}</div>
                  <div className="dept-card-stats">
                    <div className="dept-stat"><span>{d.studentCount||0}</span> students</div>
                    <div className="dept-stat"><span>{d.eventCount||0}</span> events</div>
                  </div>
                </Link>
              ))}
            </div>
          </div>
        </section>
      )}

      {/* CTA */}
      <section className="section-sm">
        <div className="container">
          <div className="cta-banner">
            <h2>Ready to Join the <span className="gradient-text">Action?</span></h2>
            <p>Create your free CampusSync account and start registering for events at RBU today.</p>
            <div className="cta-banner-btns">
              <Link to="/register" className="btn btn-primary btn-lg">Create Free Account</Link>
              <Link to="/events" className="btn btn-secondary btn-lg">Explore Events</Link>
            </div>
          </div>
        </div>
      </section>
    </div>
  )
}
