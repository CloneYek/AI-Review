import { useEffect, useState } from 'react'
import { CheckCircle, BookX, AlertCircle, Check } from 'lucide-react'
import { API_BASE } from '../lib/utils'
import { toast } from 'sonner'

interface Question {
  id: number; type: string; difficulty: string; content: string
  options: string | null; answer: string; explanation: string | null
}

interface WrongAnswer {
  id: number
  questionId: number
  userAnswer: string
  isCorrect: boolean
  reviewCount: number
  nextReviewAt: string
  mastered: boolean
  question?: Question
  correct: boolean
}

const typeLabels: Record<string, string> = {
  SINGLE_CHOICE: '单选题',
  MULTI_CHOICE: '多选题',
  SHORT_ANSWER: '简答题',
}

export default function WrongAnswersPage() {
  const [wrongAnswers, setWrongAnswers] = useState<WrongAnswer[]>([])
  const [stats, setStats] = useState({ total: 0, mastered: 0, toReview: 0 })
  const [reviewAnswer, setReviewAnswer] = useState<Record<number, string>>({})
  const [reviewResults, setReviewResults] = useState<Record<number, boolean | null>>({})
  const [loading, setLoading] = useState(true)

  const fetchData = async () => {
    try {
      const [waRes, statsRes] = await Promise.all([
        fetch(`${API_BASE}/wrong-answers`),
        fetch(`${API_BASE}/wrong-answers/stats`),
      ])
      setWrongAnswers(await waRes.json())
      setStats(await statsRes.json())
    } catch {
      toast.error('加载失败')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { fetchData() }, [])

  const handleReview = async (waId: number, answer: string) => {
    try {
      const res = await fetch(`${API_BASE}/wrong-answers/${waId}/review`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ answer }),
      })
      const data = await res.json()
      setReviewResults(prev => ({ ...prev, [waId]: data.correct }))
      toast.success(data.correct ? '回答正确！继续保持。' : '还是错了，继续加油。')
      fetchData()
    } catch {
      toast.error('操作失败')
    }
  }

  const handleMastered = async (waId: number) => {
    await fetch(`${API_BASE}/wrong-answers/${waId}/mastered`, { method: 'PUT' })
    toast.success('已标记为掌握')
    fetchData()
  }

  if (loading) return <div className="text-center py-12 text-text-muted">加载中...</div>

  return (
    <div className="max-w-4xl mx-auto">
      <h1 className="text-2xl font-bold mb-6">错题本</h1>

      {/* Stats */}
      <div className="grid grid-cols-3 gap-4 mb-8">
        {[
          { icon: BookX, label: '总计', value: stats.total, color: 'text-primary' },
          { icon: AlertCircle, label: '待复习', value: stats.toReview, color: 'text-accent' },
          { icon: CheckCircle, label: '已掌握', value: stats.mastered, color: 'text-success' },
        ].map((s, i) => (
          <div key={i} className="card p-4 text-center">
            <s.icon className={`w-6 h-6 ${s.color} mx-auto mb-2`} />
            <div className="text-2xl font-bold">{s.value}</div>
            <div className="text-xs text-text-muted">{s.label}</div>
          </div>
        ))}
      </div>

      {/* List */}
      {wrongAnswers.length === 0 ? (
        <div className="text-center py-16">
          <CheckCircle className="w-16 h-16 text-success mx-auto mb-4" />
          <h2 className="text-xl font-semibold mb-2">全部搞定！</h2>
          <p className="text-text-muted">没有需要复习的错题</p>
        </div>
      ) : (
        <div className="space-y-4">
          {wrongAnswers.map(wa => (
            <div key={wa.id} className="card p-5">
              <div className="flex items-start justify-between mb-3">
                <div className="flex-1">
                  {wa.question && (
                    <>
                      <p className="font-medium">{wa.question.content}</p>
                      <div className="flex gap-2 mt-2">
                        <span className="text-xs px-2 py-0.5 rounded-full bg-primary/10 text-primary">
                          {typeLabels[wa.question.type] || wa.question.type}
                        </span>
                        <span className="text-xs text-text-muted">
                          已复习 {wa.reviewCount} 次
                        </span>
                        <span className={`text-xs font-medium ${wa.mastered ? 'text-success' : 'text-accent'}`}>
                          {wa.mastered ? '已掌握' : `下次复习：${new Date(wa.nextReviewAt).toLocaleDateString('zh-CN')}`}
                        </span>
                      </div>
                    </>
                  )}
                </div>
                {!wa.mastered && !reviewResults[wa.id] && (
                  <button
                    onClick={() => handleMastered(wa.id)}
                    className="flex items-center gap-1 px-3 py-1 text-sm rounded-lg bg-success/10 text-success hover:bg-success/20"
                  >
                    <Check className="w-3 h-3" /> 已掌握
                  </button>
                )}
              </div>

              {/* Review section */}
              {!wa.mastered && reviewResults[wa.id] === undefined && wa.question && (
                <div className="mt-3 pt-3 border-t border-border">
                  <p className="text-sm text-text-muted mb-2">
                    上次答案：<span className="line-through text-error">{wa.userAnswer}</span>
                  </p>
                  {wa.question.type === 'SHORT_ANSWER' ? (
                    <div className="flex gap-2">
                      <input
                        className="flex-1 px-3 py-2 text-sm border border-border rounded-lg focus:outline-none focus:ring-2 focus:ring-primary"
                        placeholder="输入你的答案..."
                        value={reviewAnswer[wa.id] || ''}
                        onChange={e => setReviewAnswer(prev => ({ ...prev, [wa.id]: e.target.value }))}
                        onKeyDown={e => {
                          if (e.key === 'Enter' && reviewAnswer[wa.id]) {
                            handleReview(wa.id, reviewAnswer[wa.id])
                          }
                        }}
                      />
                      <button
                        onClick={() => handleReview(wa.id, reviewAnswer[wa.id] || '')}
                        disabled={!reviewAnswer[wa.id]}
                        className="px-4 py-2 text-sm rounded-lg bg-primary text-white hover:bg-primary-light disabled:opacity-50"
                      >
                        提交
                      </button>
                    </div>
                  ) : (
                    <div className="space-y-2">
                      {(() => {
                        try {
                          const opts: string[] = JSON.parse(wa.question!.options || '[]')
                          return opts.map((opt, i) => {
                            const letter = String.fromCharCode(65 + i)
                            return (
                              <button
                                key={i}
                                onClick={() => handleReview(wa.id, letter)}
                                className="w-full text-left px-3 py-2 text-sm rounded-lg border border-border hover:border-primary/50 transition-colors"
                              >
                                <span className="font-semibold mr-2">{letter}.</span>
                                {opt.replace(/^[A-D][.、]\s*/, '')}
                              </button>
                            )
                          })
                        } catch { return null }
                      })()}
                    </div>
                  )}
                </div>
              )}

              {/* Review result */}
              {reviewResults[wa.id] !== undefined && (
                <div className={`mt-3 p-3 rounded-xl text-sm ${
                  reviewResults[wa.id] ? 'bg-success/5 border border-success/20' : 'bg-error/5 border border-error/20'
                }`}>
                  {reviewResults[wa.id] ? (
                    <span className="text-success font-semibold">回答正确！</span>
                  ) : (
                    <div>
                      <span className="text-error font-semibold block mb-1">还是错了</span>
                      <span className="text-text-muted">正确答案：{wa.question?.answer}</span>
                    </div>
                  )}
                </div>
              )}
            </div>
          ))}
        </div>
      )}
    </div>
  )
}
