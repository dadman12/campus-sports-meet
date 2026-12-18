import { defineStore } from 'pinia'
import { ref } from 'vue'

export interface User {
  id: number
  username: string
  role: string
  name: string
}

export const useUserStore = defineStore('user', () => {
  const user = ref<User | null>(null)
  const isLoggedIn = ref(false)

  const setUser = (userData: User) => {
    user.value = userData
    isLoggedIn.value = true
    sessionStorage.setItem('user', JSON.stringify(userData))
  }

  const logout = () => {
    user.value = null
    isLoggedIn.value = false
    sessionStorage.removeItem('accessToken')
    sessionStorage.removeItem('user')
  }

  const initUser = () => {
    const storedUser = sessionStorage.getItem('user')
    if (storedUser && sessionStorage.getItem('accessToken')) {
      user.value = JSON.parse(storedUser)
      isLoggedIn.value = true
    }
  }

  return {
    user,
    isLoggedIn,
    setUser,
    logout,
    initUser
  }
})