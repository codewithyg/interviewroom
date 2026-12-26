import { apiRequest } from '../../../lib/api';
import type {
  Category,
  Difficulty,
  InterviewQuestionListItem,
  InterviewQuestionDetail,
  QuestionPageResponse,
  QuestionSummaryResponse,
  QuestionType,
  QuestionCreateRequest,
  QuestionUpdateRequest,
  ReviewStatus,
} from '../types/question';
import type { QuestionSearchCondition, QuestionSort } from '../types/questionSearch';
import { buildQuestionSearchParams } from '../utils/questionSearch';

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

interface RawQuestionSummaryResponse {
  totalCount: number;
  questionTypeCounts: Record<QuestionType, number>;
  categoryCounts: Record<Category, number>;
  difficultyCounts: Record<Difficulty, number>;
  recentQuestions: RawQuestionListItem[];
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
 * 1. 질문 목록 페이징 조회 (GET /questions/page)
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

  const data = await apiRequest<RawQuestionPageResponse>(`/questions/page?${params.toString()}`, {
    method: 'GET',
    headers: {
      'Content-Type': 'application/json',
    },
    signal,
  });

  return {
    ...data,
    items: (data.items ?? []).map(mapQuestionListItem),
  };
}

/**
 * 1-2. 대시보드 요약 조회 (GET /questions/summary)
 */
export async function getQuestionSummary(
  signal?: AbortSignal
): Promise<QuestionSummaryResponse> {
  const data = await apiRequest<RawQuestionSummaryResponse>('/questions/summary', {
    method: 'GET',
    headers: {
      'Content-Type': 'application/json',
    },
    signal,
  });

  return {
    ...data,
    recentQuestions: (data.recentQuestions ?? []).map(mapQuestionListItem),
  };
}

/**
 * 2. 질문 상세 조회 (GET /questions/{questionId})
 */
export async function getQuestion(
  questionId: number,
  signal?: AbortSignal
): Promise<InterviewQuestionDetail> {
  return apiRequest<InterviewQuestionDetail>(`/questions/${questionId}`, {
    method: 'GET',
    headers: {
      'Content-Type': 'application/json',
    },
    signal,
  });
}

/**
 * 3. 질문 등록 (POST /questions)
 */
export async function createQuestion(request: QuestionCreateRequest): Promise<InterviewQuestionDetail> {
  return apiRequest<InterviewQuestionDetail>('/questions', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify(request),
  });
}

/**
 * 4. 질문 수정 (PATCH /questions/{questionId})
 */
export async function updateQuestion(
  questionId: number,
  request: QuestionUpdateRequest
): Promise<InterviewQuestionDetail> {
  return apiRequest<InterviewQuestionDetail>(`/questions/${questionId}`, {
    method: 'PATCH',
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify(request),
  });
}

/**
 * 5. 질문 삭제 (DELETE /questions/{questionId})
 */
export async function deleteQuestion(questionId: number): Promise<void> {
  await apiRequest<void>(`/questions/${questionId}`, {
    method: 'DELETE',
    headers: {
      'Content-Type': 'application/json',
    },
  });
}

/**
 * 6. 즐겨찾기 상태 변경 (PATCH /questions/{questionId}/favorite)
 */
export async function updateQuestionFavorite(
  questionId: number,
  favorite: boolean
): Promise<InterviewQuestionDetail> {
  return apiRequest<InterviewQuestionDetail>(`/questions/${questionId}/favorite`, {
    method: 'PATCH',
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify({ favorite }),
  });
}

/**
 * 7. 복습 상태 변경 (PATCH /questions/{questionId}/review-status)
 */
export async function updateQuestionReviewStatus(
  questionId: number,
  reviewStatus: ReviewStatus
): Promise<InterviewQuestionDetail> {
  return apiRequest<InterviewQuestionDetail>(`/questions/${questionId}/review-status`, {
    method: 'PATCH',
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify({ reviewStatus }),
  });
}
