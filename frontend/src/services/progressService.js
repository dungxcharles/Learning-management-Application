import api from '../api/axios.js'
import { assignmentService } from './assignmentService.js'
import { quizService } from './quizService.js'
import { createProgressReader } from './quizProgress.js'

// Authorization and Quiz state come from the backend, including auto-submit.
export const progressService = createProgressReader({
  listQuizzes: (classId) => quizService.getQuizzes(classId),
  listAssignments: (classId) => assignmentService.listAssignments(classId),
  readQuizProgress: async (classId, quizId) => (await api.get(`/classes/${classId}/progress`, {
    params: { type: 'quiz', id: quizId },
  })).data,
  readAssignment: (id) => assignmentService.readAssignment(id),
  listTeacherSubmissions: (id) => assignmentService.listTeacherSubmissions(id),
})
