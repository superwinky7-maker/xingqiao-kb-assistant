import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useUserStore = defineStore('user', () => {
  const users = [
    { code: 'emp001', name: '产品部员工（emp001）' },
    { code: 'emp002', name: '新入职员工（emp002）' },
    { code: 'emp003', name: '财务对接人（emp003）' }
  ]

  const saved = localStorage.getItem('xingqiao_user_code')
  const currentUserCode = ref(saved || 'emp001')

  function setUserCode(code) {
    currentUserCode.value = code
    localStorage.setItem('xingqiao_user_code', code)
  }

  return {
    users,
    currentUserCode,
    setUserCode
  }
})