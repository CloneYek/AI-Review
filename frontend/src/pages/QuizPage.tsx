import { useState } from 'react'
import { useParams, Link } from 'react-router-dom'
import { ArrowLeft, Sparkles, CheckCircle, XCircle } from 'lucide-react'
import { API_BASE } from '../lib/utils'
import { toast } from 'sonner'

interface Question {
  id: number
  type: string
  difficulty: string
  content: string
  options: string | null
  answer: string
  explanation: string | null
}

const typeLabels: Record<string, string> = {
  SINGLE_CHOICE: '单选题',
  MULTI_CHOICE: '多选题',
  SHORT_ANSWER: '简答题',
}

const diffLabels: Record<string, string> = {
  EASY: '简单',
  MEDIUM: '中等',
  HARD: '困难',
}

export default function QuizPage() {
  const { id } = useParams<{ id: string }>()
  const [questions, setQuestions] = useState<Question[]>([])
  const [generating, setGenerating] = useState(false)
  const [answers, setAnswers] = useState<Record<number, string>>({})
  const [results, setResults] = useState<Record<number, { correct: boolean; explanation: string } | null>>({})
  const [count, setCount] = useState(5)
  const [difficulty, setDifficulty] = useState('MEDIUM')

  const generate = async () => {
    setGenerating(true)
    setQuestions([])
    setAnswers({})
    setResults({})
    try {
      const res = await fetch(`${API_BASE}/knowledge-bases/${id}/questions/generate`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          count,
          types: ['SINGLE_CHOICE', 'MULTI_CHOICE', 'SHORT_ANSWER'],
          difficulty,
        }),
      })
      if (!res.ok) throw new Error()
      const data = await res.json()
      setQuestions(data)
      if (data.length === 0) toast.error('未能生成题目，请先上传更多学习资料')
      else toast.success(`已生成 ${data.length} 道题目`)
    } catch {
      toast.error('生成题目失败')
    } finally {
      setGenerating(false)
    }
  }

  const check = async (qid: number, answer: string) => {
    setAnswers(prev => ({ ...prev, [qid]: answer }))
    try {
      const res = await fetch(`${API_BASE}/knowledge-bases/${id}/questions/${qid}/check`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ answer }),
      })
      const data = await res.json()
      setResults(prev => ({ ...prev, [qid]: data }))
    } catch {
      toast.error('检查答案失败')
    }
  }

  const renderOptions = (q: Question) => {
    if (!q.options) return null
    try {
      const opts: string[] = JSON.parse(q.options)
      return (
        <div className="space-y-2 mt-3">
          {opts.map((opt, i) => {
            const letter = String.fromCharCode(65 + i)
            const selected = answers[q.id] === letter
            const result = results[q.id]
            const isCorrect = result?.correct && selected
            const isWrong = result && !result.correct && selected
            return (
              <button
                key={i}
                onClick={() => !results[q.id] && check(q.id, letter)}
                disabled={!!results[q.id]}
                className={`w-full text-left px-4 py-3 rounded-xl border transition-colors ${
                  isCorrect ? 'border-success bg-success/10' :
                  isWrong ? 'border-error bg-error/10' :
                  selected ? 'border-primary bg-primary/5' :
                  'border-border hover:border-primary/50'
                }`}
              >
                <span className="font-semibold mr-2">{letter}.</span>
                {opt.replace(/^[A-D][.、]\s*/, '')}
              </button>
            )
          })}
        </div>
      )
    } catch {
      return null
    }
  }

  return (
    <div className="max-w-3xl mx-auto">
      <div className="flex items-center gap-4 mb-6">
        <Link to={`/knowledge-bases/${id}`} className="text-text-muted hover:text-text">
          <ArrowLeft className="w-5 h-5" />
        </Link>
        <h1 className="text-xl font-bold">练习题</h1>
      </div>

      {/* Controls */}
      <div className="card p-6 mb-8">
        <div className="flex flex-wrap gap-4 items-end">
          <div>
            <label className="text-sm text-text-muted block mb-1">题目数量</label>
            <select value={count} onChange={e => setCount(Number(e.target.value))}
              className="px-3 py-2 border border-border rounded-xl focus:outline-none focus:ring-2 focus:ring-primary">
              {[3, 5, 10, 15].map(n => <option key={n} value={n}>{n} 道</option>)}
            </select>
          </div>
          <div>
            <label className="text-sm text-text-muted block mb-1">难度</label>
            <select value={difficulty} onChange={e => setDifficulty(e.target.value)}
              className="px-3 py-2 border border-border rounded-xl focus:outline-none focus:ring-2 focus:ring-primary">
              <option value="EASY">简单</option>
              <option value="MEDIUM">中等</option>
              <option value="HARD">困难</option>
            </select>
          </div>
          <button
            onClick={generate}
            disabled={generating}
            className="flex items-center gap-2 px-6 py-2 rounded-xl bg-accent text-primary-dark font-semibold hover:bg-accent-light disabled:opacity-50 transition-colors"
          >
            <Sparkles className="w-4 h-4" />
            {generating ? '生成中...' : '生成题目'}
          </button>
        </div>
      </div>

      {/* Generating */}
      {generating && (
        <div className="text-center py-12">
          <Sparkles className="w-10 h-10 text-text-muted mx-auto mb-4 animate-pulse" />
          <p className="text-text-muted">AI 正在生成题目...</p>
        </div>
      )}

      {/* Questions */}
      <div className="space-y-4">
        {questions.map((q, i) => (
          <div key={q.id} className="card p-6">
            <div className="flex items-start gap-3">
              <span className="text-sm font-semibold text-text-muted whitespace-nowrap mt-0.5">
                第{i + 1}题
              </span>
              <div className="flex-1">
                <div className="flex gap-2 mb-2">
                  <span className="text-xs px-2 py-0.5 rounded-full bg-primary/10 text-primary">
                    {typeLabels[q.type] || q.type}
                  </span>
                  <span className={`text-xs px-2 py-0.5 rounded-full ${
                    q.difficulty === 'EASY' ? 'bg-success/10 text-success' :
                    q.difficulty === 'HARD' ? 'bg-error/10 text-error' :
                    'bg-accent/10 text-accent'
                  }`}>
                    {diffLabels[q.difficulty] || q.difficulty}
                  </span>
                </div>
                <p className="font-medium mb-2">{q.content}</p>

                {q.type === 'SHORT_ANSWER' ? (
                  <div>
                    <input
                      className="w-full px-4 py-2 border border-border rounded-xl focus:outline-none focus:ring-2 focus:ring-primary"
                      placeholder="输入你的答案..."
                      value={answers[q.id] || ''}
                      onChange={e => setAnswers(prev => ({ ...prev, [q.id]: e.target.value }))}
                      disabled={!!results[q.id]}
                      onKeyDown={e => {
                        if (e.key === 'Enter' && !results[q.id] && answers[q.id]) {
                          check(q.id, answers[q.id])
                        }
                      }}
                    />
                    {!results[q.id] && answers[q.id] && (
                      <button
                        onClick={() => check(q.id, answers[q.id])}
                        className="mt-2 px-4 py-1.5 text-sm rounded-lg bg-primary text-white hover:bg-primary-light"
                      >
                        提交
                      </button>
                    )}
                  </div>
                ) : (
                  renderOptions(q)
                )}

                {/* Result */}
                {results[q.id] && (
                  <div className={`mt-4 p-4 rounded-xl ${results[q.id]!.correct ? 'bg-success/5 border border-success/20' : 'bg-error/5 border border-error/20'}`}>
                    <div className="flex items-center gap-2 mb-2">
                      {results[q.id]!.correct ? (
                        <CheckCircle className="w-5 h-5 text-success" />
                      ) : (
                        <XCircle className="w-5 h-5 text-error" />
                      )}
                      <span className={`font-semibold ${results[q.id]!.correct ? 'text-success' : 'text-error'}`}>
                        {results[q.id]!.correct ? '回答正确！' : '回答错误'}
                      </span>
                    </div>
                    {!results[q.id]!.correct && (
                      <p className="text-sm text-text-muted mb-1">
                        正确答案：<span className="font-semibold text-text">{q.answer}</span>
                      </p>
                    )}
                    {results[q.id]!.explanation && (
                      <p className="text-sm text-text-muted mt-2">{results[q.id]!.explanation}</p>
                    )}
                  </div>
                )}
              </div>
            </div>
          </div>
        ))}
      </div>

      {/* Empty state */}
      {!generating && questions.length === 0 && (
        <div className="text-center py-16">
          <Sparkles className="w-16 h-16 text-text-muted mx-auto mb-4" />
          <h2 className="text-xl font-semibold mb-2">准备开始练习？</h2>
          <p className="text-text-muted mb-4">AI 将根据你的学习资料自动生成练习题</p>
        </div>
      )}
    </div>
  )
}
