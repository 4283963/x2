import axios from 'axios'

const formulaApi = axios.create({
  baseURL: '/api/formulas',
  timeout: 10000
})

const scaleApi = axios.create({
  baseURL: '',
  timeout: 5000
})

const weighingRecordApi = axios.create({
  baseURL: '/api/weighing-records',
  timeout: 10000
})

export const formulaService = {
  getAll: () => formulaApi.get('/'),
  getById: (id) => formulaApi.get(`/${id}`),
  getByCode: (code) => formulaApi.get(`/code/${code}`),
  getByCategory: (category) => formulaApi.get(`/category/${category}`),
  getCategories: () => formulaApi.get('/categories'),
  search: (keyword) => formulaApi.get('/search', { params: { keyword } }),
  create: (data) => formulaApi.post('/', data),
  update: (id, data) => formulaApi.put(`/${id}`, data),
  delete: (id) => formulaApi.delete(`/${id}`)
}

export const scaleService = {
  getWeight: () => scaleApi.get('/api/weight'),
  getStatus: () => scaleApi.get('/api/status'),
  setMockWeight: (weight, stable = true) =>
    scaleApi.post('/api/mock/set-weight', { weight, stable })
}

export const weighingRecordService = {
  create: (data) => weighingRecordApi.post('/', data),
  getByFormula: (formulaId) => weighingRecordApi.get(`/formula/${formulaId}`),
  getByFormulaAndItem: (formulaId, itemIndex) =>
    weighingRecordApi.get(`/formula/${formulaId}/item/${itemIndex}`),
  deleteByFormula: (formulaId) => weighingRecordApi.delete(`/formula/${formulaId}`)
}

export default formulaApi
