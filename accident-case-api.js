const express = require('express');
const router = express.Router();

// Mock 데이터 (실제로는 DB에서 가져와야 함)
const mockAccidentCases = [
  {
    id: 1,
    title: "안전 수칙 미준수로 인한 사고",
    description: "작업장 안전수칙 미준수로 발생한 사고 사례",
    category: "안전사고",
    date: "2024-01-15",
    severity: "중대",
    department: "생산부"
  },
  {
    id: 2,
    title: "개인정보 유출 사건",
    description: "직원의 부주의로 인한 고객 정보 유출",
    category: "정보보안",
    date: "2024-02-20",
    severity: "경미",
    department: "IT부"
  },
  {
    id: 3,
    title: "회계 부정 사례",
    description: "경비 처리 과정에서의 부정행위",
    category: "재무",
    date: "2024-03-10",
    severity: "중대",
    department: "재무부"
  }
];

// 사용자별 즐겨찾기 저장 (실제로는 DB에 저장)
const userFavorites = {};

// 1. 업무상 제재/사고 사례 검색 API
router.get('/api/accident-cases/search', (req, res) => {
  try {
    const { keyword, category, startDate, endDate, severity, department } = req.query;
    
    let results = [...mockAccidentCases];
    
    // 키워드 검색
    if (keyword) {
      results = results.filter(item => 
        item.title.includes(keyword) || 
        item.description.includes(keyword)
      );
    }
    
    // 카테고리 필터
    if (category) {
      results = results.filter(item => item.category === category);
    }
    
    // 날짜 범위 필터
    if (startDate) {
      results = results.filter(item => new Date(item.date) >= new Date(startDate));
    }
    if (endDate) {
      results = results.filter(item => new Date(item.date) <= new Date(endDate));
    }
    
    // 심각도 필터
    if (severity) {
      results = results.filter(item => item.severity === severity);
    }
    
    // 부서 필터
    if (department) {
      results = results.filter(item => item.department === department);
    }
    
    res.json({
      success: true,
      data: results,
      total: results.length
    });
  } catch (error) {
    res.status(500).json({
      success: false,
      message: '검색 중 오류가 발생했습니다.',
      error: error.message
    });
  }
});

// 2. 업무상 제재/사고 사례 즐겨찾기 조회 API
router.get('/api/accident-cases/favorites', (req, res) => {
  try {
    // 실제로는 인증된 사용자 ID를 사용해야 함
    const userId = req.headers['user-id'] || 'defaultUser';
    
    const userFavoriteIds = userFavorites[userId] || [];
    const favoriteCases = mockAccidentCases.filter(item => 
      userFavoriteIds.includes(item.id)
    );
    
    res.json({
      success: true,
      data: favoriteCases,
      total: favoriteCases.length
    });
  } catch (error) {
    res.status(500).json({
      success: false,
      message: '즐겨찾기 조회 중 오류가 발생했습니다.',
      error: error.message
    });
  }
});

// 3. 업무상 제재/사고 사례 즐겨찾기 등록 API
router.post('/api/accident-cases/favorites', (req, res) => {
  try {
    const { caseId } = req.body;
    const userId = req.headers['user-id'] || 'defaultUser';
    
    if (!caseId) {
      return res.status(400).json({
        success: false,
        message: '사례 ID가 필요합니다.'
      });
    }
    
    // 해당 사례가 존재하는지 확인
    const caseExists = mockAccidentCases.find(item => item.id === caseId);
    if (!caseExists) {
      return res.status(404).json({
        success: false,
        message: '해당 사례를 찾을 수 없습니다.'
      });
    }
    
    // 사용자의 즐겨찾기 목록 초기화
    if (!userFavorites[userId]) {
      userFavorites[userId] = [];
    }
    
    // 이미 즐겨찾기에 있는지 확인
    if (userFavorites[userId].includes(caseId)) {
      return res.status(409).json({
        success: false,
        message: '이미 즐겨찾기에 추가된 사례입니다.'
      });
    }
    
    // 즐겨찾기 추가
    userFavorites[userId].push(caseId);
    
    res.status(201).json({
      success: true,
      message: '즐겨찾기에 추가되었습니다.',
      data: {
        caseId,
        addedAt: new Date().toISOString()
      }
    });
  } catch (error) {
    res.status(500).json({
      success: false,
      message: '즐겨찾기 등록 중 오류가 발생했습니다.',
      error: error.message
    });
  }
});

// 4. 업무상 제재/사고 사례 즐겨찾기 삭제 API
router.delete('/api/accident-cases/favorites/:caseId', (req, res) => {
  try {
    const caseId = parseInt(req.params.caseId);
    const userId = req.headers['user-id'] || 'defaultUser';
    
    // 사용자의 즐겨찾기 목록이 없거나 비어있는 경우
    if (!userFavorites[userId] || userFavorites[userId].length === 0) {
      return res.status(404).json({
        success: false,
        message: '즐겨찾기 목록이 비어있습니다.'
      });
    }
    
    // 즐겨찾기에서 해당 사례 찾기
    const favoriteIndex = userFavorites[userId].indexOf(caseId);
    if (favoriteIndex === -1) {
      return res.status(404).json({
        success: false,
        message: '즐겨찾기에서 해당 사례를 찾을 수 없습니다.'
      });
    }
    
    // 즐겨찾기에서 삭제
    userFavorites[userId].splice(favoriteIndex, 1);
    
    res.json({
      success: true,
      message: '즐겨찾기에서 삭제되었습니다.',
      data: {
        caseId,
        deletedAt: new Date().toISOString()
      }
    });
  } catch (error) {
    res.status(500).json({
      success: false,
      message: '즐겨찾기 삭제 중 오류가 발생했습니다.',
      error: error.message
    });
  }
});

module.exports = router;