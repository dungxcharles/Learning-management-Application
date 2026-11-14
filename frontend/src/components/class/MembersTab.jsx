import { useState, useEffect } from 'react'
import { classService } from '../../services/classService.js'
import EmptyState from '../EmptyState.jsx'
import Loading from '../Loading.jsx'
import ConfirmModal from '../ConfirmModal.jsx'
import { STRINGS } from '../../constants/strings.js'
import { useToast } from '../../context/ToastContext.jsx'

/**
 * MembersTab — ui-spec §5, §6.2, FE-CLS-01.04
 * Teacher view of enrolled students with remove action.
 */
export default function MembersTab({ classId }) {
  const { showToast } = useToast()
  const [members, setMembers] = useState([])
  const [loading, setLoading] = useState(true)

  const [removeTarget, setRemoveTarget] = useState(null)
  const [removeLoading, setRemoveLoading] = useState(false)

  const loadMembers = async () => {
    try {
      setLoading(true)
      const data = await classService.getMembers(classId)
      setMembers(data)
    } catch (err) {
      showToast({ type: 'error', message: err.message || 'Failed to load members.' })
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    loadMembers()
  }, [classId])

  const handleRemoveConfirm = async () => {
    if (!removeTarget) return
    setRemoveLoading(true)
    try {
      await classService.removeMember(classId, removeTarget.username)
      showToast({ type: 'success', message: 'Student removed from class.' })
      setRemoveTarget(null)
      loadMembers()
    } catch (err) {
      showToast({ type: 'error', message: err.message || 'Cannot remove student.' })
      setRemoveTarget(null)
      loadMembers()
    } finally {
      setRemoveLoading(false)
    }
  }

  if (loading) {
    return (
      <div style={{ textAlign: 'center', padding: '60px 0' }}>
        <Loading label={STRINGS.common.loading} />
      </div>
    )
  }

  return (
    <div>
      <div style={{ marginBottom: 'var(--space-6)' }}>
        <h2 style={{ fontSize: '20px', fontWeight: 700, margin: '0 0 var(--space-1)', color: 'var(--color-text)' }}>
          {STRINGS.classes.tabs.members} ({members.length})
        </h2>
        <p style={{ fontSize: '14px', color: 'var(--color-text-muted)', margin: 0 }}>
          Roster of students enrolled in this class.
        </p>
      </div>

      {members.length === 0 ? (
        <EmptyState message={STRINGS.classes.emptyMembers} slot="empty-members" />
      ) : (
        <div className="content-card" style={{ padding: 0, overflow: 'hidden' }}>
          <table style={{ width: '100%', borderCollapse: 'collapse', textAlign: 'left', fontSize: '14px' }}>
            <thead>
              <tr style={{ backgroundColor: 'var(--color-surface)', borderBottom: '1px solid var(--color-border)' }}>
                <th style={{ padding: '12px 20px', fontWeight: 600 }}>{STRINGS.progress.table.student}</th>
                <th style={{ padding: '12px 20px', fontWeight: 600 }}>{STRINGS.progress.table.username}</th>
                <th style={{ padding: '12px 20px', fontWeight: 600 }}>{STRINGS.classes.joinedAt}</th>
                <th style={{ padding: '12px 20px', fontWeight: 600, textAlign: 'right' }}>{STRINGS.common.actions}</th>
              </tr>
            </thead>
            <tbody>
              {members.map((m) => (
                <tr key={m.username} style={{ borderBottom: '1px solid var(--color-border)' }}>
                  <td style={{ padding: '14px 20px', fontWeight: 600, color: 'var(--color-text)' }}>
                    {m.displayName}
                  </td>
                  <td style={{ padding: '14px 20px', color: 'var(--color-text-muted)', fontFamily: 'var(--font-mono)', fontSize: '13px' }}>
                    {m.username}
                  </td>
                  <td style={{ padding: '14px 20px', color: 'var(--color-text-muted)' }}>
                    {new Date(m.joinedAt).toLocaleDateString('en-US', { month: 'short', day: 'numeric', year: 'numeric' })}
                  </td>
                  <td style={{ padding: '14px 20px', textAlign: 'right' }}>
                    <button
                      type="button"
                      className="btn btn-secondary"
                      onClick={() => setRemoveTarget(m)}
                      style={{ fontSize: '12px', padding: '4px 10px', color: 'var(--color-danger)' }}
                    >
                      Remove
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {/* Remove Confirmation Modal */}
      <ConfirmModal
        open={Boolean(removeTarget)}
        title={STRINGS.classes.removeMemberConfirmTitle}
        message={STRINGS.classes.removeMemberConfirmMsg}
        confirmLabel="Remove Student"
        danger
        loading={removeLoading}
        onConfirm={handleRemoveConfirm}
        onCancel={() => setRemoveTarget(null)}
      />
    </div>
  )
}

