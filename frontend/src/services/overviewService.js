import api from '../api/axios.js'
import { collectResources } from './overviewData.js'

// Production global lists: real authorized API data only; no mock or fallback.
export const overviewService = {
  async getUserClasses(options = {}) {
    return (await api.get('/classes', options)).data
  },
  async getResources(kind, classes, signal) {
    if (!['quizzes', 'assignments'].includes(kind)) throw new Error('Invalid resource type')
    return collectResources(classes, async (id) => {
      return (await api.get(`/classes/${id}/${kind}`, { signal })).data
    }, signal)
  },
}
