import { useState, useEffect, useCallback } from 'react'
import { useSearchParams } from 'react-router-dom'
import { Search, Filter, SlidersHorizontal } from 'lucide-react'
import { eventsApi, categoriesApi, departmentsApi } from '../services/api'
import EventCard from '../components/events/EventCard'
import './EventsPage.css'

export default function EventsPage() {
  const [searchParams, setSearchParams] = useSearchParams()
  const [events, setEvents] = useState([])
  const [categories, setCategories] = useState([])
  const [departments, setDepartments] = useState([])
  const [loading, setLoading] = useState(true)
  const [total, setTotal] = useState(0)
  const [page, setPage] = useState(0)
  const [search, setSearch] = useState(searchParams.get('q')||'')
  const [catFilter, setCatFilter] = useState(searchParams.get('category')||'')
  const [deptFilter, setDeptFilter] = useState(searchParams.get('dept')||'')
  const [sortBy, setSortBy] = useState('startTime')
  const totalPages = Math.ceil(total / 9)

  useEffect(() => {
    categoriesApi.getAll().then(r=>setCategories(r.data.data||[])).catch(()=>{})
    departmentsApi.getAll().then(r=>setDepartments(r.data.data||[])).catch(()=>{})
  },[])

  const fetchEvents = useCallback(() => {
    setLoading(true)
    const req = search
      ? eventsApi.search(search, page, 9)
      : eventsApi.getPublic(page, 9, sortBy)
    req.then(r => {
      const data = r.data.data
      setEvents(data?.content || data || [])
      setTotal(data?.totalElements || (data?.length||0))
    }).catch(()=>{}).finally(()=>setLoading(false))
  },[search, page, sortBy])

  useEffect(() => { fetchEvents() },[fetchEvents])

  const filteredEvents = events.filter(ev => {
    if (catFilter && String(ev.categoryId) !== String(catFilter)) return false
    if (deptFilter && String(ev.departmentId) !== String(deptFilter)) return false
    return true
  })

  const handleSearch = e => { e.preventDefault(); setPage(0); fetchEvents() }

  return (
    <div className="events-page container">
      <div className="events-header page-header">
        <h1 className="page-title">All Events</h1>
        <p className="page-subtitle">Browse and register for events happening at RBU</p>
      </div>

      <div className="events-filters">
        <form onSubmit={handleSearch} className="search-bar filter-search">
          <Search size={16} className="search-icon"/>
          <input className="form-input" placeholder="Search events..." value={search}
            onChange={e=>setSearch(e.target.value)}/>
        </form>
        <select className="form-input filter-select" value={catFilter} onChange={e=>{setCatFilter(e.target.value);setPage(0)}}>
          <option value="">All Categories</option>
          {categories.map(c=><option key={c.id} value={c.id}>{c.name}</option>)}
        </select>
        <select className="form-input filter-select" value={deptFilter} onChange={e=>{setDeptFilter(e.target.value);setPage(0)}}>
          <option value="">All Departments</option>
          {departments.map(d=><option key={d.id} value={d.id}>{d.code} — {d.name}</option>)}
        </select>
        <select className="form-input filter-select" value={sortBy} onChange={e=>{setSortBy(e.target.value);setPage(0)}}>
          <option value="startTime">Date (Soonest)</option>
          <option value="title">Name (A-Z)</option>
        </select>
        <button type="button" className="btn btn-secondary btn-sm" onClick={()=>{setSearch('');setCatFilter('');setDeptFilter('');setPage(0)}}>
          Clear
        </button>
      </div>

      {loading ? (
        <div className="loading-screen"><div className="spinner"/></div>
      ) : filteredEvents.length === 0 ? (
        <div className="empty-state">
          <div style={{fontSize:48,marginBottom:16}}>🔍</div>
          <h3>No events found</h3>
          <p>Try adjusting your filters or search terms</p>
        </div>
      ) : (
        <>
          <div className="events-count">Showing {filteredEvents.length} event{filteredEvents.length!==1?'s':''}</div>
          <div className="events-grid">
            {filteredEvents.map(ev=><EventCard key={ev.id} event={ev}/>)}
          </div>
          {totalPages > 1 && (
            <div className="pagination">
              <button className="page-btn" onClick={()=>setPage(p=>p-1)} disabled={page===0}>←</button>
              {Array.from({length:totalPages},(_,i)=>(
                <button key={i} className={`page-btn${page===i?' active':''}`} onClick={()=>setPage(i)}>{i+1}</button>
              ))}
              <button className="page-btn" onClick={()=>setPage(p=>p+1)} disabled={page>=totalPages-1}>→</button>
            </div>
          )}
        </>
      )}
    </div>
  )
}
