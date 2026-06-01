# Small Group Hub

소규모 그룹용 팀 피드/링크 아카이브 MVP.

## 구성

- `backend`: Spring Boot REST API
- `frontend`: React SPA
- DB: H2 file DB, `backend/data/small-group-hub.mv.db`

## 기본 계정

```text
displayName: admin
memberId: 1
PIN: 1234
role: ADMIN
```

## 실행

백엔드:

```powershell
cd D:\SmallGroupHub\backend
.\mvnw.cmd spring-boot:run
```

프론트:

```powershell
cd D:\SmallGroupHub\frontend
npm.cmd run dev
```

접속:

```text
http://localhost:5173
```

H2 콘솔:

```text
http://localhost:8080/h2-console
JDBC URL: jdbc:h2:file:./data/small-group-hub
User Name: sa
Password: 비움
```

## 현재 기능

- PIN 기반 멤버 식별
- 관리자 멤버 생성
- 채널 목록/생성
- 게시글 작성/조회/검색
- 타입: NOTE, LINK, ANNOUNCEMENT, TASK, DECISION
- 태그 필터
- 댓글
- 고정글
- 작성자/관리자 기반 수정, 삭제
- 소프트 삭제

## 다음 보강 후보

- PIN 해시 저장
- 그룹 비밀번호 또는 세션 로그인
- 읽음 상태
- 링크 미리보기
- 활동 로그
- 파일 첨부
