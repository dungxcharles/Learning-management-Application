const TAB_LABELS = {
  stream: 'Stream',
  documents: 'Documents',
  quizzes: 'Quizzes',
  assignments: 'Assignments',
  members: 'Members',
  progress: 'Progress',
}

export function getTabLabel(tabId) {
  if (!tabId || typeof tabId !== 'string') return TAB_LABELS.stream
  return TAB_LABELS[tabId.toLowerCase()] || TAB_LABELS.stream
}

/**
 * Builds an accessible breadcrumb trail for class detail pages and sub-views.
 * Pure helper — safe with empty/null/long names.
 */
export function buildClassBreadcrumbTrail({ classId, className, activeTab = 'stream', subLabel = '' } = {}) {
  const safeClassName = typeof className === 'string' && className.trim()
    ? className.trim()
    : 'Class'
  const safeSubLabel = typeof subLabel === 'string' ? subLabel.trim() : ''
  const normalizedTab = typeof activeTab === 'string' && TAB_LABELS[activeTab.toLowerCase()]
    ? activeTab.toLowerCase()
    : 'stream'
  const baseClassPath = classId !== undefined && classId !== null && String(classId).trim()
    ? `/classes/${String(classId).trim()}`
    : '/classes'

  const items = [
    { label: 'Classes', to: '/classes', title: 'Classes' },
  ]

  if (safeSubLabel) {
    items.push({
      label: safeClassName,
      to: `${baseClassPath}/stream`,
      title: safeClassName,
    })
    const tabLabel = getTabLabel(normalizedTab)
    items.push({
      label: tabLabel,
      to: `${baseClassPath}/${normalizedTab}`,
      title: tabLabel,
    })
    items.push({
      label: safeSubLabel,
      to: null,
      title: safeSubLabel,
    })
    return items
  }

  items.push({
    label: safeClassName,
    to: null,
    title: safeClassName,
  })
  return items
}
