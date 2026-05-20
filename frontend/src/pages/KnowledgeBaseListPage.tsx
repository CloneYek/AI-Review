import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { Plus, BookOpen, Trash2 } from 'lucide-react'
import { API_BASE } from '../lib/utils'
import { toast } from 'sonner'

interface KnowledgeBase {
  id: number
  name: string
  description: string
  createdAt: string
  updatedAt: string
}

export default function KnowledgeBaseListPage() {
  const [kbs, setKbs] = useState<KnowledgeBase[]>([])
  const [loading, setLoading] = useState(true)
  const [showCreate, setShowCreate] = useState(false)
  const [name, setName] = useState('')
  const [description, setDescription] = useState('')

  const fetchKbs = async () => {
    try {
      const res = await fetch(`${API_BASE}/knowledge-bases`)
      setKbs(await res.json())
    } catch {
      toast.error('加载知识库失败')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { fetchKbs() }, [])

  const handleCreate = async () => {
    if (!name.trim()) return
    try {
      const res = await fetch(`${API_BASE}/knowledge-bases`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ name, description }),
      })
      if (res.ok) {
        toast.success('知识库创建成功')
        setShowCreate(false)
        setName('')
        setDescription('')
        fetchKbs()
      }
    } catch {
      toast.error('创建失败')
    }
  }

  const handleDelete = async (id: number) => {
    if (!confirm('确定删除该知识库及其所有数据？')) return
    await fetch(`${API_BASE}/knowledge-bases/${id}`, { method: 'DELETE' })
    toast.success('已删除')
    fetchKbs()
  }

  return (
    <div className="max-w-4xl mx-auto">
      <div className="flex items-center justify-between mb-8">
        <h1 className="text-2xl font-bold">知识库</h1>
        <button
          onClick={() => setShowCreate(true)}
          className="flex items-center gap-2 px-4 py-2 rounded-xl bg-primary text-white hover:bg-primary-light transition-colors"
        >
          <Plus className="w-4 h-4" /> 新建
        </button>
      </div>

      {/* Create modal */}
      {showCreate && (
        <div className="fixed inset-0 bg-black/50 flex items-center justify-center z-50" onClick={() => setShowCreate(false)}>
          <div className="bg-white rounded-2xl p-6 w-full max-w-md mx-4" onClick={e => e.stopPropagation()}>
            <h2 className="text-lg font-semibold mb-4">创建知识库</h2>
            <input
              className="w-full px-4 py-2 border border-border rounded-xl mb-3 focus:outline-none focus:ring-2 focus:ring-primary"
              placeholder="名称（如：高中生物必修一）"
              value={name}
              onChange={e => setName(e.target.value)}
              autoFocus
            />
            <textarea
              className="w-full px-4 py-2 border border-border rounded-xl mb-4 focus:outline-none focus:ring-2 focus:ring-primary"
              placeholder="描述（选填）"
              rows={3}
              value={description}
              onChange={e => setDescription(e.target.value)}
            />
            <div className="flex gap-3 justify-end">
              <button onClick={() => setShowCreate(false)} className="px-4 py-2 text-text-muted hover:text-text">取消</button>
              <button onClick={handleCreate} className="px-4 py-2 rounded-xl bg-accent text-primary-dark font-semibold hover:bg-accent-light">
                创建
              </button>
            </div>
          </div>
        </div>
      )}

      {/* List */}
      {loading ? (
        <div className="text-center text-text-muted py-12">加载中...</div>
      ) : kbs.length === 0 ? (
        <div className="text-center py-16">
          <BookOpen className="w-16 h-16 text-text-muted mx-auto mb-4" />
          <h2 className="text-xl font-semibold mb-2">还没有知识库</h2>
          <p className="text-text-muted mb-4">创建你的第一个知识库开始复习吧</p>
          <button onClick={() => setShowCreate(true)} className="px-6 py-2 rounded-xl bg-accent text-primary-dark font-semibold">
            立即创建
          </button>
        </div>
      ) : (
        <div className="grid gap-4">
          {kbs.map(kb => (
            <div key={kb.id} className="card p-5 flex items-center justify-between">
              <div className="flex-1">
                <Link to={`/knowledge-bases/${kb.id}`} className="text-lg font-semibold hover:text-primary transition-colors">
                  {kb.name}
                </Link>
                {kb.description && <p className="text-sm text-text-muted mt-1">{kb.description}</p>}
                <p className="text-xs text-text-muted mt-2">
                  更新于 {new Date(kb.updatedAt).toLocaleDateString('zh-CN')}
                </p>
              </div>
              <div className="flex gap-2">
                <Link
                  to={`/knowledge-bases/${kb.id}/chat`}
                  className="px-3 py-2 text-sm rounded-lg bg-primary/5 hover:bg-primary/10 text-primary transition-colors"
                >
                  对话
                </Link>
                <Link
                  to={`/knowledge-bases/${kb.id}/quiz`}
                  className="px-3 py-2 text-sm rounded-lg bg-accent/10 hover:bg-accent/20 text-accent transition-colors"
                >
                  练习
                </Link>
                <button onClick={() => handleDelete(kb.id)} className="p-2 text-text-muted hover:text-error transition-colors">
                  <Trash2 className="w-4 h-4" />
                </button>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  )
}
