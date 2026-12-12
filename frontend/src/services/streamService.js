import api from '../api/axios.js'
import { collectClassStream } from './streamData.js'

export const streamService = {
  getClassStream(classId, options = {}) {
    return collectClassStream(classId, async (kind, signal) => {
      return (await api.get(`/classes/${classId}/${kind}`, { signal })).data
    }, options)
  },
}
