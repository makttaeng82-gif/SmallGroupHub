import { useEffect, useMemo, useState } from 'react'
import type { FormEvent } from 'react'
import './App.css'

const API_BASE = import.meta.env.VITE_API_BASE ?? 'http://localhost:8080'

// 백엔드 DTO와 맞춘 프론트 타입입니다.
// API 응답 구조가 바뀌면 이 타입도 같이 수정해야 합니다.
type Role = 'ADMIN' | 'MEMBER'
type PostType = 'NOTE' | 'LINK' | 'ANNOUNCEMENT' | 'TASK' | 'DECISION'

type Member = { id: number; displayName: string; role: Role; active: boolean }
type Channel = { id: number; name: string; slug: string }
type Comment = { id: number; authorId: number; authorName: string; body: string; createdAt: string }
type Post = {
  id: number
  channelId: number
  channelName: string
  authorId: number
  authorName: string
  type: PostType
  title: string
  body: string
  url?: string
  tags: string[]
  pinned: boolean
  createdAt: string
  comments: Comment[]
}

type Auth = { memberId: number; pin: string }

const postTypes: PostType[] = ['NOTE', 'LINK', 'ANNOUNCEMENT', 'TASK', 'DECISION']

function headers(auth?: Auth) {
  // 이 프로젝트는 간단한 헤더 기반 인증을 씁니다.
  // 글 작성/삭제 같은 요청에는 멤버 ID와 PIN을 같이 보냅니다.
  return {
    'Content-Type': 'application/json',
    ...(auth ? { 'X-Member-Id': String(auth.memberId), 'X-Member-Pin': auth.pin } : {}),
  }
}

async function api<T>(path: string, init?: RequestInit): Promise<T> {
  // fetch 공통 함수입니다.
  // 실패 응답이면 백엔드의 message를 꺼내 화면에 보여줄 수 있게 Error로 바꿉니다.
  const response = await fetch(`${API_BASE}${path}`, init)
  if (!response.ok) {
    const body = await response.json().catch(() => null)
    throw new Error(body?.message ?? `HTTP ${response.status}`)
  }
  if (response.status === 204) return undefined as T
  return response.json()
}

function App() {
  // members/channels/posts는 서버에서 가져온 화면의 핵심 데이터입니다.
  const [members, setMembers] = useState<Member[]>([])
  const [channels, setChannels] = useState<Channel[]>([])
  const [posts, setPosts] = useState<Post[]>([])
  const [auth, setAuth] = useState<Auth>(() => ({ memberId: Number(localStorage.getItem('memberId') ?? 1), pin: localStorage.getItem('pin') ?? '1234' }))
  const [channelId, setChannelId] = useState<number | ''>('')
  const [query, setQuery] = useState('')
  const [tag, setTag] = useState('')
  const [message, setMessage] = useState('')
  const [draft, setDraft] = useState({ type: 'NOTE' as PostType, title: '', body: '', url: '', tags: '' })
  const [comments, setComments] = useState<Record<number, string>>({})

  // 선택된 memberId에 해당하는 멤버 정보를 찾아 화면에 표시합니다.
  const currentMember = useMemo(() => members.find((member) => member.id === auth.memberId), [members, auth.memberId])

  async function loadBase() {
    // 앱 시작 시 한 번만 필요한 기본 데이터입니다.
    // 멤버 목록은 로그인 선택 박스, 채널 목록은 사이드바에 씁니다.
    const [nextMembers, nextChannels] = await Promise.all([
      api<Member[]>('/api/members'),
      api<Channel[]>('/api/channels'),
    ])
    setMembers(nextMembers)
    setChannels(nextChannels)
  }

  async function loadPosts() {
    // channelId, query, tag 값으로 피드를 필터링합니다.
    // 값이 비어 있으면 URL 파라미터에 넣지 않습니다.
    const params = new URLSearchParams()
    if (channelId) params.set('channelId', String(channelId))
    if (query.trim()) params.set('q', query.trim())
    if (tag.trim()) params.set('tag', tag.trim())
    const suffix = params.toString() ? `?${params}` : ''
    setPosts(await api<Post[]>(`/api/posts${suffix}`))
  }

  async function createPost(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setMessage('')
    try {
      // 채널을 선택하지 않았다면 첫 번째 기본 채널에 작성합니다.
      const defaultChannel = channelId || channels[0]?.id
      await api<Post>('/api/posts', {
        method: 'POST',
        headers: headers(auth),
        body: JSON.stringify({
          channelId: defaultChannel,
          type: draft.type,
          title: draft.title,
          body: draft.body,
          url: draft.url || null,
          tags: draft.tags.split(',').map((item) => item.trim()).filter(Boolean),
        }),
      })
      setDraft({ type: 'NOTE', title: '', body: '', url: '', tags: '' })
      await loadPosts()
    } catch (error) {
      setMessage(error instanceof Error ? error.message : '등록 실패')
    }
  }

  async function togglePin(post: Post) {
    await api<Post>(`/api/posts/${post.id}`, {
      method: 'PATCH',
      headers: headers(auth),
      body: JSON.stringify({ pinned: !post.pinned }),
    })
    await loadPosts()
  }

  async function deletePost(postId: number) {
    await api<void>(`/api/posts/${postId}`, { method: 'DELETE', headers: headers(auth) })
    await loadPosts()
  }

  async function createComment(postId: number) {
    const body = comments[postId]?.trim()
    if (!body) return
    // 댓글 작성 후 피드를 다시 불러와 댓글 목록을 최신 상태로 맞춥니다.
    await api<Comment>(`/api/posts/${postId}/comments`, {
      method: 'POST',
      headers: headers(auth),
      body: JSON.stringify({ body }),
    })
    setComments((current) => ({ ...current, [postId]: '' }))
    await loadPosts()
  }

  function saveAuth(next: Auth) {
    // 새로고침해도 선택한 멤버/PIN이 유지되도록 localStorage에 저장합니다.
    // 운영용 보안 저장소는 아니고, 소규모 로컬 MVP 편의 기능입니다.
    setAuth(next)
    localStorage.setItem('memberId', String(next.memberId))
    localStorage.setItem('pin', next.pin)
  }

  useEffect(() => {
    loadBase().catch((error) => setMessage(error instanceof Error ? error.message : '초기화 실패'))
  }, [])

  useEffect(() => {
    loadPosts().catch((error) => setMessage(error instanceof Error ? error.message : '조회 실패'))
  }, [channelId])

  return (
    <main className="app">
      <aside className="sidebar">
        <div className="brand">
          <h1>Small Group Hub</h1>
          <p>팀 피드</p>
        </div>

        <section className="login">
          <label>
            멤버
            <select value={auth.memberId} onChange={(event) => saveAuth({ ...auth, memberId: Number(event.target.value) })}>
              {members.map((member) => (
                <option key={member.id} value={member.id}>{member.displayName}</option>
              ))}
            </select>
          </label>
          <label>
            PIN
            <input value={auth.pin} onChange={(event) => saveAuth({ ...auth, pin: event.target.value })} />
          </label>
          <p>{currentMember ? `${currentMember.displayName} · ${currentMember.role}` : '멤버 로딩 중'}</p>
        </section>

        <nav className="channels">
          <button className={channelId === '' ? 'active' : ''} onClick={() => setChannelId('')}>전체</button>
          {channels.map((channel) => (
            <button key={channel.id} className={channelId === channel.id ? 'active' : ''} onClick={() => setChannelId(channel.id)}>
              #{channel.name}
            </button>
          ))}
        </nav>
      </aside>

      <section className="content">
        <header className="toolbar">
          <div className="search">
            <input value={query} onChange={(event) => setQuery(event.target.value)} placeholder="검색어" />
            <input value={tag} onChange={(event) => setTag(event.target.value)} placeholder="태그" />
            <button onClick={() => loadPosts()}>검색</button>
          </div>
          {message && <p className="message">{message}</p>}
        </header>

        <form className="composer" onSubmit={createPost}>
          <div className="composer-row">
            <select value={draft.type} onChange={(event) => setDraft({ ...draft, type: event.target.value as PostType })}>
              {postTypes.map((type) => <option key={type} value={type}>{type}</option>)}
            </select>
            <input value={draft.title} onChange={(event) => setDraft({ ...draft, title: event.target.value })} placeholder="제목" required />
          </div>
          <textarea value={draft.body} onChange={(event) => setDraft({ ...draft, body: event.target.value })} placeholder="내용" required />
          <div className="composer-row">
            <input value={draft.url} onChange={(event) => setDraft({ ...draft, url: event.target.value })} placeholder="링크 URL" />
            <input value={draft.tags} onChange={(event) => setDraft({ ...draft, tags: event.target.value })} placeholder="태그: 업무, 공지" />
            <button type="submit">등록</button>
          </div>
        </form>

        <section className="feed">
          {posts.map((post) => (
            <article className={`post ${post.pinned ? 'pinned' : ''}`} key={post.id}>
              <div className="post-head">
                <div>
                  <span className="meta">#{post.channelName} · {post.type} · {post.authorName}</span>
                  <h2>{post.pinned ? '고정 · ' : ''}{post.title}</h2>
                </div>
                <div className="actions">
                  <button onClick={() => togglePin(post)}>{post.pinned ? '고정해제' : '고정'}</button>
                  <button onClick={() => deletePost(post.id)}>삭제</button>
                </div>
              </div>
              <p className="body">{post.body}</p>
              {post.url && <a className="link" href={post.url} target="_blank" rel="noreferrer">{post.url}</a>}
              <div className="tags">{post.tags.map((item) => <button key={item} onClick={() => setTag(item)}>#{item}</button>)}</div>
              <div className="comments">
                {post.comments.map((comment) => (
                  <p key={comment.id}><strong>{comment.authorName}</strong> {comment.body}</p>
                ))}
                <div className="comment-box">
                  <input value={comments[post.id] ?? ''} onChange={(event) => setComments({ ...comments, [post.id]: event.target.value })} placeholder="댓글" />
                  <button onClick={() => createComment(post.id)}>댓글</button>
                </div>
              </div>
            </article>
          ))}
          {posts.length === 0 && <p className="empty">게시글 없음</p>}
        </section>
      </section>
    </main>
  )
}

export default App
