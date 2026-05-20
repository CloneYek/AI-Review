import { Link, useLocation } from 'react-router-dom'
import { BookOpen, BookX, Home } from 'lucide-react'

const navItems = [
  { to: '/', icon: Home, label: '首页' },
  { to: '/knowledge-bases', icon: BookOpen, label: '知识库' },
  { to: '/wrong-answers', icon: BookX, label: '错题本' },
]

export default function Navbar({ sidebarOpen, onClose }: { sidebarOpen: boolean; onClose: () => void }) {
  const location = useLocation()

  return (
    <>
      {sidebarOpen && (
        <div className="fixed inset-0 bg-black/50 z-40 lg:hidden" onClick={onClose} />
      )}

      <aside className={`fixed top-0 left-0 h-full w-64 bg-primary-dark text-white z-50 transform transition-transform duration-200 ease-in-out
        ${sidebarOpen ? 'translate-x-0' : '-translate-x-full'} lg:translate-x-0`}>

        <div className="p-6 border-b border-white/10">
          <Link to="/" className="flex items-center gap-3" onClick={onClose}>
            <div className="w-9 h-9 rounded-lg bg-accent flex items-center justify-center">
              <BookOpen className="w-5 h-5 text-primary-dark" />
            </div>
            <span className="text-xl font-bold">超级复习</span>
          </Link>
          <p className="text-white/50 text-sm mt-1">AI 智能学习助手</p>
        </div>

        <nav className="p-4 space-y-1">
          {navItems.map(item => {
            const isActive = location.pathname === item.to ||
              (item.to !== '/' && location.pathname.startsWith(item.to))
            return (
              <Link
                key={item.to}
                to={item.to}
                onClick={onClose}
                className={`flex items-center gap-3 px-4 py-3 rounded-lg text-sm font-medium transition-colors
                  ${isActive
                    ? 'bg-accent text-primary-dark'
                    : 'text-white/70 hover:bg-white/10 hover:text-white'
                  }`}
              >
                <item.icon className="w-5 h-5" />
                {item.label}
              </Link>
            )
          })}
        </nav>

        <div className="absolute bottom-0 left-0 right-0 p-6 border-t border-white/10">
          <p className="text-white/30 text-xs">超级复习 v1.0</p>
        </div>
      </aside>
    </>
  )
}
