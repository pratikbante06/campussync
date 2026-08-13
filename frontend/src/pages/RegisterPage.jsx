import { useState, useEffect } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import toast from 'react-hot-toast'
import { useAuth } from '../context/AuthContext'
import { departmentsApi } from '../services/api'
import { handleApiError } from '../utils/helpers'
import './auth.css'

export default function RegisterPage() {
  const { register } = useAuth()
  const navigate = useNavigate()
  const [departments, setDepartments] = useState([])
  const [loading, setLoading] = useState(false)
  const [form, setForm] = useState({name:'',email:'',password:'',departmentId:'',rollNumber:'',yearOfStudy:'',branch:'',phoneNumber:''})
  const set = (k,v) => setForm(f=>({...f,[k]:v}))

  useEffect(()=>{ departmentsApi.getAll().then(r=>setDepartments(r.data.data||[])).catch(()=>{}) },[])

  const handleSubmit = async e => {
    e.preventDefault()
    if(form.password.length < 6){toast.error('Password must be at least 6 characters');return}
    setLoading(true)
    try {
      const payload = {...form,role:'STUDENT',departmentId:form.departmentId||null,yearOfStudy:form.yearOfStudy?parseInt(form.yearOfStudy):null}
      const user = await register(payload)
      toast.success(`Welcome to CampusSync, ${user.name.split(' ')[0]}! 🎉`)
      navigate('/student')
    } catch(err){
      toast.error(handleApiError(err))
    } finally { setLoading(false) }
  }

  return (
    <div className="auth-page">
      <div className="auth-card" style={{maxWidth:520}}>
        <div className="auth-logo"><span className="logo-icon">◈</span><span className="logo-text">CampusSync</span></div>
        <h1 className="auth-title">Create account</h1>
        <p className="auth-subtitle">Join CampusSync and start discovering events at RBU</p>
        <form className="auth-form" onSubmit={handleSubmit}>
          <div className="auth-grid">
            <div className="form-group">
              <label className="form-label">Full Name *</label>
              <input className="form-input" placeholder="Arjun Sharma" required value={form.name} onChange={e=>set('name',e.target.value)}/>
            </div>
            <div className="form-group">
              <label className="form-label">Phone Number</label>
              <input className="form-input" placeholder="+91 98765 43210" value={form.phoneNumber} onChange={e=>set('phoneNumber',e.target.value)}/>
            </div>
          </div>
          <div className="form-group">
            <label className="form-label">Email Address *</label>
            <input className="form-input" type="email" placeholder="arjun@student.rbu.ac.in" required value={form.email} onChange={e=>set('email',e.target.value)}/>
          </div>
          <div className="form-group">
            <label className="form-label">Password *</label>
            <input className="form-input" type="password" placeholder="Minimum 6 characters" required value={form.password} onChange={e=>set('password',e.target.value)}/>
          </div>
          <div className="auth-grid">
            <div className="form-group">
              <label className="form-label">Department</label>
              <select className="form-input" value={form.departmentId} onChange={e=>set('departmentId',e.target.value)}>
                <option value="">Select department</option>
                {departments.map(d=><option key={d.id} value={d.id}>{d.code} — {d.name}</option>)}
              </select>
            </div>
            <div className="form-group">
              <label className="form-label">Year of Study</label>
              <select className="form-input" value={form.yearOfStudy} onChange={e=>set('yearOfStudy',e.target.value)}>
                <option value="">Select year</option>
                {[1,2,3,4].map(y=><option key={y} value={y}>Year {y}</option>)}
              </select>
            </div>
          </div>
          <div className="auth-grid">
            <div className="form-group">
              <label className="form-label">Roll Number</label>
              <input className="form-input" placeholder="CS2021001" value={form.rollNumber} onChange={e=>set('rollNumber',e.target.value)}/>
            </div>
            <div className="form-group">
              <label className="form-label">Branch / Programme</label>
              <input className="form-input" placeholder="B.Tech CSE" value={form.branch} onChange={e=>set('branch',e.target.value)}/>
            </div>
          </div>
          <button className="btn btn-primary btn-lg auth-submit" type="submit" disabled={loading}>
            {loading?<><div className="spinner-sm spinner"/>Creating account...</>:'Create Account →'}
          </button>
        </form>
        <p className="auth-divider" style={{marginTop:20}}>
          Already have an account? <Link to="/login">Sign in</Link>
        </p>
      </div>
    </div>
  )
}
