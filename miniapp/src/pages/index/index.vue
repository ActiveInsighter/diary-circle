<script lang="ts" setup>
import type { DiaryItem } from '@/api/types/diary'
import { diaryApi } from '@/api/diary'
import { useTokenStore } from '@/store/token'

defineOptions({
  name: 'DiaryHome',
})

definePage({
  type: 'home',
  style: {
    navigationBarTitleText: '日记圈',
  },
})

const tokenStore = useTokenStore()
const loading = ref(false)
const diaries = ref<DiaryItem[]>([])

async function fetchDiaries() {
  if (!tokenStore.validToken) {
    diaries.value = []
    return
  }
  loading.value = true
  try {
    const res = await diaryApi.listMine(1, 20)
    diaries.value = res.records || []
  }
  catch {
    // Error toast is handled by http interceptor
  }
  finally {
    loading.value = false
  }
}

function goCreateDiary() {
  uni.navigateTo({ url: '/pages/diary/edit' })
}

function goMe() {
  uni.switchTab({ url: '/pages/me/me' })
}

onShow(() => {
  fetchDiaries()
})
</script>

<template>
  <view class="min-h-screen bg-[#f7f8fa] px-4 pb-24 pt-4">
    <view class="mb-4 rounded-2xl bg-white p-4 shadow-sm">
      <view class="flex items-center justify-between">
        <view>
          <view class="text-lg text-[#1f2937] font-semibold">
            今日记录
          </view>
          <view class="mt-1 text-xs text-[#6b7280]">
            私密保存，或一键分享给指定亲友群组
          </view>
        </view>
        <view
          class="rounded-full bg-[#018d71] px-4 py-2 text-sm text-white font-medium"
          @click="goCreateDiary"
        >
          + 写日记
        </view>
      </view>
    </view>

    <view v-if="!tokenStore.validToken" class="rounded-2xl bg-white p-6 text-center shadow-sm">
      <view class="text-base text-[#374151] font-medium">
        登录后开启你的私人日记与圈子
      </view>
      <view class="mt-2 text-xs text-[#9ca3af]">
        支持微信一键登录，本地联调可在「我的」页使用开发快捷登录
      </view>
      <view
        class="mx-auto mt-4 w-36 rounded-full bg-[#018d71] py-2 text-sm text-white"
        @click="goMe"
      >
        前往登录
      </view>
    </view>

    <view v-else-if="loading && diaries.length === 0" class="py-12 text-center text-sm text-[#9ca3af]">
      加载中...
    </view>

    <view v-else-if="diaries.length === 0" class="rounded-2xl bg-white p-8 text-center shadow-sm">
      <view class="text-sm text-[#6b7280]">
        还没有日记，写下第一篇吧
      </view>
    </view>

    <view v-else class="space-y-3">
      <view
        v-for="item in diaries"
        :key="item.id"
        class="rounded-2xl bg-white p-4 shadow-sm"
      >
        <view class="flex items-center justify-between text-xs text-[#9ca3af]">
          <text>{{ item.diaryDate }}</text>
          <text class="rounded bg-[#ecfdf5] px-2 py-0.5 text-[#047857]">
            {{ item.visibility === 'GROUP' ? '群组共享' : '仅自己可见' }}
          </text>
        </view>
        <view v-if="item.title" class="mt-2 text-base text-[#111827] font-semibold">
          {{ item.title }}
        </view>
        <view class="mt-1.5 whitespace-pre-wrap text-sm text-[#374151] leading-6">
          {{ item.content }}
        </view>
      </view>
    </view>
  </view>
</template>
