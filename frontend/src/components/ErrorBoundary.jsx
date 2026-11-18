import { Component } from 'react'

/**
 * ErrorBoundary — FE-PL-02, INDEX.md
 * Catches render errors inside a tab/subview and displays a friendly recovery UI.
 * Provides a "Reload tab" button to reset the boundary.
 */
export class ErrorBoundary extends Component {
  constructor(props) {
    super(props)
    this.state = { hasError: false, error: null }
  }

  static getDerivedStateFromError(error) {
    return { hasError: true, error }
  }

  componentDidCatch(error, errorInfo) {
    console.error('ErrorBoundary caught an error:', error, errorInfo)
  }

  handleReset = () => {
    this.setState({ hasError: false, error: null })
  }

  render() {
    if (this.state.hasError) {
      return (
        <div
          className="content-card"
          style={{
            padding: 'var(--space-8) var(--space-6)',
            textAlign: 'center',
            margin: 'var(--space-6) 0',
          }}
          role="alert"
        >
          <h3
            style={{
              fontSize: '18px',
              fontWeight: 700,
              color: 'var(--color-danger)',
              marginBottom: 'var(--space-2)',
            }}
          >
            Something went wrong
          </h3>
          <p
            style={{
              fontSize: '14px',
              color: 'var(--color-text-muted)',
              marginBottom: 'var(--space-5)',
              maxWidth: '480px',
              marginLeft: 'auto',
              marginRight: 'auto',
            }}
          >
            This tab encountered an unexpected error. You can reload this tab or switch to another section.
          </p>
          <button
            type="button"
            className="btn btn-secondary"
            onClick={this.handleReset}
          >
            Reload tab
          </button>
        </div>
      )
    }

    return this.props.children
  }
}

export default ErrorBoundary
