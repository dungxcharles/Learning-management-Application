/**
 * Asset Manifest — docs/ui-assets.md
 * Maps slot identifiers to asset paths and default dimensions.
 */

export const ASSET_MANIFEST = {
  // Brand
  'brand-logo': { src: '/assets/brand/logo.svg', width: 120, height: 28, type: 'image' },
  'brand-mark': { src: '/assets/brand/logo-mark.svg', width: 32, height: 32, type: 'image' },

  // Welcome: Hero Chips
  'hero-chip-classes': { src: '/assets/hero/chip-classes.svg', width: 24, height: 24, type: 'image' },
  'hero-chip-documents': { src: '/assets/hero/chip-documents.svg', width: 24, height: 24, type: 'image' },
  'hero-chip-quizzes': { src: '/assets/hero/chip-quizzes.svg', width: 24, height: 24, type: 'image' },
  'hero-chip-assignments': { src: '/assets/hero/chip-assignments.svg', width: 24, height: 24, type: 'image' },
  'hero-chip-grading': { src: '/assets/hero/chip-grading.svg', width: 24, height: 24, type: 'image' },
  'hero-chip-progress': { src: '/assets/hero/chip-progress.svg', width: 24, height: 24, type: 'image' },

  // Welcome: Intro & Features Media (16:10/16:9 English vector illustrations on disk — zero 404 requests)
  'media-intro': {
    src: '/assets/usecases/art-weekly.svg',
    aspect: '16/9',
    type: 'image',
  },
  'media-classes': {
    src: '/assets/usecases/art-weekly.svg',
    aspect: '16/10',
    type: 'image',
  },
  'media-documents': {
    src: '/assets/usecases/art-exam.svg',
    aspect: '16/10',
    type: 'image',
  },
  'media-quizzes': {
    src: '/assets/usecases/art-quick.svg',
    aspect: '16/10',
    type: 'image',
  },
  'media-assignments': {
    src: '/assets/usecases/art-homework.svg',
    aspect: '16/10',
    type: 'image',
  },
  'media-progress': {
    src: '/assets/usecases/art-checkins.svg',
    aspect: '16/10',
    type: 'image',
  },

  // Welcome: Feature Cards
  'card-create-join': { src: '/assets/cards/create-join.svg', width: 24, height: 24, type: 'image' },
  'card-documents': { src: '/assets/cards/documents.svg', width: 24, height: 24, type: 'image' },
  'card-quiz-build': { src: '/assets/cards/quiz-build.svg', width: 24, height: 24, type: 'image' },
  'card-quiz-take': { src: '/assets/cards/quiz-take.svg', width: 24, height: 24, type: 'image' },
  'card-assignments': { src: '/assets/cards/assignments.svg', width: 24, height: 24, type: 'image' },
  'card-progress': { src: '/assets/cards/progress.svg', width: 24, height: 24, type: 'image' },

  // Welcome: Use Cases Tabs & Artwork
  'usecase-tab-weekly': { src: '/assets/usecases/tab-weekly.svg', width: 20, height: 20, type: 'image' },
  'usecase-tab-quick': { src: '/assets/usecases/tab-quick.svg', width: 20, height: 20, type: 'image' },
  'usecase-tab-homework': { src: '/assets/usecases/tab-homework.svg', width: 20, height: 20, type: 'image' },
  'usecase-tab-exam': { src: '/assets/usecases/tab-exam.svg', width: 20, height: 20, type: 'image' },
  'usecase-tab-checkins': { src: '/assets/usecases/tab-checkins.svg', width: 20, height: 20, type: 'image' },
  'usecase-art-weekly': { src: '/assets/usecases/art-weekly.svg', aspect: '16/10', type: 'image' },
  'usecase-art-quick': { src: '/assets/usecases/art-quick.svg', aspect: '16/10', type: 'image' },
  'usecase-art-homework': { src: '/assets/usecases/art-homework.svg', aspect: '16/10', type: 'image' },
  'usecase-art-exam': { src: '/assets/usecases/art-exam.svg', aspect: '16/10', type: 'image' },
  'usecase-art-checkins': { src: '/assets/usecases/art-checkins.svg', aspect: '16/10', type: 'image' },

  // UI Icons
  'ui-chevron-down': { src: '/assets/ui/chevron-down.svg', width: 16, height: 16, type: 'image' },
  'ui-copy': { src: '/assets/ui/copy.svg', width: 16, height: 16, type: 'image' },
  'ui-download': { src: '/assets/ui/download.svg', width: 16, height: 16, type: 'image' },
  'ui-upload': { src: '/assets/ui/upload.svg', width: 16, height: 16, type: 'image' },
  'ui-edit': { src: '/assets/ui/edit.svg', width: 16, height: 16, type: 'image' },
  'ui-trash': { src: '/assets/ui/trash.svg', width: 16, height: 16, type: 'image' },
  'ui-warning': { src: '/assets/ui/warning.svg', width: 16, height: 16, type: 'image' },
  'ui-check': { src: '/assets/ui/check.svg', width: 16, height: 16, type: 'image' },
  'ui-close': { src: '/assets/ui/close.svg', width: 16, height: 16, type: 'image' },
  'ui-clock': { src: '/assets/ui/clock.svg', width: 16, height: 16, type: 'image' },
  'ui-file-pdf': { src: '/assets/ui/file-pdf.svg', width: 20, height: 20, type: 'image' },
  'ui-file-docx': { src: '/assets/ui/file-docx.svg', width: 20, height: 20, type: 'image' },
  'ui-file-txt': { src: '/assets/ui/file-txt.svg', width: 20, height: 20, type: 'image' },

  // Empty & System States
  'empty-classes': { src: '/assets/empty/classes.svg', width: 160, height: 160, type: 'image' },
  'empty-documents': { src: '/assets/empty/documents.svg', width: 160, height: 160, type: 'image' },
  'empty-quizzes': { src: '/assets/empty/quizzes.svg', width: 160, height: 160, type: 'image' },
  'empty-assignments': { src: '/assets/empty/assignments.svg', width: 160, height: 160, type: 'image' },
  'empty-members': { src: '/assets/empty/members.svg', width: 160, height: 160, type: 'image' },
  'empty-progress': { src: '/assets/empty/progress.svg', width: 160, height: 160, type: 'image' },
  'system-401': { src: '/assets/system/401.svg', width: 240, height: 180, type: 'image' },
  'system-403': { src: '/assets/system/403.svg', width: 240, height: 180, type: 'image' },
  'system-404': { src: '/assets/system/404.svg', width: 240, height: 180, type: 'image' },
  'system-409': { src: '/assets/system/409.svg', width: 240, height: 180, type: 'image' },
  'system-network': { src: '/assets/system/network-error.svg', width: 240, height: 180, type: 'image' },

  // Navigation & Mockup-aligned UI (FE-VIS-01.01)
  'nav-classes': { src: '/assets/nav/classes.svg', width: 20, height: 20, type: 'image' },
  'nav-documents': { src: '/assets/nav/documents.svg', width: 20, height: 20, type: 'image' },
  'nav-quizzes': { src: '/assets/nav/quizzes.svg', width: 20, height: 20, type: 'image' },
  'nav-assignments': { src: '/assets/nav/assignments.svg', width: 20, height: 20, type: 'image' },
  'nav-members': { src: '/assets/nav/members.svg', width: 20, height: 20, type: 'image' },
  'nav-progress': { src: '/assets/nav/progress.svg', width: 20, height: 20, type: 'image' },
  'nav-profile': { src: '/assets/nav/profile.svg', width: 20, height: 20, type: 'image' },
  'nav-logout': { src: '/assets/nav/logout.svg', width: 20, height: 20, type: 'image' },
  'ui-back': { src: '/assets/ui/back.svg', width: 20, height: 20, type: 'image' },
  'ui-more': { src: '/assets/ui/more.svg', width: 20, height: 20, type: 'image' },
  'ui-calendar': { src: '/assets/ui/calendar.svg', width: 20, height: 20, type: 'image' },
  'ui-attach': { src: '/assets/ui/attach.svg', width: 20, height: 20, type: 'image' },
  'ui-check-circle': { src: '/assets/ui/check-circle.svg', width: 20, height: 20, type: 'image' },

  // UI Polish Slots (FE-PL-03..10, FE-AUTH-02)
  'auth-hero': { src: '/assets/auth/hero-a.jpg', width: 2560, height: 1440, type: 'image' },
  'auth-field-user': { src: '/assets/auth/field-user.svg', width: 20, height: 20, type: 'image' },
  'auth-field-lock': { src: '/assets/auth/field-lock.svg', width: 20, height: 20, type: 'image' },
  'nav-stream': { src: '/assets/nav/stream.svg', width: 20, height: 20, type: 'image' },
  'empty-stream': { src: '/assets/empty/stream.svg', width: 160, height: 160, type: 'image' },
  'nav-home': { src: '/assets/nav/home.svg', width: 20, height: 20, type: 'image' },
  'nav-results': { src: '/assets/nav/results.svg', width: 20, height: 20, type: 'image' },
  'ui-bell': { src: '/assets/ui/bell.svg', width: 20, height: 20, type: 'image' },

  // Welcome: Testimonial Avatars (FE-WEL-08 §4.2)
  ...Array.from({ length: 24 }, (_, i) => {
    const num = String(i + 1).padStart(2, '0')
    return {
      [`avatar-testimonial-${num}`]: {
        src: `/assets/avatars/testimonials/${num}.jpg`,
        width: 44,
        height: 44,
        type: 'image',
      },
    }
  }).reduce((acc, curr) => ({ ...acc, ...curr }), {}),
}

