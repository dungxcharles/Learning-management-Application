import api from '../api/axios.js'
import { assignmentService } from './assignmentService.js'
import { quizService } from './quizService.js'
import { createProgressReader } from './quizProgress.js'

// Authorization and item progress state come directly from the unified backend endpoint.
export const progressService = createProgressReader({
  listQuizzes: (classId) => quizService.getQuizzes(classId),
  listAssignments: (classId) => assignmentService.listAssignments(classId),
  readQuizProgress: async (classId, quizId) => (await api.get(`/classes/${classId}/progress`, {
    params: { type: 'quiz', id: quizId },
  })).data,
  readAssignmentProgress: async (classId, assignmentId) => (await api.get(`/classes/${classId}/progress`, {
    params: { type: 'assignment', id: assignmentId },
  })).data,
})
