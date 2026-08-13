import { Link } from 'react-router-dom'
import { Calendar, MapPin, Users, Clock } from 'lucide-react'
import { formatDate, formatTime, getCategoryClass, getStatusBadge, getStatusLabel, getAvailabilityPercent, getAvailabilityColor, isEventPast } from '../../utils/helpers'
import './EventCard.css'

export default function EventCard({ event, compact = false }) {
  if (!event) return null
  const fillPct = getAvailabilityPercent(event.registeredCount, event.maxCapacity)
  const fillColor = getAvailabilityColor(fillPct)
  const past = isEventPast(event.endTime)

  return (
    <Link to={`/events/${event.id}`} className={`event-card card card-hover${compact ? ' compact' : ''}${past ? ' past-event' : ''}`}>
      <div className="event-card-img">
        {event.imageUrl
          ? <img src={event.imageUrl} alt={event.title} loading="lazy" />
          : <div className="event-card-img-placeholder"><Calendar size={32} /></div>
        }
        <div className="event-card-badges">
          {event.isFeatured && <span className="badge badge-warning">⭐ Featured</span>}
          <span className={`badge ${getStatusBadge(event.status)}`}>{getStatusLabel(event.status)}</span>
        </div>
        {event.categoryName && (
          <span className={`event-cat-pill ${getCategoryClass(event.categoryName)}`}>{event.categoryName}</span>
        )}
      </div>

      <div className="event-card-body">
        <h3 className="event-card-title">{event.title}</h3>
        {!compact && <p className="event-card-desc">{event.shortDescription || event.description}</p>}

        <div className="event-card-meta">
          <div className="meta-item"><Calendar size={13} /><span>{formatDate(event.startTime)}</span></div>
          <div className="meta-item"><Clock size={13} /><span>{formatTime(event.startTime)}</span></div>
          <div className="meta-item"><MapPin size={13} /><span className="meta-venue">{event.venue}</span></div>
        </div>

        {event.maxCapacity && (
          <div className="event-card-capacity">
            <div className="capacity-row">
              <div className="meta-item"><Users size={13} /><span>{event.registeredCount || 0} / {event.maxCapacity} registered</span></div>
              <span className={`capacity-pct ${fillColor}`}>{fillPct}%</span>
            </div>
            <div className="progress-bar" style={{marginTop:'6px'}}>
              <div className={`progress-fill ${fillColor}`} style={{width:`${fillPct}%`}} />
            </div>
          </div>
        )}

        <div className="event-card-footer">
          {event.departmentName && <span className="tag">{event.departmentName}</span>}
          {event.isRegistered && <span className="badge badge-success">✓ Registered</span>}
        </div>
      </div>
    </Link>
  )
}
