<script lang="ts" setup>
import type { GroupSummary } from '@/api/types/diary'
import { groupApi } from '@/api/diary'
import { useTokenStore } from '@/store/token'

defineOptions({
  name: 'GroupIndex',
})

definePage({
  style: {
    navigationBarTitleText: '我的群组',
  },
})

const tokenStore = useTokenStore()
const groups = ref<GroupSummary[]>([])
const inviteCodeInput = ref('')
const newGroupName = ref('')

async function fetchGroups() {
  if (!tokenStore.validToken) {
    groups.value = []
    return
  }
  try {
    groups.value = await groupApi.listMine()
  }
  catch {
    // Handled by http interceptor
  }
}

async function handleCreateGroup() {
  if (!newGroupName.value.trim()) {
    uni.showToast({ title: '请输入群组名称', icon: 'none' })
    return
  }
  await groupApi.create({ name: newGroupName.value.trim() })
  newGroupName.value = ''
  uni.showToast({ title: '群组创建成功', icon: 'success' })
  fetchGroups()
}

function handleJoinByCode() {
  const code = inviteCodeInput.value.trim()
  if (!code) {
    uni.showToast({ title: '请输入邀请码', icon: 'none' })
    return
  }
  uni.navigateTo({ url: `/pages/invite/join?code=${encodeURIComponent(code)}` })
}

async function handleGenerateInvite(groupId: string | number) {
  const invite = await groupApi.createInvite(groupId)
  uni.setClipboardData({
    data: invite.inviteCode,
    success: () => {
      uni.showToast({ title: `邀请码 ${invite.inviteCode} 已复制`, icon: 'none' })
    },
  })
}

onShow(() => {
  fetchGroups()
})
</script>

<template>
  <view class="min-h-screen bg-[#f7f8fa] px-4 pb-24 pt-4">
    <view class="mb-4 rounded-2xl bg-white p-4 shadow-sm">
      <view class="text-sm text-[#374151] font-medium">
        通过邀请码加入群组
      </view>
      <view class="mt-2 flex items-center gap-2">
        <input
          v-model="inviteCodeInput"
          class="flex-1 rounded-xl bg-[#f3f4f6] px-3 py-2 text-sm"
          placeholder="输入 10 位群组邀请码"
        >
        <view
          class="rounded-xl bg-[#018d71] px-4 py-2 text-sm text-white"
          @click="handleJoinByCode"
        >
          加入
        </view>
      </view>
    </view>

    <view class="mb-4 rounded-2xl bg-white p-4 shadow-sm">
      <view class="text-sm text-[#374151] font-medium">
        新建私密群组
      </view>
      <view class="mt-2 flex items-center gap-2">
        <input
          v-model="newGroupName"
          class="flex-1 rounded-xl bg-[#f3f4f6] px-3 py-2 text-sm"
          placeholder="例如：一家人 / 闺蜜小圈 / 考研打卡"
        >
        <view
          class="rounded-xl bg-[#111827] px-4 py-2 text-sm text-white"
          @click="handleCreateGroup"
        >
          创建
        </view>
      </view>
    </view>

    <view v-if="groups.length === 0" class="rounded-2xl bg-white p-8 text-center text-sm text-[#9ca3af] shadow-sm">
      暂未加入任何群组
    </view>

    <view v-else class="space-y-3">
      <view
        v-for="group in groups"
        :key="group.id"
        class="rounded-2xl bg-white p-4 shadow-sm"
      >
        <view class="flex items-center justify-between">
          <view>
            <view class="text-base text-[#111827] font-semibold">
              {{ group.name }}
            </view>
            <view class="mt-1 text-xs text-[#6b7280]">
              {{ group.memberCount }} / {{ group.maxMembers }} 人 · {{ group.myRole }}
            </view>
          </view>
          <view
            class="rounded-full border border-[#018d71] px-3 py-1 text-xs text-[#018d71]"
            @click="handleGenerateInvite(group.id)"
          >
            复制邀请码
          </view>
        </view>
      </view>
    </view>
  </view>
</template>
