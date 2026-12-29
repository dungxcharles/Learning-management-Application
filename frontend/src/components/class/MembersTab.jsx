import { useState, useEffect, useRef } from 'react'
import { classService } from '../../services/classService.js'
import { CLASS_ERROR_ACTIONS, mapClassActionError } from '../../services/classVisibility.js'
import { createRequestGuard } from './quizResultAdapter.js'
import { formatDateTimeGmt7 } from '../../utils/dateTime.js'
import EmptyState from '../EmptyState.jsx'
import Loading from '../Loading.jsx'
import ConfirmModal from '../ConfirmModal.jsx'
import AssetImage from '../AssetImage.jsx'
import { STRINGS } from '../../constants/strings.js'
import { useToast } from '../../context/ToastContext.jsx'

function getMemberInitials(name) {
  if (!name) return 'ST'
  const parts = name.trim().split(/\s+/)
  if (parts.length >= 2) {
    return (parts[0][0] + parts[parts.length - 1][0]).toUpperCase()
  }
  return name.slice(0, 2).toUpperCase()
}

/**
 * MembersTab — ui-spec §6.7, FE-VIS-02.04
 * Teacher view of enrolled students using the standard table card design.
 */
export default function MembersTab({ classId }) {
  const { showToast } = useToast()
  const [members, setMembers] = useState([])
  const [loading, setLoading] = useState(true)
  const [loadError, setLoadError] = useState('')

  const [removeTarget, setRemoveTarget] = useState(null)
  const [removeLoading, setRemoveLoading] = useState(false)
  const listGuard = useRef(createRequestGuard())

  const loadMembers = async () => {
    const requestId = listGuard.current.next()
    try {
      setLoading(true)
      setLoadError('')
      const data = await classService.getMembers(classId)
      if (!listGuard.current.isCurrent(requestId)) return
      setMembers(data || [])
    } catch (err) {
      if (!listGuard.current.isCurrent(requestId)) return
      const message = mapClassActionError(err, CLASS_ERROR_ACTIONS.LOAD_MEMBERS)
      setMembers([])
      setLoadError(message)
      showToast({ type: 'error', message })
    } finally {
      if (listGuard.current.isCurrent(requestId)) setLoading(false)
    }
  }

  useEffect(() => {
    setMembers([])
    setLoadError('')
    setRemoveTarget(null)
    loadMembers()
    return () => listGuard.current.invalidate()
  }, [classId])

  const handleRemoveConfirm = async () => {
    if (!removeTarget) return
    setRemoveLoading(true)
    try {
      // CL-04.04 backend xóa theo studentId (Long), không phải username
      await classService.removeMember(classId, removeTarget.id)
      showToast({ type: 'success', message: 'Student removed from class.' })
      setRemoveTarget(null)
      loadMembers()
    } catch (err) {
      showToast({
        type: 'error',
        message: mapClassActionError(err, CLASS_ERROR_ACTIONS.REMOVE_MEMBER),
      })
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

      {loadError ? (
        <div className="class-error-banner" role="alert">
          <p className="class-error-banner-text class-error-banner-text--with-image">
            <AssetImage slot="ui-warning" alt="" width={16} height={16} />
            {loadError}
          </p>
          <button type="button" className="btn btn-secondary" onClick={loadMembers}>
            {STRINGS.classes.retryBtn}
          </button>
        </div>
      ) : members.length === 0 ? (
        <EmptyState message={STRINGS.classes.emptyMembers} slot="empty-members" />
      ) : (
        <div className="table-card">
          <table className="data-table">
            <thead>
              <tr>
                <th>{STRINGS.progress.table.student}</th>
                <th>{STRINGS.progress.table.username}</th>
                <th>{STRINGS.classes.joinedAt}</th>
                <th style={{ textAlign: 'right' }}>{STRINGS.common.actions}</th>
              </tr>
            </thead>
            <tbody>
              {members.map((m) => (
                <tr key={m.username}>
                  <td>
                    <div style={{ display: 'flex', alignItems: 'center', gap: 'var(--space-3)' }}>
                      <div
                        style={{
                          width: '32px',
                          height: '32px',
                          borderRadius: 'var(--radius-full)',
                          backgroundColor: 'var(--color-accent-tint)',
                          color: 'var(--color-accent)',
                          display: 'flex',
                          alignItems: 'center',
                          justifyContent: 'center',
                          fontSize: '12px',
                          fontWeight: 700,
                        }}
                      >
                        {getMemberInitials(m.displayName)}
                      </div>
                      <span style={{ fontWeight: 600, color: 'var(--color-text)' }}>
                        {m.displayName}
                      </span>
                    </div>
                  </td>
                  <td style={{ color: 'var(--color-text-muted)', fontFamily: 'var(--font-mono)', fontSize: '13px' }}>
                    {m.username}
                  </td>
                  <td style={{ color: 'var(--color-text-muted)' }}>
                    {formatDateTimeGmt7(m.joinedAt)} GMT+7
                  </td>
                  <td style={{ textAlign: 'right' }}>
                    <button
                      type="button"
                      className="btn btn-secondary"
                      style={{ padding: '6px 12px', fontSize: '13px', color: 'var(--color-danger)' }}
                      onClick={() => setRemoveTarget(m)}
                    >
                      <AssetImage slot="ui-trash" alt="" width={14} height={14} />
                      Remove
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {/* Remove Confirmation */}
      <ConfirmModal
        open={Boolean(removeTarget)}
        title="Remove Student"
        message={`Are you sure you want to remove ${removeTarget?.displayName} from this class?`}
        confirmLabel="Remove"
        cancelLabel={STRINGS.common.cancel}
        danger
        loading={removeLoading}
        onConfirm={handleRemoveConfirm}
        onCancel={() => setRemoveTarget(null)}
      />
    </div>
  )
}
