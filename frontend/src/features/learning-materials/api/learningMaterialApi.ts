import type {
  LearningMaterial,
  LearningMaterialCreateRequest,
  LearningMaterialUpdateRequest,
  LearningMaterialErrorResponse,
  LearningMaterialFieldError,
} from '../types/learningMaterial';

const BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api/v1';

export class LearningMaterialApiError extends Error {
  status: number;
  errors: LearningMaterialFieldError[];

  constructor(status: number, message: string, errors: LearningMaterialFieldError[] = []) {
    super(message);
    this.name = 'LearningMaterialApiError';
    this.status = status;
    this.errors = errors;
  }
}

async function handleResponse<T>(response: Response): Promise<T> {
  if (!response.ok) {
    let errorMessage = `API Request failed with status ${response.status}`;
    let fieldErrors: LearningMaterialFieldError[] = [];
    let status = response.status;

    try {
      const errorData = (await response.json()) as Partial<LearningMaterialErrorResponse>;
      if (errorData) {
        if (typeof errorData.status === 'number') {
          status = errorData.status;
        }
        if (errorData.message) {
          errorMessage = errorData.message;
        }
        if (Array.isArray(errorData.errors)) {
          fieldErrors = errorData.errors;
        }
      }
    } catch {
      // JSON 파싱 실패 시 기본 상태 코드 메시지 사용
    }

    throw new LearningMaterialApiError(status, errorMessage, fieldErrors);
  }

  if (response.status === 204) {
    return null as unknown as T;
  }

  return response.json() as Promise<T>;
}

/**
 * 1. 학습 자료 목록 조회 (GET /learning-materials)
 */
export async function getLearningMaterials(signal?: AbortSignal): Promise<LearningMaterial[]> {
  const response = await fetch(`${BASE_URL}/learning-materials`, {
    method: 'GET',
    headers: {
      'Content-Type': 'application/json',
    },
    signal,
  });
  return handleResponse<LearningMaterial[]>(response);
}

/**
 * 2. 학습 자료 상세 조회 (GET /learning-materials/{materialId})
 */
export async function getLearningMaterial(
  materialId: number,
  signal?: AbortSignal
): Promise<LearningMaterial> {
  const response = await fetch(`${BASE_URL}/learning-materials/${materialId}`, {
    method: 'GET',
    headers: {
      'Content-Type': 'application/json',
    },
    signal,
  });
  return handleResponse<LearningMaterial>(response);
}

/**
 * 3. 학습 자료 등록 (POST /learning-materials)
 */
export async function createLearningMaterial(
  request: LearningMaterialCreateRequest
): Promise<LearningMaterial> {
  const response = await fetch(`${BASE_URL}/learning-materials`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify(request),
  });
  return handleResponse<LearningMaterial>(response);
}

/**
 * 4. 학습 자료 수정 (PATCH /learning-materials/{materialId})
 */
export async function updateLearningMaterial(
  materialId: number,
  request: LearningMaterialUpdateRequest
): Promise<LearningMaterial> {
  const response = await fetch(`${BASE_URL}/learning-materials/${materialId}`, {
    method: 'PATCH',
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify(request),
  });
  return handleResponse<LearningMaterial>(response);
}

/**
 * 5. 학습 자료 삭제 (DELETE /learning-materials/{materialId})
 */
export async function deleteLearningMaterial(materialId: number): Promise<void> {
  const response = await fetch(`${BASE_URL}/learning-materials/${materialId}`, {
    method: 'DELETE',
    headers: {
      'Content-Type': 'application/json',
    },
  });
  await handleResponse<void>(response);
}

/**
 * 6. 질문에 연결된 학습 자료 목록 조회 (GET /questions/{questionId}/learning-materials)
 */
export async function getQuestionLearningMaterials(
  questionId: number,
  signal?: AbortSignal
): Promise<LearningMaterial[]> {
  const response = await fetch(`${BASE_URL}/questions/${questionId}/learning-materials`, {
    method: 'GET',
    headers: {
      'Content-Type': 'application/json',
    },
    signal,
  });
  return handleResponse<LearningMaterial[]>(response);
}

/**
 * 7. 질문에 학습 자료 연결 (PUT /questions/{questionId}/learning-materials/{materialId})
 */
export async function linkQuestionLearningMaterial(
  questionId: number,
  materialId: number
): Promise<void> {
  const response = await fetch(
    `${BASE_URL}/questions/${questionId}/learning-materials/${materialId}`,
    {
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json',
      },
    }
  );
  await handleResponse<void>(response);
}

/**
 * 8. 질문에서 학습 자료 연결 해제 (DELETE /questions/{questionId}/learning-materials/{materialId})
 */
export async function unlinkQuestionLearningMaterial(
  questionId: number,
  materialId: number
): Promise<void> {
  const response = await fetch(
    `${BASE_URL}/questions/${questionId}/learning-materials/${materialId}`,
    {
      method: 'DELETE',
      headers: {
        'Content-Type': 'application/json',
      },
    }
  );
  await handleResponse<void>(response);
}
