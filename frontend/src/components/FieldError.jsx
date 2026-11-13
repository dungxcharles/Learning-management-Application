/**
 * Field error — Spec §9.2 Validation Error State.
 * Red error text with warning icon below the invalid input.
 * Valid data in other fields is preserved (handled by parent form).
 */
export default function FieldError({ message }) {
  if (!message) return null
  return (
    <p className="field-error" role="alert">
      <span aria-hidden="true">⚠ </span>
      {message}
    </p>
  )
}
