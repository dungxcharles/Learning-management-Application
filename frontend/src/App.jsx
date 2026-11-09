import { Routes, Route } from 'react-router-dom'

/**
 * LearnClass app shell — skeleton.
 *
 * Screen groups to implement (Spec.md §9.1), each matched to its reference image
 * in docs/mockups/ (mapping: docs/mockups/README.md):
 *   1  Public: login / register
 *   2  Profile (view/edit display name, change password)
 *   3  Class management (Teacher): class list, create class, class detail + members
 *   4  Class (Student): joined classes, join by code, class detail tabs, leave class
 *   5  Documents (shared): list / upload / download / edit / delete
 *   6  Quiz (Teacher): list, editor, publish, extend deadline, results
 *   7  Quiz (Student): list, take quiz (timer + autosave), results
 *   8  Assignment (Teacher): list, create/publish, submissions, grading
 *   9  Assignment (Student): list, detail, upload/replace, own score & feedback
 *   10 Progress (Teacher): per-activity stats + per-student table
 *
 * Navigation is class-scoped (Spec §9.1 / U-18): home = class list → one class →
 * horizontal tabs Documents | Quiz | Assignment | Members/Progress.
 */
export default function App() {
  return (
    <Routes>
      {/* TODO Sprint 1: /login, /register, /profile, /classes, /classes/:id/* */}
      <Route path="*" element={<div>LearnClass — project skeleton</div>} />
    </Routes>
  )
}
