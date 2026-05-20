import { Routes, Route } from 'react-router-dom'
import Layout from './components/Layout'
import HomePage from './pages/HomePage'
import KnowledgeBaseListPage from './pages/KnowledgeBaseListPage'
import KnowledgeBaseDetailPage from './pages/KnowledgeBaseDetailPage'
import ChatPage from './pages/ChatPage'
import QuizPage from './pages/QuizPage'
import WrongAnswersPage from './pages/WrongAnswersPage'

function App() {
  return (
    <Routes>
      <Route element={<Layout />}>
        <Route path="/" element={<HomePage />} />
        <Route path="/knowledge-bases" element={<KnowledgeBaseListPage />} />
        <Route path="/knowledge-bases/:id" element={<KnowledgeBaseDetailPage />} />
        <Route path="/knowledge-bases/:id/chat" element={<ChatPage />} />
        <Route path="/knowledge-bases/:id/quiz" element={<QuizPage />} />
        <Route path="/wrong-answers" element={<WrongAnswersPage />} />
      </Route>
    </Routes>
  )
}

export default App
