/**
 * PagePanel — ui-spec §4.4, FE-D-13, FE-PL-04, INDEX.md
 * White content panel wrapping page content over the gray surface background.
 */
export default function PagePanel({ children, className = '', style = {} }) {
  return (
    <div className={`page-panel ${className}`} style={style}>
      {children}
    </div>
  )
}
