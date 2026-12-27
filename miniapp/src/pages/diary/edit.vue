<script lang="ts" setup>
import type { DiaryVisibility, GroupSummary } from '@/api/types/diary'
import { diaryApi, groupApi } from '@/api/diary'

defineOptions({
  name: 'DiaryEdit',
})

definePage({
  style: {
    navigationBarTitleText: '写日记',
  },
})

const title = ref('')
const content = ref('')
const mood = ref('calm')
const visibility = ref<DiaryVisibility>('PRIVATE')
const groups = ref<GroupSummary[]>([])
const selectedGroupIds = ref<Array<string | number>>([])
const submitting = ref(false)

const moods = [
  { key: 'happy', label: '开心' },
  { key: 'calm', label: '平静' },
  { key: 'tired', label: '疲惫' },
  { key: 'excited', label: '期待' },
]

function toggleGroup(groupId: string | number) {
  const idx = selectedGroupIds.value.indexOf(groupId)
  if (idx >= 0) {
    selectedGroupIds.value.splice(idx, 1)
  }
  else {
    selectedGroupIds.value.push(groupId)
  }
}

async function handleSubmit() {
  if (!content.value.trim()) {
    uni.showToast({ title: '写点什么再保存吧', icon: 'none' })
    return
  }
  if (visibility.value === 'GROUP' && selectedGroupIds.value.length === 0) {
    uni.showToast({ title: '请至少选择一个共享群组', icon: 'none' })
    return
  }
  submitting.value = true
  try {
    await diaryApi.create({
      title: title.value.trim() || undefined,
      content: content.value.trim(),
      mood: mood.value,
      visibility: visibility.value,
      groupIds: visibility.value === 'GROUP' ? selectedGroupIds.value : [],
    })
    uni.showToast({ title: '保存成功', icon: 'success' })
    setTimeout(() => {
      uni.navigateBack()
    }, 500)
  }
  finally {
    submitting.value = false
  }
}

onLoad(async () => {
  try {
    groups.value = await groupApi.listMine()
  }
  catch {
    groups.value = []
  }
})
</script>

<template>
  <view class="min-h-screen bg-[#f7f8fa] p-4">
    <view class="rounded-2xl bg-white p-4 shadow-sm space-y-3">
      <input
        v-model="title"
        class="border-b border-[#f3f4f6] pb-2 text-base font-medium"
        placeholder="标题（可选）"
      >
      <textarea
        v-model="content"
        class="min-h-40 w-full text-sm leading-6"
        placeholder="记录今天的心情与故事..."
        maxlength="10000"
      />

      <view class="pt-2">
        <view class="mb-2 text-xs text-[#6b7280]">
          心情
        </view>
        <view class="flex flex-wrap gap-2">
          <view
            v-for="m in moods"
            :key="m.key"
            class="rounded-full px-3 py-1 text-xs"
            :class="mood === m.key ? 'bg-[#018d71] text-white' : 'bg-[#f3f4f6] text-[#4b5563]'"
            @click="mood = m.key"
          >
            {{ m.label }}
          </view>
        </view>
      </view>

      <view class="pt-2">
        <view class="mb-2 text-xs text-[#6b7280]">
          可见范围
        </view>
        <view class="flex gap-2">
          <view
            class="rounded-xl px-3 py-1.5 text-xs"
            :class="visibility === 'PRIVATE' ? 'bg-[#111827] text-white' : 'bg-[#f3f4f6] text-[#4b5563]'"
            @click="visibility = 'PRIVATE'"
          >
            仅自己可见
          </view>
          <view
            class="rounded-xl px-3 py-1.5 text-xs"
            :class="visibility === 'GROUP' ? 'bg-[#018d71] text-white' : 'bg-[#f3f4f6] text-[#4b5563]'"
            @click="visibility = 'GROUP'"
          >
            同步到指定群组
          </view>
        </view>

        <view v-if="visibility === 'GROUP'" class="mt-3 flex flex-wrap gap-2">
          <view
            v-for="g in groups"
            :key="g.id"
            class="rounded-full px-3 py-1 text-xs"
            :class="selectedGroupIds.includes(g.id) ? 'bg-[#ecfdf5] text-[#047857] border border-[#018d71]' : 'bg-[#f3f4f6] text-[#6b7280]'"
            @click="toggleGroup(g.id)"
          >
            {{ g.name }}
          </view>
          <view v-if="groups.length === 0" class="text-xs text-[#9ca3af]">
            你还没有加入任何群组
          </view>
        </view>
      </view>
    </view>

    <view
      class="mt-6 rounded-2xl bg-[#018d71] py-3 text-center text-sm text-white font-medium"
      :class="submitting ? 'opacity-60' : ''"
      @click="!submitting && handleSubmit()"
    >
      {{ submitting ? '保存中...' : '保存日记' }}
    </view>
  </view>
</template>
