import { Link } from 'react-router-dom'
import './Footer.css'

export default function Footer() {
  return (
    <footer className="footer">
      <div className="container">
        <div className="footer-grid">
          <div className="footer-brand">
            <div className="footer-logo">
              <span className="logo-icon">◈</span>
              <span className="logo-text">CampusSync</span>
            </div>
            <p className="footer-tagline">Smart event management for modern colleges. Discover, register, and attend with ease.</p>
            <div className="footer-badges">
              <span className="badge badge-primary">RBU Campus</span>
              <span className="badge badge-success">Nagpur</span>
            </div>
          </div>
          <div className="footer-col">
            <div className="footer-col-title">Platform</div>
            <Link to="/events" className="footer-link">Browse Events</Link>
            <Link to="/departments" className="footer-link">Departments</Link>
            <Link to="/register" className="footer-link">Join CampusSync</Link>
          </div>
          <div className="footer-col">
            <div className="footer-col-title">Account</div>
            <Link to="/login" className="footer-link">Login</Link>
            <Link to="/student" className="footer-link">Student Dashboard</Link>
            <Link to="/admin" className="footer-link">Admin Panel</Link>
          </div>
          <div className="footer-col">
            <div className="footer-col-title">Contact</div>
            <span className="footer-link">events@campussync.in</span>
            <span className="footer-link">+91 712 660 1234</span>
            <span className="footer-link">Ramdeobaba University, Nagpur</span>
          </div>
        </div>
        <div className="footer-bottom">
          <span>© 2025 CampusSync. Built for RBU students.</span>
          <span>Made with ♥ in Nagpur</span>
        </div>
      </div>
    </footer>
  )
}
