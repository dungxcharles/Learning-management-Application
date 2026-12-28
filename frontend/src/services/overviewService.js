import api from '../api/axios.js'
import { collectResources } from './overviewData.js'
import { collectReadyToGradeProgress } from './globalStatusFilter.js'
import { collectOverviewDocuments } from './overviewDocumentsData.js'
import { collectHomeSources } from './overviewHomeData.js'
import { collectStudentResults, collectTeacherResults } from './overviewResultsData.js'

// Production global lists: real authorized API data only; no mock or fallback.
export const overviewService = {
  async getUserClasses(options = {}) {
    return (await api.get('/classes', options)).data
  },
  async getServerTime(signal) {
    const { data } = await api.get('/notifications', { params: { limit: 1 }, signal })
    return typeof data?.serverTime === 'string' && data.serverTime ? data.serverTime : null
  },
  async getResources(kind, classes, signal) {
    if (!['quizzes', 'assignments'].includes(kind)) throw new Error('Invalid resource type')
    return collectResources(classes, async (id) => {
      return (await api.get(`/classes/${id}/${kind}`, { signal })).data
    }, signal)
  },
  async getReadyToGradeProgress(assignments, { signal, previousMap, serverTime } = {}) {
    return collectReadyToGradeProgress(
      assignments,
      async (classId, assignmentId, requestSignal) =>
        (await api.get(`/classes/${classId}/progress`, {
          params: { type: 'assignment', id: assignmentId },
          signal: requestSignal,
        })).data,
      { signal, previousMap, serverTime },
    )
  },
  async getDocuments(classes, signal) {
    return collectOverviewDocuments(classes, async (id, requestSignal) => {
      return (await api.get(`/classes/${id}/documents`, { signal: requestSignal })).data
    }, signal)
  },
  async getHomeSources(classes, { signal, previousBatches } = {}) {
    return collectHomeSources(classes, async (classId, source, requestSignal) => {
      return (await api.get(`/classes/${classId}/${source}`, { signal: requestSignal })).data
    }, { signal, previousBatches })
  },
  async getStudentResults(classes, { signal, previous } = {}) {
    return collectStudentResults(
      classes,
      {
        readResource: async (classId, source, requestSignal) =>
          (await api.get(`/classes/${classId}/${source}`, { signal: requestSignal })).data,
        readAttemptResult: async (attemptId, requestSignal) =>
          (await api.get(`/attempts/${attemptId}`, { signal: requestSignal })).data,
      },
      { signal, previous },
    )
  },
  async getTeacherResults(classes, { signal, previous } = {}) {
    return collectTeacherResults(
      classes,
      {
        readResource: async (classId, source, requestSignal) =>
          (await api.get(`/classes/${classId}/${source}`, { signal: requestSignal })).data,
        readProgress: async (classId, type, id, requestSignal) =>
          (await api.get(`/classes/${classId}/progress`, { params: { type, id }, signal: requestSignal })).data,
      },
      { signal, previous },
    )
  },
}
