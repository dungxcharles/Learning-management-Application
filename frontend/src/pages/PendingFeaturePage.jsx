import { Link } from 'react-router-dom'
import PagePanel from '../components/PagePanel.jsx'
import PageHeader from '../components/PageHeader.jsx'
import { useDocumentTitle } from '../hooks/useDocumentTitle.js'

/** Route shell while the corresponding global view is being connected. */
export default function PendingFeaturePage({ title }) {
  useDocumentTitle(title)
  return (
    <PagePanel>
      <PageHeader title={title} />
      <div className="content-card">
        <p role="status">This page is not available yet.</p>
        <p>You can still open your class materials, quizzes and assignments from Classes.</p>
        <Link to="/classes" className="btn btn-secondary">Go to Classes</Link>
      </div>
    </PagePanel>
  )
}
