<script lang="ts" setup>
import type { UserProfile } from '@/api/types/diary'
import { authApi } from '@/api/diary'
import { useTokenStore } from '@/store/token'

defineOptions({
  name: 'ProfileMe',
})

definePage({
  style: {
    navigationBarTitleText: '我的',
  },
})

const tokenStore = useTokenStore()
const profile = ref<UserProfile | null>(null)
const isDev = import.meta.env.DEV

async function loadProfile() {
  if (!tokenStore.validToken) {
    profile.value = null
    return
  }
  try {
    profile.value = await authApi.getProfile()
  }
  catch {
    profile.value = null
  }
}

async function handleWxLogin() {
  uni.login({
    provider: 'weixin',
    success: async ({ code }) => {
      if (!code) {
        uni.showToast({ title: '获取微信凭证失败', icon: 'none' })
        return
      }
      const res = await authApi.wxLogin(code)
      tokenStore.setTokenInfo({ token: res.tokenValue, expiresIn: 2592000 })
      profile.value = res.user
      uni.showToast({ title: '登录成功', icon: 'success' })
    },
    fail: () => {
      uni.showToast({ title: '当前环境不支持微信登录，请使用开发登录', icon: 'none' })
    },
  })
}

async function handleDevLogin() {
  const res = await authApi.devLogin('dev_openid_001')
  tokenStore.setTokenInfo({ token: res.tokenValue, expiresIn: 2592000 })
  profile.value = res.user
  uni.showToast({ title: '开发登录成功', icon: 'success' })
}

async function handleLogout() {
  try {
    await authApi.logout()
  }
  catch {
    // Ignore logout network failure
  }
  await tokenStore.logout()
  profile.value = null
  uni.showToast({ title: '已退出登录', icon: 'none' })
}

onShow(() => {
  loadProfile()
})
</script>

<template>
  <view class="min-h-screen bg-[#f7f8fa] px-4 pb-24 pt-6">
    <view class="rounded-2xl bg-white p-5 shadow-sm">
      <view v-if="profile" class="flex items-center justify-between">
        <view>
          <view class="text-lg text-[#111827] font-semibold">
            {{ profile.nickname }}
          </view>
          <view class="mt-1 text-xs text-[#6b7280]">
            {{ profile.bio || '记录每天的小确幸' }}
          </view>
        </view>
        <view
          class="rounded-full bg-[#fee2e2] px-3 py-1.5 text-xs text-[#b91c1c]"
          @click="handleLogout"
        >
          退出登录
        </view>
      </view>

      <view v-else class="space-y-3">
        <view class="text-base text-[#111827] font-semibold">
          未登录
        </view>
        <view
          class="rounded-xl bg-[#018d71] py-2.5 text-center text-sm text-white font-medium"
          @click="handleWxLogin"
        >
          微信一键登录
        </view>
        <view
          v-if="isDev"
          class="rounded-xl border border-[#d1d5db] py-2.5 text-center text-sm text-[#374151]"
          @click="handleDevLogin"
        >
          本地开发快捷登录 (dev-login)
        </view>
      </view>
    </view>
  </view>
</template>
