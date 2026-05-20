import { Link } from 'react-router-dom'
import { BookOpen, FileUp, MessageSquare, HelpCircle, TrendingUp } from 'lucide-react'

export default function HomePage() {
  return (
    <div className="max-w-5xl mx-auto">
      {/* Hero */}
      <div className="gradient-hero rounded-2xl p-8 lg:p-16 text-white text-center mb-12">
        <h1 className="text-4xl lg:text-5xl font-bold mb-4">
          AI 辅助复习，轻松掌握任何科目
        </h1>
        <p className="text-lg text-white/80 max-w-2xl mx-auto mb-8">
          上传学习资料，与 AI 对话理解知识点，自动生成练习题，追踪薄弱环节 —— 一站式智能复习平台。
        </p>
        <div className="flex flex-wrap gap-4 justify-center">
          <Link
            to="/knowledge-bases"
            className="inline-flex items-center gap-2 px-6 py-3 rounded-xl bg-accent text-primary-dark font-semibold hover:bg-accent-light transition-colors"
          >
            <BookOpen className="w-5 h-5" />
            立即开始
          </Link>
          <Link
            to="/knowledge-bases"
            className="inline-flex items-center gap-2 px-6 py-3 rounded-xl bg-white/10 hover:bg-white/20 transition-colors"
          >
            浏览知识库
          </Link>
        </div>
      </div>

      {/* Features */}
      <div className="grid md:grid-cols-2 lg:grid-cols-4 gap-6 mb-12">
        {[
          { icon: FileUp, title: '资料上传', desc: '支持 PDF、DOCX、MD 格式，AI 自动解析并建立索引。' },
          { icon: MessageSquare, title: 'AI 对话复习', desc: '针对学习资料提问，AI 结合原文给出精准回答。' },
          { icon: HelpCircle, title: '智能出题', desc: 'AI 根据知识库内容自动生成练习题，多种题型可选。' },
          { icon: TrendingUp, title: '错题追踪', desc: '自动收录错题，间隔重复复习，确保真正掌握。' },
        ].map((f, i) => (
          <div key={i} className="card p-6 text-center">
            <div className="w-12 h-12 rounded-xl bg-primary/10 flex items-center justify-center mx-auto mb-4">
              <f.icon className="w-6 h-6 text-primary" />
            </div>
            <h3 className="font-semibold mb-2">{f.title}</h3>
            <p className="text-sm text-text-muted">{f.desc}</p>
          </div>
        ))}
      </div>

      {/* How it works */}
      <div className="text-center mb-12">
        <h2 className="text-3xl font-bold mb-4">三步上手</h2>
        <div className="grid md:grid-cols-3 gap-8 mt-8">
          {[
            { step: '1', title: '创建知识库', desc: '命名你的学科，上传教材资料。' },
            { step: '2', title: '对话 + 练习', desc: '向 AI 提问或生成练习题检测掌握程度。' },
            { step: '3', title: '复习错题', desc: '错题自动收录，利用间隔重复巩固薄弱点。' },
          ].map((s, i) => (
            <div key={i} className="card p-6">
              <div className="w-10 h-10 rounded-full bg-accent text-primary-dark flex items-center justify-center font-bold text-lg mx-auto mb-4">
                {s.step}
              </div>
              <h3 className="font-semibold mb-2">{s.title}</h3>
              <p className="text-sm text-text-muted">{s.desc}</p>
            </div>
          ))}
        </div>
      </div>
    </div>
  )
}
