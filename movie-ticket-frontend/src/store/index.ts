import { createPinia } from 'pinia'

export * from './user'
export * from './film'
export * from './seat'
export * from './order'
export * from './search'
export * from './favorite'
export * from './notification'

const pinia = createPinia()

export default pinia
