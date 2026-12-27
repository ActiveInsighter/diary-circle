import type {
  DiaryCreatePayload,
  DiaryItem,
  GroupCreatePayload,
  GroupSummary,
  InvitePreview,
  LoginResult,
  PageResult,
  UserProfile,
} from './types/diary'
import { http } from '@/http/http'

export const authApi = {
  wxLogin(code: string) {
    return http.post<LoginResult>('/api/v1/auth/wx-login', { code })
  },
  devLogin(openid = 'dev_openid_001') {
    return http.post<LoginResult>('/api/v1/auth/dev-login', undefined, { openid })
  },
  logout() {
    return http.post<void>('/api/v1/auth/logout')
  },
  getProfile() {
    return http.get<UserProfile>('/api/v1/users/me')
  },
  updateProfile(payload: Partial<Pick<UserProfile, 'nickname' | 'avatarUrl' | 'bio'>>) {
    return http.put<UserProfile>('/api/v1/users/me', payload)
  },
}

export const diaryApi = {
  create(payload: DiaryCreatePayload) {
    return http.post<DiaryItem>('/api/v1/diaries', payload)
  },
  listMine(page = 1, size = 20) {
    return http.get<PageResult<DiaryItem>>('/api/v1/diaries/mine', { page, size })
  },
  listByGroup(groupId: string | number, page = 1, size = 20) {
    return http.get<PageResult<DiaryItem>>(`/api/v1/groups/${groupId}/diaries`, { page, size })
  },
  detail(diaryId: string | number) {
    return http.get<DiaryItem>(`/api/v1/diaries/${diaryId}`)
  },
  remove(diaryId: string | number) {
    return http.delete<void>(`/api/v1/diaries/${diaryId}`)
  },
}

export const groupApi = {
  create(payload: GroupCreatePayload) {
    return http.post<GroupSummary>('/api/v1/groups', payload)
  },
  listMine() {
    return http.get<GroupSummary[]>('/api/v1/groups/mine')
  },
  createInvite(groupId: string | number, expireHours = 168, maxUses = 20) {
    return http.post<InvitePreview>(`/api/v1/groups/${groupId}/invites`, { expireHours, maxUses })
  },
  previewInvite(inviteCode: string) {
    return http.get<InvitePreview>(`/api/v1/invites/${inviteCode}/preview`)
  },
  joinByInvite(inviteCode: string) {
    return http.post<GroupSummary>(`/api/v1/invites/${inviteCode}/join`)
  },
}
