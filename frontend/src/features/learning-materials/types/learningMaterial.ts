export type LearningMaterialType = 'BOOK' | 'LECTURE' | 'DOCUMENT' | 'OTHER';

export interface LearningMaterial {
  id: number;
  title: string;
  type: LearningMaterialType;
  url: string | null;
  note: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface LearningMaterialPageResponse {
  items: LearningMaterial[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface LearningMaterialCreateRequest {
  title: string;
  type: LearningMaterialType;
  url: string | null;
  note: string | null;
}

export type LearningMaterialUpdateRequest = LearningMaterialCreateRequest;

export interface LearningMaterialFieldError {
  field: string;
  message: string;
}

export interface LearningMaterialErrorResponse {
  status: number;
  message: string;
  errors?: LearningMaterialFieldError[];
}

export const LEARNING_MATERIAL_TYPES = ['BOOK', 'LECTURE', 'DOCUMENT', 'OTHER'] as const;

export const LEARNING_MATERIAL_TYPE_LABELS: Record<LearningMaterialType, string> = {
  BOOK: '책',
  LECTURE: '강의',
  DOCUMENT: '문서',
  OTHER: '기타',
};
