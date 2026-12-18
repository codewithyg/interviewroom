import { apiRequest, ApiError } from '../../../lib/api';
import type {
  LearningMaterial,
  LearningMaterialCreateRequest,
  LearningMaterialPageResponse,
  LearningMaterialUpdateRequest,
} from '../types/learningMaterial';

export { ApiError as LearningMaterialApiError };

/**
 * 1. 학습 자료 목록 조회 (GET /learning-materials)
 */
export async function getLearningMaterials(signal?: AbortSignal): Promise<LearningMaterial[]> {
  return apiRequest<LearningMaterial[]>('/learning-materials', {
    method: 'GET',
    headers: {
      'Content-Type': 'application/json',
    },
    signal,
  });
}

/**
 * 1-1. 학습 자료 목록 페이징 조회 (GET /learning-materials/page)
 */
export async function getLearningMaterialsPage(
  page = 0,
  size = 10,
  signal?: AbortSignal
): Promise<LearningMaterialPageResponse> {
  const params = new URLSearchParams();
  params.set('page', String(page));
  params.set('size', String(size));

  const data = await apiRequest<LearningMaterialPageResponse>(
    `/learning-materials/page?${params.toString()}`,
    {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
      },
      signal,
    }
  );

  return {
    ...data,
    items: data.items ?? [],
  };
}

/**
 * 2. 학습 자료 상세 조회 (GET /learning-materials/{materialId})
 */
export async function getLearningMaterial(
  materialId: number,
  signal?: AbortSignal
): Promise<LearningMaterial> {
  return apiRequest<LearningMaterial>(`/learning-materials/${materialId}`, {
    method: 'GET',
    headers: {
      'Content-Type': 'application/json',
    },
    signal,
  });
}

/**
 * 3. 학습 자료 등록 (POST /learning-materials)
 */
export async function createLearningMaterial(
  request: LearningMaterialCreateRequest
): Promise<LearningMaterial> {
  return apiRequest<LearningMaterial>('/learning-materials', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify(request),
  });
}

/**
 * 4. 학습 자료 수정 (PATCH /learning-materials/{materialId})
 */
export async function updateLearningMaterial(
  materialId: number,
  request: LearningMaterialUpdateRequest
): Promise<LearningMaterial> {
  return apiRequest<LearningMaterial>(`/learning-materials/${materialId}`, {
    method: 'PATCH',
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify(request),
  });
}

/**
 * 5. 학습 자료 삭제 (DELETE /learning-materials/{materialId})
 */
export async function deleteLearningMaterial(materialId: number): Promise<void> {
  await apiRequest<void>(`/learning-materials/${materialId}`, {
    method: 'DELETE',
    headers: {
      'Content-Type': 'application/json',
    },
  });
}

/**
 * 6. 질문에 연결된 학습 자료 목록 조회 (GET /questions/{questionId}/learning-materials)
 */
export async function getQuestionLearningMaterials(
  questionId: number,
  signal?: AbortSignal
): Promise<LearningMaterial[]> {
  return apiRequest<LearningMaterial[]>(`/questions/${questionId}/learning-materials`, {
    method: 'GET',
    headers: {
      'Content-Type': 'application/json',
    },
    signal,
  });
}

/**
 * 7. 질문에 학습 자료 연결 (PUT /questions/{questionId}/learning-materials/{materialId})
 */
export async function linkQuestionLearningMaterial(
  questionId: number,
  materialId: number
): Promise<void> {
  await apiRequest<void>(`/questions/${questionId}/learning-materials/${materialId}`, {
    method: 'PUT',
    headers: {
      'Content-Type': 'application/json',
    },
  });
}

/**
 * 8. 질문에서 학습 자료 연결 해제 (DELETE /questions/{questionId}/learning-materials/{materialId})
 */
export async function unlinkQuestionLearningMaterial(
  questionId: number,
  materialId: number
): Promise<void> {
  await apiRequest<void>(`/questions/${questionId}/learning-materials/${materialId}`, {
    method: 'DELETE',
    headers: {
      'Content-Type': 'application/json',
    },
  });
}
