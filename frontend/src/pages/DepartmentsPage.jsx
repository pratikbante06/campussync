import { useState, useEffect } from 'react'
import { Link } from 'react-router-dom'
import { Users, Calendar, ArrowRight } from 'lucide-react'
import { departmentsApi } from '../services/api'

export default function DepartmentsPage() {
  const [departments, setDepartments] = useState([])
  const [loading, setLoading] = useState(true)

  useEffect(()=>{
    departmentsApi.getAll().then(r=>setDepartments(r.data.data||[])).catch(()=>{}).finally(()=>setLoading(false))
  },[])

  if(loading) return <div className="loading-screen"><div className="spinner"/></div>

  return (
    <div className="container animate-fade" style={{padding:'40px 0 80px'}}>
      <div className="page-header">
        <h1 className="page-title">Departments</h1>
        <p className="page-subtitle">Academic departments at Ramdeobaba University, Nagpur</p>
      </div>
      <div className="grid-2">
        {departments.map(d=>(
          <div key={d.id} className="card card-hover" style={{padding:28}}>
            <div style={{display:'flex',alignItems:'flex-start',justifyContent:'space-between',gap:16,marginBottom:16}}>
              <div>
                <div style={{fontFamily:'var(--font-display)',fontSize:32,fontWeight:800,color:'var(--accent-light)',marginBottom:4}}>{d.code}</div>
                <div style={{fontSize:17,fontWeight:700,color:'var(--text-primary)',marginBottom:4}}>{d.name}</div>
                {d.headName&&<div style={{fontSize:13,color:'var(--text-muted)'}}>HOD: {d.headName}</div>}
              </div>
              <Link to={`/events?dept=${d.id}`} className="btn btn-secondary btn-sm">Events <ArrowRight size={13}/></Link>
            </div>
            {d.description&&<p style={{fontSize:13,color:'var(--text-secondary)',lineHeight:1.6,marginBottom:16}}>{d.description}</p>}
            <div style={{display:'flex',gap:24,paddingTop:16,borderTop:'1px solid var(--border)'}}>
              <div style={{display:'flex',alignItems:'center',gap:8,fontSize:13,color:'var(--text-muted)'}}>
                <Users size={14} style={{color:'var(--accent-light)'}}/><span><strong style={{color:'var(--text-primary)'}}>{d.studentCount||0}</strong> students</span>
              </div>
              <div style={{display:'flex',alignItems:'center',gap:8,fontSize:13,color:'var(--text-muted)'}}>
                <Calendar size={14} style={{color:'var(--emerald)'}}/><span><strong style={{color:'var(--text-primary)'}}>{d.eventCount||0}</strong> events</span>
              </div>
            </div>
          </div>
        ))}
      </div>
    </div>
  )
}
