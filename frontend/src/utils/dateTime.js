const GMT7_OFFSET_MS = 7 * 60 * 60 * 1000

// Spec §5.2: UTC timestamp -> DD/MM/YYYY HH:mm in GMT+7, independent of the device timezone.
export function formatDateTimeGmt7(iso) {
  if (!iso) return '—'
  const date = new Date(iso)
  if (Number.isNaN(date.getTime())) return '—'
  const gmt7 = new Date(date.getTime() + GMT7_OFFSET_MS)
  const pad = (n) => String(n).padStart(2, '0')
  const day = pad(gmt7.getUTCDate())
  const month = pad(gmt7.getUTCMonth() + 1)
  const year = gmt7.getUTCFullYear()
  const hours = pad(gmt7.getUTCHours())
  const minutes = pad(gmt7.getUTCMinutes())
  return `${day}/${month}/${year} ${hours}:${minutes}`
}

/** Same as formatDateTimeGmt7, with the timezone written next to the value: "01/01/2027 00:30 GMT+7". */
export function formatDateTimeGmt7Label(iso) {
  const text = formatDateTimeGmt7(iso)
  return text === '—' ? text : `${text} GMT+7`
}
