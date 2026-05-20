import { useEffect, useState } from 'react'
import { useParams, Link } from 'react-router-dom'
import { ArrowLeft, Upload, FileText, MessageSquare, HelpCircle } from 'lucide-react'
import { API_BASE } from '../lib/utils'
import { toast } from 'sonner'

interface KnowledgeBase {
  id: number; name: string; description: string; createdAt: string; updatedAt: string
}

export default function KnowledgeBaseDetailPage() {
  const { id } = useParams<{ id: string }>()
  const [kb, setKb] = useState<KnowledgeBase | null>(null)
  const [uploading, setUploading] = useState(false)

  useEffect(() => {
    fetch(`${API_BASE}/knowledge-bases/${id}`)
      .then(r => r.json())
      .then(setKb)
      .catch(() => toast.error('加载失败'))
  }, [id])

  const handleUpload = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0]
    if (!file) return
    const formData = new FormData()
    formData.append('file', file)

    setUploading(true)
    try {
      const res = await fetch(`${API_BASE}/knowledge-bases/${id}/documents`, {
        method: 'POST',
        body: formData,
      })
      if (res.ok) {
        toast.success(`上传成功：${file.name}`)
      } else {
        toast.error('上传失败')
      }
    } catch {
      toast.error('上传失败')
    } finally {
      setUploading(false)
    }
  }

  if (!kb) return <div className="text-center py-12 text-text-muted">加载中...</div>

  return (
    <div className="max-w-4xl mx-auto">
      <Link to="/knowledge-bases" className="flex items-center gap-2 text-text-muted hover:text-text mb-6">
        <ArrowLeft className="w-4 h-4" /> 返回
      </Link>

      <div className="card p-6 mb-8">
        <h1 className="text-2xl font-bold mb-2">{kb.name}</h1>
        {kb.description && <p className="text-text-muted">{kb.description}</p>}
      </div>

      {/* Upload area */}
      <div className="card p-8 mb-8 text-center border-dashed">
        <Upload className="w-10 h-10 text-text-muted mx-auto mb-4" />
        <h3 className="font-semibold mb-2">上传学习资料</h3>
        <p className="text-sm text-text-muted mb-4">支持 PDF、DOCX、DOC、MD 格式文件</p>
        <label className={`inline-flex items-center gap-2 px-6 py-3 rounded-xl bg-primary text-white cursor-pointer hover:bg-primary-light transition-colors ${uploading ? 'opacity-50' : ''}`}>
          <FileText className="w-4 h-4" />
          {uploading ? '上传中...' : '选择文件'}
          <input type="file" accept=".pdf,.doc,.docx,.md" onChange={handleUpload} className="hidden" disabled={uploading} />
        </label>
      </div>

      {/* Action buttons */}
      <div className="grid md:grid-cols-2 gap-4">
        <Link
          to={`/knowledge-bases/${id}/chat`}
          className="card p-6 flex items-center gap-4 hover:ring-2 hover:ring-primary transition-all"
        >
          <div className="w-12 h-12 rounded-xl bg-primary/10 flex items-center justify-center">
            <MessageSquare className="w-6 h-6 text-primary" />
          </div>
          <div>
            <h3 className="font-semibold">AI 对话复习</h3>
            <p className="text-sm text-text-muted">针对资料内容提问，AI 给出精准解答</p>
          </div>
        </Link>

        <Link
          to={`/knowledge-bases/${id}/quiz`}
          className="card p-6 flex items-center gap-4 hover:ring-2 hover:ring-accent transition-all"
        >
          <div className="w-12 h-12 rounded-xl bg-accent/10 flex items-center justify-center">
            <HelpCircle className="w-6 h-6 text-accent" />
          </div>
          <div>
            <h3 className="font-semibold">练习题</h3>
            <p className="text-sm text-text-muted">AI 自动出题，检测掌握程度</p>
          </div>
        </Link>
      </div>
    </div>
  )
}
