import { useState, useEffect } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import toast from 'react-hot-toast'
import { eventsApi, categoriesApi, departmentsApi } from '../services/api'
import { useAuth } from '../context/AuthContext'
import { handleApiError } from '../utils/helpers'
import './CreateEventPage.css'

const defaultForm = {
  title:'',description:'',shortDescription:'',venue:'',startTime:'',endTime:'',
  registrationDeadline:'',maxCapacity:'',categoryId:'',departmentId:'',
  status:'PUBLISHED',visibility:'PUBLIC',isFeatured:false,tags:'',
  expectedAttendance:'',foodRequired:false,seatingCapacity:'',budgetAllocated:'',
  imageUrl:'',
}

export default function CreateEventPage({ edit }) {
  const { id } = useParams()
  const { user } = useAuth()
  const navigate = useNavigate()
  const [form, setForm] = useState(defaultForm)
  const [categories, setCategories] = useState([])
  const [departments, setDepartments] = useState([])
  const [loading, setLoading] = useState(false)
  const [fetching, setFetching] = useState(!!edit)
  const set = (k,v) => setForm(f=>({...f,[k]:v}))

  useEffect(() => {
    categoriesApi.getAll().then(r=>setCategories(r.data.data||[])).catch(()=>{})
    departmentsApi.getAll().then(r=>setDepartments(r.data.data||[])).catch(()=>{})
    if(edit && id) {
      eventsApi.getById(id).then(r=>{
        const ev=r.data.data
        setForm({
          ...defaultForm,...ev,
          categoryId:ev.categoryId||'',departmentId:ev.departmentId||'',
          startTime:ev.startTime?.slice(0,16)||'',endTime:ev.endTime?.slice(0,16)||'',
          registrationDeadline:ev.registrationDeadline?.slice(0,16)||'',
          maxCapacity:ev.maxCapacity||'',expectedAttendance:ev.expectedAttendance||'',
          seatingCapacity:ev.seatingCapacity||'',budgetAllocated:ev.budgetAllocated||'',
        })
      }).catch(()=>navigate('/admin')).finally(()=>setFetching(false))
    }
  },[edit,id])

  const handleSubmit = async e => {
    e.preventDefault()
    setLoading(true)
    try {
      const payload={...form,
        categoryId:form.categoryId||null,departmentId:form.departmentId||null,
        maxCapacity:form.maxCapacity?parseInt(form.maxCapacity):null,
        expectedAttendance:form.expectedAttendance?parseInt(form.expectedAttendance):null,
        seatingCapacity:form.seatingCapacity?parseInt(form.seatingCapacity):null,
        budgetAllocated:form.budgetAllocated?parseFloat(form.budgetAllocated):null,
      }
      if(edit) { await eventsApi.update(id,payload); toast.success('Event updated!') }
      else { await eventsApi.create(payload); toast.success('Event created successfully! 🎉') }
      navigate('/admin?tab=events')
    } catch(err){ toast.error(handleApiError(err)) }
    finally { setLoading(false) }
  }

  if(fetching) return <div className="loading-screen"><div className="spinner"/></div>

  return (
    <div className="create-event container animate-fade">
      <div className="page-header">
        <h1 className="page-title">{edit?'Edit Event':'Create New Event'}</h1>
        <p className="page-subtitle">{edit?'Update event details below':'Fill in the details to publish a new event'}</p>
      </div>
      <form onSubmit={handleSubmit} className="event-form">
        <div className="form-section">
          <div className="form-section-title">Basic Information</div>
          <div className="form-group">
            <label className="form-label">Event Title *</label>
            <input className="form-input" required value={form.title} onChange={e=>set('title',e.target.value)} placeholder="e.g. HackIndia 2025 — National Hackathon"/>
          </div>
          <div className="form-group">
            <label className="form-label">Short Description</label>
            <input className="form-input" value={form.shortDescription} onChange={e=>set('shortDescription',e.target.value)} placeholder="One-line description shown on cards"/>
          </div>
          <div className="form-group">
            <label className="form-label">Full Description *</label>
            <textarea className="form-input" required rows={5} value={form.description} onChange={e=>set('description',e.target.value)} placeholder="Detailed event description..."/>
          </div>
          <div className="create-grid-2">
            <div className="form-group">
              <label className="form-label">Category</label>
              <select className="form-input" value={form.categoryId} onChange={e=>set('categoryId',e.target.value)}>
                <option value="">Select category</option>
                {categories.map(c=><option key={c.id} value={c.id}>{c.name}</option>)}
              </select>
            </div>
            <div className="form-group">
              <label className="form-label">Department</label>
              <select className="form-input" value={form.departmentId} onChange={e=>set('departmentId',e.target.value)}>
                <option value="">All Departments (Public)</option>
                {departments.map(d=><option key={d.id} value={d.id}>{d.code} — {d.name}</option>)}
              </select>
            </div>
          </div>
          <div className="form-group">
            <label className="form-label">Cover Image URL</label>
            <input className="form-input" value={form.imageUrl} onChange={e=>set('imageUrl',e.target.value)} placeholder="https://images.unsplash.com/..."/>
            {form.imageUrl&&<img src={form.imageUrl} alt="preview" style={{marginTop:8,borderRadius:'var(--radius-md)',maxHeight:120,objectFit:'cover',width:'100%'}} onError={e=>e.target.style.display='none'}/>}
          </div>
        </div>

        <div className="form-section">
          <div className="form-section-title">Date, Time & Venue</div>
          <div className="form-group">
            <label className="form-label">Venue *</label>
            <input className="form-input" required value={form.venue} onChange={e=>set('venue',e.target.value)} placeholder="e.g. Main Auditorium, Block A, RBU"/>
          </div>
          <div className="create-grid-2">
            <div className="form-group">
              <label className="form-label">Start Date & Time *</label>
              <input className="form-input" type="datetime-local" required value={form.startTime} onChange={e=>set('startTime',e.target.value)}/>
            </div>
            <div className="form-group">
              <label className="form-label">End Date & Time *</label>
              <input className="form-input" type="datetime-local" required value={form.endTime} onChange={e=>set('endTime',e.target.value)}/>
            </div>
          </div>
          <div className="form-group">
            <label className="form-label">Registration Deadline</label>
            <input className="form-input" type="datetime-local" value={form.registrationDeadline} onChange={e=>set('registrationDeadline',e.target.value)}/>
          </div>
        </div>

        <div className="form-section">
          <div className="form-section-title">Capacity & Resources</div>
          <div className="create-grid-3">
            <div className="form-group">
              <label className="form-label">Max Capacity</label>
              <input className="form-input" type="number" min="1" value={form.maxCapacity} onChange={e=>set('maxCapacity',e.target.value)} placeholder="200"/>
            </div>
            <div className="form-group">
              <label className="form-label">Expected Attendance</label>
              <input className="form-input" type="number" min="0" value={form.expectedAttendance} onChange={e=>set('expectedAttendance',e.target.value)} placeholder="180"/>
            </div>
            <div className="form-group">
              <label className="form-label">Budget (₹)</label>
              <input className="form-input" type="number" min="0" value={form.budgetAllocated} onChange={e=>set('budgetAllocated',e.target.value)} placeholder="50000"/>
            </div>
          </div>
          <div className="checkbox-row">
            <label className="checkbox-label"><input type="checkbox" checked={form.foodRequired} onChange={e=>set('foodRequired',e.target.checked)}/> Food / Refreshments required</label>
            <label className="checkbox-label"><input type="checkbox" checked={form.isFeatured} onChange={e=>set('isFeatured',e.target.checked)}/> Mark as Featured</label>
          </div>
        </div>

        <div className="form-section">
          <div className="form-section-title">Visibility & Tags</div>
          <div className="create-grid-2">
            <div className="form-group">
              <label className="form-label">Status</label>
              <select className="form-input" value={form.status} onChange={e=>set('status',e.target.value)}>
                <option value="DRAFT">Draft</option><option value="PUBLISHED">Published</option><option value="CANCELLED">Cancelled</option>
              </select>
            </div>
            <div className="form-group">
              <label className="form-label">Visibility</label>
              <select className="form-input" value={form.visibility} onChange={e=>set('visibility',e.target.value)}>
                <option value="PUBLIC">Public</option><option value="DEPARTMENT_SPECIFIC">Department Only</option><option value="INVITE_ONLY">Invite Only</option>
              </select>
            </div>
          </div>
          <div className="form-group">
            <label className="form-label">Tags (comma-separated)</label>
            <input className="form-input" value={form.tags} onChange={e=>set('tags',e.target.value)} placeholder="hackathon, coding, prizes"/>
          </div>
        </div>

        <div className="form-actions">
          <button type="button" className="btn btn-secondary btn-lg" onClick={()=>navigate('/admin')}>Cancel</button>
          <button type="submit" className="btn btn-primary btn-lg" disabled={loading}>
            {loading?<><div className="spinner-sm spinner"/>{edit?'Saving...':'Creating...'}</>:edit?'Save Changes':'Publish Event'}
          </button>
        </div>
      </form>
    </div>
  )
}
