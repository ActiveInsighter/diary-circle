export type DiaryVisibility = 'PRIVATE' | 'GROUP'
export type AuditStatus = 'PENDING' | 'PASS' | 'REJECT'
export type GroupRole = 'OWNER' | 'ADMIN' | 'MEMBER'

export interface UserProfile {
  id: string | number
  nickname: string
  avatarUrl?: string
  bio?: string
}

export interface LoginResult {
  tokenName: string
  tokenPrefix: string
  tokenValue: string
  user: UserProfile
}

export interface PageResult<T> {
  records: T[]
  total: number
  page: number
  size: number
  hasMore: boolean
}

export interface DiaryItem {
  id: string | number
  userId: string | number
  authorNickname: string
  authorAvatarUrl?: string
  title?: string
  content: string
  mediaKeys: string[]
  mood?: string
  weather?: string
  tags: string[]
  location?: string
  diaryDate: string
  visibility: DiaryVisibility
  auditStatus: AuditStatus
  groupIds: Array<string | number>
  createdAt: string
  updatedAt: string
}

export interface DiaryCreatePayload {
  title?: string
  content: string
  mediaKeys?: string[]
  mood?: string
  weather?: string
  tags?: string[]
  location?: string
  diaryDate?: string
  visibility: DiaryVisibility
  groupIds?: Array<string | number>
}

export interface GroupSummary {
  id: string | number
  name: string
  avatarUrl?: string
  description?: string
  ownerId: string | number
  myRole: GroupRole
  memberCount: number
  maxMembers: number
  createdAt: string
}

export interface GroupCreatePayload {
  name: string
  description?: string
  avatarUrl?: string
  maxMembers?: number
}

export interface InvitePreview {
  inviteCode: string
  groupId: string | number
  groupName: string
  groupAvatarUrl?: string
  groupDescription?: string
  memberCount: number
  maxMembers: number
  valid: boolean
  expireAt: string
}
