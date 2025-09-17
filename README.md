## spring_login

도메인 기반 디렉터리로 구성된 게시판 CRUD + 회원가입/로그인(JWT) 백엔드입니다.

### 실행 환경
- Java 21 (Gradle Toolchain 사용)
- Spring Boot 3.3.x
- Gradle
- H2 (in-memory)

### 주요 기술 스택
- spring-boot-starter-web
- spring-boot-starter-security
- spring-boot-starter-validation
- spring-boot-starter-data-jpa
- H2 Database
- Lombok
- JJWT (io.jsonwebtoken)

### 프로젝트 구조
```
src/main/java/com/example/spring_login/
 ├── config/
 │   └── SecurityConfig.java
 ├── auth/
 │   ├── controller/AuthController.java
 │   ├── dto/AuthDtos.java
 │   ├── jwt/JwtProvider.java
 │   ├── jwt/JwtAuthenticationFilter.java
 │   ├── domain/RefreshToken.java
 │   └── repository/RefreshTokenRepository.java
 ├── member/
 │   ├── controller/MemberController.java
 │   ├── service/MemberService.java
 │   ├── repository/MemberRepository.java
 │   ├── domain/Member.java
 │   └── dto/{MemberSignupRequest, MemberProfileResponse}.java
 └── board/
     ├── controller/BoardController.java
     ├── service/BoardService.java
     ├── repository/BoardRepository.java
     └── domain/Board.java
```
- Recipe 도메인은 제거되었습니다.

### 보안/인증
- JWT 기반 Stateless 인증 (세션 미사용)
- 공개 경로: `/auth/signup`, `/auth/login`, `/auth/refresh`, 정적 리소스, H2 콘솔
- 게시판 조회(GET `/boards/**`)는 공개, 작성/수정/삭제는 인증 필요
- `application.yml` 설정 예시(키는 반드시 교체)
```yaml
app:
  jwt:
    # 예시 키: 반드시 256비트 이상 Base64 문자열로 교체
    secret: VGhpc0lzQVN1ZmZpY2llbnRseUxvbmdTZWNyZXRLZXlGb3JIUzI1NiEh
    access-ttl-ms: 900000       # 15m
    refresh-ttl-ms: 1209600000  # 14d
```

### 로컬 실행
1. Java 21이 설치되어 있는지 확인: `java -version`
2. 프로젝트 루트에서 실행:
```bash
./gradlew bootRun
```
또는
```bash
./gradlew clean build && java -jar build/libs/*-SNAPSHOT.jar
```
- H2 콘솔: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:testdb`, user `sa`, password 비움)

### API 개요
- 인증
  - 회원가입: POST `/auth/signup` `{email, password, name}`
  - 로그인: POST `/auth/login` `{email, password}` → `{accessToken, refreshToken}`
  - 재발급: POST `/auth/refresh` `{refreshToken}` → 새 `accessToken`
  - 로그아웃: POST `/auth/logout` `{refreshToken}` (Authorization: Bearer 필요)
- 회원
  - 내 정보: GET `/members/me` (Authorization: Bearer)
- 게시판
  - 목록: GET `/boards` (공개)
  - 상세: GET `/boards/{id}` (공개)
  - 작성: POST `/boards` `{title, content}` (Authorization: Bearer)
  - 수정: PUT `/boards/{id}` `{title, content}` (작성자만)
  - 삭제: DELETE `/boards/{id}` (작성자만)

### curl 예시
- 회원가입
```bash
curl -i -X POST http://localhost:8080/auth/signup \
  -H "Content-Type: application/json" \
  -d '{"email":"user1@example.com","password":"pass12345","name":"User1"}'
```
- 로그인(토큰 발급)
```bash
curl -s -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"user1@example.com","password":"pass12345"}'
# 응답: {"accessToken":"...","refreshToken":"..."}
```
- 게시글 작성(Authorization 헤더 필요)
```bash
ACCESS=eyJ... # 로그인 응답 accessToken
curl -i -X POST http://localhost:8080/boards \
  -H "Authorization: Bearer $ACCESS" \
  -H "Content-Type: application/json" \
  -d '{"title":"첫글","content":"내용"}'
```
- 재발급
```bash
curl -s -X POST http://localhost:8080/auth/refresh \
  -H "Content-Type: application/json" \
  -d '{"refreshToken":"<refresh-token>"}'
```
- 로그아웃
```bash
curl -i -X POST http://localhost:8080/auth/logout \
  -H "Authorization: Bearer $ACCESS" \
  -H "Content-Type: application/json" \
  -d '{"refreshToken":"<refresh-token>"}'
```

### 비고
- 운영 배포 시: 비밀키/TTL은 환경변수로 분리, HTTPS 사용, CORS/로그 정책/예외 응답 표준화 권장.
- 관리자 권한/역할(Role) 추가는 `SecurityConfig`와 회원 도메인 역할 필드를 확장하여 적용 가능합니다.

### 라이센스
MIT
