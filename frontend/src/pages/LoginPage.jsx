import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import toast from 'react-hot-toast'
import { useAuth } from '../context/AuthContext'
import { handleApiError } from '../utils/helpers'
import './auth.css'

const DEMO = [
  {label:'Super Admin',email:'admin@campussync.in',pass:'Admin@123'},
  {label:'Faculty',email:'ananya@campussync.in',pass:'Faculty@123'},
  {label:'Dept Admin',email:'cse.admin@campussync.in',pass:'Dept@123'},
  {label:'Student',email:'arjun@student.campussync.in',pass:'Student@123'},
]

export default function LoginPage() {
  const { login } = useAuth()
  const navigate = useNavigate()
  const [form, setForm] = useState({email:'',password:''})
  const [loading, setLoading] = useState(false)

  const handleSubmit = async e => {
    e.preventDefault()
    setLoading(true)
    try {
      const user = await login(form.email, form.password)
      toast.success(`Welcome back, ${user.name.split(' ')[0]}! 👋`)
      navigate(['SUPER_ADMIN','FACULTY','DEPARTMENT_ADMIN'].includes(user.role)?'/admin':'/student')
    } catch(err) {
      toast.error(handleApiError(err))
    } finally { setLoading(false) }
  }

  return (
    <div className="auth-page">
      <div className="auth-card">
        <div className="auth-logo"><span className="logo-icon">◈</span><span className="logo-text">CampusSync</span></div>
        <h1 className="auth-title">Welcome back</h1>
        <p className="auth-subtitle">Sign in to your CampusSync account</p>

        <div className="demo-creds">
          <div className="demo-creds-title">⚡ Quick Demo Login</div>
          <div className="demo-cred-row">
            {DEMO.map(d=>(
              <button key={d.email} className="demo-btn" onClick={()=>setForm({email:d.email,password:d.pass})}>
                {d.label}
              </button>
            ))}
          </div>
        </div>

        <form className="auth-form" onSubmit={handleSubmit}>
          <div className="form-group">
            <label className="form-label">Email Address</label>
            <input className="form-input" type="email" placeholder="you@example.com" required
              value={form.email} onChange={e=>setForm(f=>({...f,email:e.target.value}))}/>
          </div>
          <div className="form-group">
            <label className="form-label">Password</label>
            <input className="form-input" type="password" placeholder="Your password" required
              value={form.password} onChange={e=>setForm(f=>({...f,password:e.target.value}))}/>
          </div>
          <button className="btn btn-primary btn-lg auth-submit" type="submit" disabled={loading}>
            {loading?<><div className="spinner-sm spinner"/>Signing in...</>:'Sign In →'}
          </button>
        </form>
        <p className="auth-divider" style={{marginTop:20}}>
          Don't have an account? <Link to="/register">Create one free</Link>
        </p>
      </div>
    </div>
  )
}
