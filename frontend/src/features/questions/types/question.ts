export type Category = 'JAVA' | 'SPRING' | 'JPA' | 'DATABASE' | 'NETWORK' | 'OS' | 'PROJECT';
export type Difficulty = 'EASY' | 'NORMAL' | 'HARD';
export type QuestionType = 'EXPECTED' | 'ACTUAL';
export type ReviewStatus = 'NOT_REVIEWED' | 'NEEDS_REVIEW' | 'REVIEWED';

export interface InterviewQuestion {
  id: number;
  question: string;
  answer: string;
  category: Category;
  difficulty: Difficulty;
  questionType: QuestionType;
  createdAt: string;
  updatedAt: string;
}

export interface InterviewQuestionListItem {
  id: number;
  question: string;
  category: Category;
  difficulty: Difficulty;
  questionType: QuestionType;
  favorite: boolean;
  reviewStatus: ReviewStatus;
  createdAt: string;
}

export interface QuestionPageResponse {
  items: InterviewQuestionListItem[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface QuestionSummaryResponse {
  totalCount: number;
  questionTypeCounts: Record<QuestionType, number>;
  categoryCounts: Record<Category, number>;
  difficultyCounts: Record<Difficulty, number>;
  recentQuestions: InterviewQuestionListItem[];
}

export interface InterviewQuestionDetail {
  id: number;
  question: string;
  answer: string;
  category: Category;
  difficulty: Difficulty;
  questionType: QuestionType;
  favorite: boolean;
  reviewStatus: ReviewStatus;
  lastReviewedAt: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface QuestionFavoriteUpdateRequest {
  favorite: boolean;
}

export interface QuestionReviewStatusUpdateRequest {
  reviewStatus: ReviewStatus;
}

export interface QuestionCreateRequest {
  question: string;
  answer: string;
  category: Category;
  difficulty: Difficulty;
  questionType: QuestionType;
}

export interface QuestionUpdateRequest {
  question?: string;
  answer?: string;
  category?: Category;
  difficulty?: Difficulty;
  questionType?: QuestionType;
}

export const CATEGORIES = ['JAVA', 'SPRING', 'JPA', 'DATABASE', 'NETWORK', 'OS', 'PROJECT'] as const;
export const DIFFICULTIES = ['EASY', 'NORMAL', 'HARD'] as const;
export const QUESTION_TYPES = ['EXPECTED', 'ACTUAL'] as const;
export const REVIEW_STATUSES = ['NOT_REVIEWED', 'NEEDS_REVIEW', 'REVIEWED'] as const;

export const CATEGORY_LABELS: Record<Category, string> = {
  JAVA: 'Java',
  SPRING: 'Spring',
  JPA: 'JPA',
  DATABASE: '데이터베이스',
  NETWORK: '네트워크',
  OS: '운영체제',
  PROJECT: '프로젝트',
};

export const DIFFICULTY_LABELS: Record<Difficulty, string> = {
  EASY: '쉬움',
  NORMAL: '보통',
  HARD: '어려움',
};

export const QUESTION_TYPE_LABELS: Record<QuestionType, string> = {
  EXPECTED: '예상 질문',
  ACTUAL: '실제 질문',
};

export const REVIEW_STATUS_LABELS: Record<ReviewStatus, string> = {
  NOT_REVIEWED: '미복습',
  NEEDS_REVIEW: '다시 볼 질문',
  REVIEWED: '복습 완료',
};

