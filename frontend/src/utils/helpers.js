import { format, formatDistanceToNow, isPast, isFuture } from 'date-fns'
export const formatDate = d => d ? format(new Date(d),'dd MMM yyyy') : '—'
export const formatDateTime = d => d ? format(new Date(d),'dd MMM yyyy, h:mm a') : '—'
export const formatDateShort = d => d ? format(new Date(d),'MMM dd') : '—'
export const formatTime = d => d ? format(new Date(d),'h:mm a') : '—'
export const timeAgo = d => d ? formatDistanceToNow(new Date(d),{addSuffix:true}) : '—'
export const isEventPast = e => e && isPast(new Date(e))
export const isEventUpcoming = s => s && isFuture(new Date(s))
export const isRegistrationOpen = d => !d || isFuture(new Date(d))
export const getInitials = n => n ? n.split(' ').slice(0,2).map(w=>w[0]).join('').toUpperCase() : '?'
export const getCategoryClass = n => {
  const m={technical:'cat-technical',cultural:'cat-cultural',sports:'cat-sports',academic:'cat-academic',career:'cat-career',social:'cat-social',workshop:'cat-workshop'}
  return n ? (m[n.toLowerCase()]||'badge-primary') : ''
}
export const getStatusBadge = s => {
  const m={PUBLISHED:'badge-success',ONGOING:'badge-info',COMPLETED:'badge-primary',CANCELLED:'badge-danger',DRAFT:'badge-warning',CONFIRMED:'badge-success',WAITLISTED:'badge-warning',CHECKED_IN:'badge-success',CHECKED_OUT:'badge-info',ABSENT:'badge-danger'}
  return m[s]||'badge-primary'
}
export const getStatusLabel = s => {
  const m={PUBLISHED:'Open',ONGOING:'Live',COMPLETED:'Past',CANCELLED:'Cancelled',DRAFT:'Draft',CONFIRMED:'Confirmed',WAITLISTED:'Waitlisted',CHECKED_IN:'Checked In',CHECKED_OUT:'Attended',ABSENT:'Absent',PUBLIC:'Public',DEPARTMENT_SPECIFIC:'Dept Only',INVITE_ONLY:'Invite Only'}
  return m[s]||s
}
export const getAvailabilityPercent = (r,m) => m ? Math.min(100,Math.round((r/m)*100)) : 0
export const getAvailabilityColor = p => p>=90?'rose':p>=70?'amber':'green'
export const formatCurrency = a => a ? new Intl.NumberFormat('en-IN',{style:'currency',currency:'INR',maximumFractionDigits:0}).format(a) : '—'
export const handleApiError = e => e?.response?.data?.error||e?.response?.data?.message||'Something went wrong. Please try again.'
export const getRoleBadge = r => ({SUPER_ADMIN:'badge-danger',FACULTY:'badge-warning',DEPARTMENT_ADMIN:'badge-info',STUDENT:'badge-primary'}[r]||'badge-primary')
export const getRoleLabel = r => ({SUPER_ADMIN:'Super Admin',FACULTY:'Faculty',DEPARTMENT_ADMIN:'Dept Admin',STUDENT:'Student'}[r]||r)
