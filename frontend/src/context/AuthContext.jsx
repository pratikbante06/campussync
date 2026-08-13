import { createContext, useContext, useState, useEffect, useCallback } from 'react'
import { authApi, usersApi } from '../services/api'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    const stored = localStorage.getItem('campussync_user')
    const token = localStorage.getItem('campussync_token')
    if (stored && token) {
      try { setUser(JSON.parse(stored)) } catch { logout() }
    }
    setLoading(false)
  }, [])

  const login = useCallback(async (email, password) => {
    const res = await authApi.login({ email, password })
    const { token, ...userData } = res.data.data
    localStorage.setItem('campussync_token', token)
    localStorage.setItem('campussync_user', JSON.stringify(userData))
    setUser(userData)
    return userData
  }, [])

  const register = useCallback(async (formData) => {
    const res = await authApi.register(formData)
    const { token, ...userData } = res.data.data
    localStorage.setItem('campussync_token', token)
    localStorage.setItem('campussync_user', JSON.stringify(userData))
    setUser(userData)
    return userData
  }, [])

  const logout = useCallback(() => {
    localStorage.removeItem('campussync_token')
    localStorage.removeItem('campussync_user')
    setUser(null)
  }, [])

  const isAdmin = user?.role === 'SUPER_ADMIN' || user?.role === 'FACULTY' || user?.role === 'DEPARTMENT_ADMIN'
  const isSuperAdmin = user?.role === 'SUPER_ADMIN'
  const isStudent = user?.role === 'STUDENT'

  return (
    <AuthContext.Provider value={{ user, loading, login, register, logout, isAdmin, isSuperAdmin, isStudent }}>
      {children}
    </AuthContext.Provider>
  )
}

export const useAuth = () => {
  const ctx = useContext(AuthContext)
  if (!ctx) throw new Error('useAuth must be used inside AuthProvider')
  return ctx
}
