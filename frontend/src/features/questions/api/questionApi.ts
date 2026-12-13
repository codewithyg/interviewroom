import type {
  InterviewQuestionListItem,
  InterviewQuestionDetail,
  QuestionPageResponse,
  QuestionCreateRequest,
  QuestionUpdateRequest,
  ReviewStatus,
} from '../types/question';
import type { QuestionSearchCondition, QuestionSort } from '../types/questionSearch';
import { buildQuestionSearchParams } from '../utils/questionSearch';

const BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api/v1';

type RawQuestionListItem = Omit<InterviewQuestionListItem, 'createdAt' | 'favorite' | 'reviewStatus'> & {
  createdAt?: string;
  createAt?: string;
  favorite?: boolean;
  reviewStatus?: ReviewStatus;
};

interface RawQuestionPageResponse {
  items: RawQuestionListItem[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

function mapQuestionListItem(item: RawQuestionListItem): InterviewQuestionListItem {
  return {
    id: item.id,
    question: item.question,
    category: item.category,
    difficulty: item.difficulty,
    questionType: item.questionType,
    favorite: Boolean(item.favorite),
    reviewStatus: item.reviewStatus ?? 'NOT_REVIEWED',
    createdAt: item.createdAt ?? item.createAt ?? '',
  };
}

/**
 * API 에러 처리를 위한 헬퍼 함수
 */
async function handleResponse<T>(response: Response): Promise<T> {
  if (!response.ok) {
    let errorMessage = `API Request failed with status ${response.status}`;
    try {
      const errorData = await response.json();
      if (errorData && errorData.message) {
        errorMessage = errorData.message;
      }
    } catch {
      // JSON 파싱 실패 시 기본 상태 코드 메시지 사용
    }
    throw new Error(errorMessage);
  }
  
  if (response.status === 204) {
    return null as unknown as T;
  }
  
  return response.json() as Promise<T>;
}

/**
 * 1. 질문 목록 조회 (GET /questions)
 */
export async function getQuestions(condition?: QuestionSearchCondition): Promise<InterviewQuestionListItem[]> {
  let url = `${BASE_URL}/questions`;
  if (condition) {
    const params = buildQuestionSearchParams(condition);
    const queryString = params.toString();
    if (queryString) {
      url = `${url}?${queryString}`;
    }
  }

  const response = await fetch(url, {
    method: 'GET',
    headers: {
      'Content-Type': 'application/json',
    },
  });
  const items = await handleResponse<RawQuestionListItem[]>(response);
  return items.map(mapQuestionListItem);
}

/**
 * 1-1. 질문 목록 페이징 조회 (GET /questions/page)
 */
export async function getQuestionsPage(
  condition?: QuestionSearchCondition,
  page = 0,
  size = 10,
  sort: QuestionSort = 'latest',
  signal?: AbortSignal
): Promise<QuestionPageResponse> {
  const params = condition ? buildQuestionSearchParams(condition, sort) : new URLSearchParams();
  if (!params.has('sort')) {
    params.set('sort', sort);
  }
  params.set('page', String(page));
  params.set('size', String(size));

  const response = await fetch(`${BASE_URL}/questions/page?${params.toString()}`, {
    method: 'GET',
    headers: {
      'Content-Type': 'application/json',
    },
    signal,
  });

  const data = await handleResponse<RawQuestionPageResponse>(response);
  return {
    ...data,
    items: (data.items ?? []).map(mapQuestionListItem),
  };
}

/**
 * 2. 질문 상세 조회 (GET /questions/{questionId})
 */
export async function getQuestion(questionId: number): Promise<InterviewQuestionDetail> {
  const response = await fetch(`${BASE_URL}/questions/${questionId}`, {
    method: 'GET',
    headers: {
      'Content-Type': 'application/json',
    },
  });
  return handleResponse<InterviewQuestionDetail>(response);
}

/**
 * 3. 질문 등록 (POST /questions)
 */
export async function createQuestion(request: QuestionCreateRequest): Promise<InterviewQuestionDetail> {
  const response = await fetch(`${BASE_URL}/questions`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify(request),
  });
  return handleResponse<InterviewQuestionDetail>(response);
}

/**
 * 4. 질문 수정 (PATCH /questions/{questionId})
 */
export async function updateQuestion(
  questionId: number,
  request: QuestionUpdateRequest
): Promise<InterviewQuestionDetail> {
  const response = await fetch(`${BASE_URL}/questions/${questionId}`, {
    method: 'PATCH',
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify(request),
  });
  return handleResponse<InterviewQuestionDetail>(response);
}

/**
 * 5. 질문 삭제 (DELETE /questions/{questionId})
 */
export async function deleteQuestion(questionId: number): Promise<void> {
  const response = await fetch(`${BASE_URL}/questions/${questionId}`, {
    method: 'DELETE',
    headers: {
      'Content-Type': 'application/json',
    },
  });
  await handleResponse<void>(response);
}

/**
 * 6. 즐겨찾기 상태 변경 (PATCH /questions/{questionId}/favorite)
 */
export async function updateQuestionFavorite(
  questionId: number,
  favorite: boolean
): Promise<InterviewQuestionDetail> {
  const response = await fetch(`${BASE_URL}/questions/${questionId}/favorite`, {
    method: 'PATCH',
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify({ favorite }),
  });
  return handleResponse<InterviewQuestionDetail>(response);
}

/**
 * 7. 복습 상태 변경 (PATCH /questions/{questionId}/review-status)
 */
export async function updateQuestionReviewStatus(
  questionId: number,
  reviewStatus: ReviewStatus
): Promise<InterviewQuestionDetail> {
  const response = await fetch(`${BASE_URL}/questions/${questionId}/review-status`, {
    method: 'PATCH',
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify({ reviewStatus }),
  });
  return handleResponse<InterviewQuestionDetail>(response);
}
