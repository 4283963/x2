import { createRouter, createWebHistory } from 'vue-router'
import WeighingView from '../views/WeighingView.vue'
import FormulaView from '../views/FormulaView.vue'
import FormulaEditor from '../views/FormulaEditor.vue'

const routes = [
  { path: '/', redirect: '/weighing' },
  { path: '/weighing', name: 'Weighing', component: WeighingView },
  { path: '/formulas', name: 'Formulas', component: FormulaView },
  { path: '/formulas/new', name: 'NewFormula', component: FormulaEditor },
  { path: '/formulas/:id/edit', name: 'EditFormula', component: FormulaEditor }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
