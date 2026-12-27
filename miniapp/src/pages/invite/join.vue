<script lang="ts" setup>
import type { InvitePreview } from '@/api/types/diary'
import { groupApi } from '@/api/diary'
import { useTokenStore } from '@/store/token'

defineOptions({
  name: 'InviteJoin',
})

definePage({
  style: {
    navigationBarTitleText: '加入群组',
  },
})

const tokenStore = useTokenStore()
const inviteCode = ref('')
const preview = ref<InvitePreview | null>(null)
const loading = ref(true)
const joining = ref(false)

async function loadPreview(code: string) {
  loading.value = true
  try {
    preview.value = await groupApi.previewInvite(code)
  }
  catch {
    preview.value = null
  }
  finally {
    loading.value = false
  }
}

async function handleJoin() {
  if (!tokenStore.validToken) {
    uni.showToast({ title: '请先登录再加入群组', icon: 'none' })
    uni.switchTab({ url: '/pages/me/me' })
    return
  }
  joining.value = true
  try {
    await groupApi.joinByInvite(inviteCode.value)
    uni.showToast({ title: '加入成功', icon: 'success' })
    setTimeout(() => {
      uni.switchTab({ url: '/pages/group/index' })
    }, 500)
  }
  finally {
    joining.value = false
  }
}

onLoad((options) => {
  // Support both share-card query (?code=XXX) and wxacode scan (?scene=XXX)
  const raw = (options?.code || options?.scene || '') as string
  inviteCode.value = decodeURIComponent(raw).trim()
  if (inviteCode.value) {
    loadPreview(inviteCode.value)
  }
  else {
    loading.value = false
  }
})
</script>

<template>
  <view class="min-h-screen bg-[#f7f8fa] px-4 pt-12">
    <view class="rounded-2xl bg-white p-6 text-center shadow-sm">
      <view v-if="loading" class="py-8 text-sm text-[#9ca3af]">
        正在加载邀请信息...
      </view>
      <view v-else-if="!preview" class="py-8 text-sm text-[#ef4444]">
        邀请链接无效或已过期
      </view>
      <view v-else>
        <view class="text-xs text-[#6b7280]">
          邀请你加入群组
        </view>
        <view class="mt-2 text-xl text-[#111827] font-bold">
          {{ preview.groupName }}
        </view>
        <view class="mt-2 text-xs text-[#6b7280]">
          {{ preview.groupDescription || '一起用日记记录生活点滴' }}
        </view>
        <view class="mt-3 text-xs text-[#9ca3af]">
          当前成员 {{ preview.memberCount }} / {{ preview.maxMembers }}
        </view>
        <view
          class="mt-6 rounded-xl py-3 text-sm text-white font-medium"
          :class="preview.valid ? 'bg-[#018d71]' : 'bg-[#9ca3af]'"
          @click="preview.valid && !joining && handleJoin()"
        >
          {{ !preview.valid ? '该邀请已失效' : (joining ? '加入中...' : '确认加入群组') }}
        </view>
      </view>
    </view>
  </view>
</template>
