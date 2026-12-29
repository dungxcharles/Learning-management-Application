import { useInView } from '../../hooks/useInView.js'

/**
 * Reveal Component — ui-spec §4.5, FE-MO-01 §8
 * Triggers .mo-reveal.is-in animation when element scrolls into view.
 * 
 * Props:
 *   as: string (HTML tag name, default 'div')
 *   index: number (stagger index, written to CSS variable --i, default 0)
 *   threshold: number (intersection threshold, default 0.2)
 *   className: string (additional CSS class names)
 *   style: object (additional inline styles, merged after --i)
 *   children: ReactNode
 */
export default function Reveal({
  as: Tag = 'div',
  index = 0,
  threshold = 0.2,
  className = '',
  style = {},
  children,
  ...rest
}) {
  const [ref, inView] = useInView({ threshold, once: true })

  const mergedClasses = ['mo-reveal', inView ? 'is-in' : '', className]
    .filter(Boolean)
    .join(' ')

  const mergedStyle = {
    '--i': index,
    ...style,
  }

  return (
    <Tag ref={ref} className={mergedClasses} style={mergedStyle} {...rest}>
      {children}
    </Tag>
  )
}
