import { defineStore } from 'pinia'
import { authApi } from '@/api'

interface MenuNode {
  id: number
  name: string
  path?: string
  icon?: string
  children?: MenuNode[]
}

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: localStorage.getItem('gov_token') || '',
    platformToken: localStorage.getItem('gov_platform_token') || '',
    user: JSON.parse(localStorage.getItem('gov_user') || 'null'),
    platformUser: JSON.parse(localStorage.getItem('gov_platform_user') || 'null'),
    menus: JSON.parse(localStorage.getItem('gov_menus') || '[]') as MenuNode[]
  }),
  actions: {
    async loginTenant(payload: { tenantCode: string; username: string; password: string }) {
      const res: any = await authApi.login(payload)
      this.token = res.data.token
      this.user = res.data.user
      this.menus = res.data.menus || []
      localStorage.setItem('gov_token', this.token)
      localStorage.setItem('gov_user', JSON.stringify(this.user))
      localStorage.setItem('gov_menus', JSON.stringify(this.menus))
    },
    async loginPlatform(payload: { username: string; password: string }) {
      const res: any = await authApi.platformLogin(payload)
      this.platformToken = res.data.token
      this.platformUser = res.data.user
      localStorage.setItem('gov_platform_token', this.platformToken)
      localStorage.setItem('gov_platform_user', JSON.stringify(this.platformUser))
    },
    async refreshMenus() {
      if (!this.token) return
      const res: any = await authApi.me()
      if (res.data?.user) {
        this.user = res.data.user
      }
      if (res.data?.menus) {
        this.menus = res.data.menus
        localStorage.setItem('gov_menus', JSON.stringify(this.menus))
      }
    },
    logoutTenant() {
      authApi.logout().catch(() => undefined)
      this.token = ''
      this.user = null
      this.menus = []
      localStorage.removeItem('gov_token')
      localStorage.removeItem('gov_user')
      localStorage.removeItem('gov_menus')
    },
    logoutPlatform() {
      this.platformToken = ''
      this.platformUser = null
      localStorage.removeItem('gov_platform_token')
      localStorage.removeItem('gov_platform_user')
    }
  }
})
