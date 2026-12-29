import AssetImage from './AssetImage.jsx'

/**
 * Field error — Spec §9.2, ui-spec §4.3, §6.3
 * Displays error text in red with AssetImage slot 'ui-warning' (no glyph/icon).
 */
export default function FieldError({ message, id }) {
  if (!message) return null
  return (
    <p id={id} className="field-error" role="alert" style={{ display: 'inline-flex', alignItems: 'center', gap: '6px', color: 'var(--color-danger)', fontSize: '13px', margin: '4px 0 0' }}>
      <AssetImage slot="ui-warning" alt="" width={14} height={14} />
      <span>{message}</span>
    </p>
  )
}
