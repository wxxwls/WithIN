# 업무상 제재/사고 사례 API

## 설치 방법

1. 패키지 설치:
```bash
npm install
```

2. 서버 실행:
```bash
npm start
```
또는 개발 모드 (자동 재시작):
```bash
npm run dev
```

## Postman 테스트 방법

### 방법 1: Postman 컬렉션 Import
1. Postman 실행
2. Collections 탭에서 Import 버튼 클릭
3. `postman-collection.json` 파일 선택
4. Import 완료 후 각 API 테스트

### 방법 2: 수동 테스트

#### 1. 업무상 제재/사고 사례 검색
- **Method**: GET
- **URL**: `http://localhost:3000/api/accident-cases/search`
- **Query Parameters** (선택적):
  - `keyword`: 검색 키워드
  - `category`: 카테고리 (안전사고, 정보보안, 재무)
  - `startDate`: 시작 날짜 (YYYY-MM-DD)
  - `endDate`: 종료 날짜 (YYYY-MM-DD)
  - `severity`: 심각도 (중대, 경미)
  - `department`: 부서명

**테스트 예시**:
```
GET http://localhost:3000/api/accident-cases/search?keyword=사고&category=안전사고
```

#### 2. 업무상 제재/사고 사례 즐겨찾기 조회
- **Method**: GET
- **URL**: `http://localhost:3000/api/accident-cases/favorites`
- **Headers**:
  - `user-id`: user123 (사용자 ID)

#### 3. 업무상 제재/사고 사례 즐겨찾기 등록
- **Method**: POST
- **URL**: `http://localhost:3000/api/accident-cases/favorites`
- **Headers**:
  - `Content-Type`: application/json
  - `user-id`: user123
- **Body** (JSON):
```json
{
  "caseId": 1
}
```

#### 4. 업무상 제재/사고 사례 즐겨찾기 삭제
- **Method**: DELETE
- **URL**: `http://localhost:3000/api/accident-cases/favorites/{caseId}`
- **Headers**:
  - `user-id`: user123

**테스트 예시**:
```
DELETE http://localhost:3000/api/accident-cases/favorites/1
```

## 테스트 시나리오

### 시나리오 1: 기본 검색 테스트
1. 전체 사례 조회: `/api/accident-cases/search`
2. 키워드 검색: `/api/accident-cases/search?keyword=사고`
3. 카테고리별 검색: `/api/accident-cases/search?category=안전사고`
4. 복합 조건 검색: `/api/accident-cases/search?keyword=사고&severity=중대`

### 시나리오 2: 즐겨찾기 테스트
1. 즐겨찾기 조회 (빈 목록 확인)
2. 사례 1번 즐겨찾기 등록
3. 즐겨찾기 재조회 (추가 확인)
4. 사례 2번 즐겨찾기 등록
5. 중복 등록 시도 (에러 확인)
6. 사례 1번 즐겨찾기 삭제
7. 즐겨찾기 조회 (삭제 확인)

## 응답 형식

### 성공 응답
```json
{
  "success": true,
  "data": [...],
  "total": 3
}
```

### 에러 응답
```json
{
  "success": false,
  "message": "에러 메시지",
  "error": "상세 에러 정보"
}
```

## Mock 데이터 ID
- 1: 안전 수칙 미준수로 인한 사고
- 2: 개인정보 유출 사건
- 3: 회계 부정 사례