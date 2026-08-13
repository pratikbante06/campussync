import { Link } from 'react-router-dom'

export default function NotFoundPage() {
  return (
    <div style={{minHeight:'80vh',display:'flex',flexDirection:'column',alignItems:'center',justifyContent:'center',textAlign:'center',padding:'40px 24px'}}>
      <div style={{fontSize:80,marginBottom:16,lineHeight:1}}>404</div>
      <h1 style={{fontSize:'clamp(24px,4vw,40px)',fontWeight:800,fontFamily:'var(--font-display)',marginBottom:12}}>Page Not Found</h1>
      <p style={{fontSize:16,color:'var(--text-secondary)',maxWidth:400,marginBottom:32}}>The page you're looking for doesn't exist or has been moved.</p>
      <div style={{display:'flex',gap:12,flexWrap:'wrap',justifyContent:'center'}}>
        <Link to="/" className="btn btn-primary btn-lg">Go Home</Link>
        <Link to="/events" className="btn btn-secondary btn-lg">Browse Events</Link>
      </div>
    </div>
  )
}
